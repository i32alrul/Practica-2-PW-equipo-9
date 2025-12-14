package es.uco.pw.practica1.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.PasajeroRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador REST para gestionar las operaciones de los alquileres.
 * Proporciona endpoints para obtener, crear, modificar y eliminar alquileres,
 * así como para consultar la disponibilidad de embarcaciones.
 */
@RestController
@RequestMapping(path="/api/alquileres", produces="application/json")
public class AlquilerRestController {

    private final AlquilerRepository alquilerRepo;
    private final SocioRepository socioRepo;
    private final PasajeroRepository pasajeroRepo;

    /**
     * Constructor que inyecta las dependencias de los repositorios.
     *
     * @param alquilerRepo Repositorio para la gestión de alquileres.
     * @param socioRepo Repositorio para la gestión de socios.
     * @param pasajeroRepo Repositorio para la gestión de pasajeros.
     */
    public AlquilerRestController(AlquilerRepository alquilerRepo,
                                  SocioRepository socioRepo,
                                  PasajeroRepository pasajeroRepo) {
        this.alquilerRepo = alquilerRepo;
        this.socioRepo = socioRepo;
        this.pasajeroRepo = pasajeroRepo;
    }

   

    /**
     * Obtiene la lista completa de todos los alquileres.
     *
     * @return Una ResponseEntity con la lista de alquileres y estado 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<Alquiler>> getAllAlquileres() {
        return ResponseEntity.ok(alquilerRepo.obtenerAlquileres());
    }

    /**
     * Obtiene un alquiler específico por su ID.
     *
     * @param id El ID del alquiler a buscar.
     * @return Una ResponseEntity con el alquiler encontrado y estado 200 (OK), o 404 (Not Found) si no existe.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getAlquilerById(@PathVariable int id) {
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        return alquiler == null ?
                ResponseEntity.status(HttpStatus.NOT_FOUND).body("❌ Alquiler no encontrado") :
                ResponseEntity.ok(alquiler);
    }

    /**
     * Obtiene los alquileres que finalizan en una fecha específica.
     *
     * @param fechaFin La fecha de fin en formato "YYYY-MM-DD".
     * @return Una ResponseEntity con la lista de alquileres encontrados.
     */
    @GetMapping("/fin/{fechaFin}")
    public ResponseEntity<List<Alquiler>> getAlquileresByFechaFin(@PathVariable String fechaFin) {
        return ResponseEntity.ok(alquilerRepo.obtenerAlquileresPorFechaFin(fechaFin));
    }

    /**
     * Busca embarcaciones disponibles en un rango de fechas.
     *
     * @param inicio La fecha de inicio del rango en formato "YYYY-MM-DD".
     * @param fin La fecha de fin del rango en formato "YYYY-MM-DD".
     * @return Una ResponseEntity con la lista de embarcaciones disponibles.
     */
    @GetMapping("/disponibles/{inicio}/{fin}")
    public ResponseEntity<List<Embarcacion>> getDisponibles(
            @PathVariable String inicio,
            @PathVariable String fin) {
        return ResponseEntity.ok(alquilerRepo.buscarDisponibles(inicio, fin));
    }

    /**
     * Crea un nuevo alquiler.
     * Valida que las fechas sean correctas y que el aforo de la embarcación no se exceda.
     *
     * @param nuevoAlquiler El objeto Alquiler a crear.
     * @return Una ResponseEntity con el alquiler creado y estado 201 (Created), o un error si falla alguna validación.
     */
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

    /**
     * Añade un pasajero a un alquiler existente.
     * Valida que el alquiler no haya comenzado, que el socio exista, que no esté ya en el alquiler
     * y que no se exceda el aforo.
     *
     * @param id El ID del alquiler.
     * @param dni El DNI del pasajero a añadir.
     * @return Una ResponseEntity con un mensaje de éxito o error.
     */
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

    /**
     * Elimina un pasajero de un alquiler existente.
     *
     * @param id El ID del alquiler.
     * @param dni El DNI del pasajero a eliminar.
     * @return Una ResponseEntity con un mensaje de éxito o error.
     */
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
   
    /**
     * Elimina un alquiler.
     * Solo se pueden eliminar alquileres que aún no han comenzado.
     * @param id El ID del alquiler a eliminar.
     * @return Una ResponseEntity con estado 204 (No Content) si se elimina, o un error si no se encuentra o ya ha comenzado.
     */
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

    /**
     * Obtiene la capacidad (número de plazas) de una embarcación.
     *
     * @param matricula La matrícula de la embarcación.
     * @return Una ResponseEntity con el número de plazas.
     */
    @GetMapping("/capacidad/{matricula}")
    public ResponseEntity<Integer> getCapacidad(@PathVariable String matricula) {
        int plazas = alquilerRepo.obtenerCapacidadBarco(matricula);
        return ResponseEntity.ok(plazas);
    }
    
    /**
     * Obtiene los alquileres futuros a partir de una fecha dada.
     *
     * @param fecha La fecha de referencia en formato "YYYY-MM-DD".
     * @return Una ResponseEntity con la lista de alquileres futuros.
     */
    @GetMapping("/futuros/{fecha}")
public ResponseEntity<List<Alquiler>> getFuturos(@PathVariable String fecha) {
    return ResponseEntity.ok(alquilerRepo.obtenerAlquileresFuturos(fecha));
}

}
