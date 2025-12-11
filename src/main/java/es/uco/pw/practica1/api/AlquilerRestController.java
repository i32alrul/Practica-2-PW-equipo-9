package es.uco.pw.practica1.api;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.PasajeroRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path="/api/alquileres", produces="application/json")
public class AlquilerRestController {

    private final AlquilerRepository alquilerRepo;
    private final SocioRepository socioRepo;
    private final PasajeroRepository pasajeroRepo;

    public AlquilerRestController(AlquilerRepository alquilerRepo,
                                  SocioRepository socioRepo,
                                  PasajeroRepository pasajeroRepo) {
        this.alquilerRepo = alquilerRepo;
        this.socioRepo = socioRepo;
        this.pasajeroRepo = pasajeroRepo;
    }

   

    @GetMapping
    public ResponseEntity<List<Alquiler>> getAllAlquileres() {
        return ResponseEntity.ok(alquilerRepo.obtenerAlquileres());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAlquilerById(@PathVariable int id) {
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        return alquiler == null ?
                ResponseEntity.status(HttpStatus.NOT_FOUND).body("❌ Alquiler no encontrado") :
                ResponseEntity.ok(alquiler);
    }

    @GetMapping("/fin/{fechaFin}")
    public ResponseEntity<List<Alquiler>> getAlquileresByFechaFin(@PathVariable String fechaFin) {
        return ResponseEntity.ok(alquilerRepo.obtenerAlquileresPorFechaFin(fechaFin));
    }

    @GetMapping("/disponibles/{inicio}/{fin}")
    public ResponseEntity<List<Embarcacion>> getDisponibles(
            @PathVariable String inicio,
            @PathVariable String fin) {
        return ResponseEntity.ok(alquilerRepo.buscarDisponibles(inicio, fin));
    }



    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> createAlquiler(@RequestBody Alquiler nuevoAlquiler) {

        if (nuevoAlquiler.getFechaInicio() == null || nuevoAlquiler.getFechaFin() == null)
            return ResponseEntity.badRequest().body("❌ Fechas requeridas");

        if (nuevoAlquiler.getFechaInicio().isBefore(LocalDate.now()))
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("❌ La fecha de inicio no puede ser pasada");

        // NUEVO: Validación de aforo antes de intentar guardar
        // Calculamos: 1 (Socio titular) + lista de pasajeros
        int numAcompanantes = (nuevoAlquiler.getPasajeros() != null) ? nuevoAlquiler.getPasajeros().size() : 0;
        int totalPersonas = 1 + numAcompanantes;

        boolean cabe = alquilerRepo.validarCapacidadEmbarcacion(nuevoAlquiler.getMatriculaEmbarcacion(), totalPersonas);
        
        if (!cabe) {
            return ResponseEntity.status(HttpStatus.CONFLICT) // 409 Conflict
                    .body("❌ El número de pasajeros (" + totalPersonas + ") excede la capacidad de la embarcación.");
        }

        // Si pasa la validación, procedemos a guardar
        boolean ok = alquilerRepo.addAlquiler(nuevoAlquiler);
        return ok ?
                ResponseEntity.status(HttpStatus.CREATED).body(nuevoAlquiler) :
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("!!!! Error al crear el alquiler (Verifique datos o base de datos)");
    }


    @PatchMapping("/{id}/add/{dni}")
    public ResponseEntity<?> addPasajero(@PathVariable int id, @PathVariable String dni) {

        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("⚠ Alquiler no existe");

        if (!alquiler.getFechaInicio().isAfter(LocalDate.now()))
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("❌ Alquiler ya iniciado o pasado");

        if (socioRepo.obtenerSocioPorDni(dni) == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("!!!! Socio no existe");

        List<String> pasajeros = pasajeroRepo.findDnisByAlquilerId(id);
        if (pasajeros.contains(dni))
            return ResponseEntity.status(HttpStatus.CONFLICT).body("!!!! Ya está en el alquiler");

        // NUEVO: Validación de aforo al añadir uno extra
        // Calculamos: 1 (Titular) + pasajeros actuales + 1 (El nuevo que queremos meter)
        int totalPersonasFuturas = 1 + pasajeros.size() + 1;

        boolean cabe = alquilerRepo.validarCapacidadEmbarcacion(alquiler.getMatriculaEmbarcacion(), totalPersonasFuturas);

        if (!cabe) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("❌ No se puede añadir pasajero: Se excede la capacidad de la embarcación.");
        }

        // Si cabe, procedemos a añadirlo
        pasajeros.add(dni);
        pasajeroRepo.deletePasajerosByAlquilerId(id);
        pasajeroRepo.savePasajeros(id, pasajeros);

        return ResponseEntity.ok("✔ Pasajero añadido");
    }

    @PatchMapping("/{id}/remove/{dni}")
    public ResponseEntity<?> removePasajero(@PathVariable int id, @PathVariable String dni) {

        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("!!!! Alquiler no existe");

        List<String> pasajeros = pasajeroRepo.findDnisByAlquilerId(id);
        if (!pasajeros.contains(dni))
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("!!!! El socio no está en el alquiler");

        pasajeros.remove(dni);
        pasajeroRepo.deletePasajerosByAlquilerId(id);
        pasajeroRepo.savePasajeros(id, pasajeros);

        return ResponseEntity.ok("✔ Pasajero eliminado");
    }
   

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAlquiler(@PathVariable int id) {

        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("!!!! No existe");

        if (!alquiler.getFechaInicio().isAfter(LocalDate.now()))
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("❌ No se puede cancelar un alquiler ya iniciado");

        pasajeroRepo.deletePasajerosByAlquilerId(id);
        alquilerRepo.deleteAlquiler(id);

        return ResponseEntity.noContent().build();
    }

    // Endpoints adicionales 
    @GetMapping("/capacidad/{matricula}")
    public ResponseEntity<Integer> getCapacidad(@PathVariable String matricula) {
        int plazas = alquilerRepo.obtenerCapacidadBarco(matricula);
        return ResponseEntity.ok(plazas);
    }
    
    @GetMapping("/futuros/{fecha}")
public ResponseEntity<List<Alquiler>> getFuturos(@PathVariable String fecha) {
    return ResponseEntity.ok(alquilerRepo.obtenerAlquileresFuturos(fecha));
}

}

