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

        this.alquilerRepo.setSQLQueriesFileName("db/sql.properties");
        this.socioRepo.setSQLQueriesFileName("db/sql.properties");
        this.pasajeroRepo.setSQLQueriesFileName("db/sql.properties");
    }

    /* =======================
          GET
    ======================== */

    @GetMapping
    public ResponseEntity<List<Alquiler>> getAllAlquileres() {
        return new ResponseEntity<>(alquilerRepo.obtenerAlquileres(), HttpStatus.OK);
    }

    @GetMapping("/fin/{fechaFin}")
    public ResponseEntity<List<Alquiler>> getAlquileresByFechaFin(@PathVariable String fechaFin) {
        return new ResponseEntity<>(alquilerRepo.obtenerAlquileresPorFechaFin(fechaFin), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAlquilerById(@PathVariable int id) {
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null) return new ResponseEntity<>("No encontrado", HttpStatus.NOT_FOUND);
        return new ResponseEntity<>(alquiler, HttpStatus.OK);
    }

    @GetMapping("/disponibles/{inicio}/{fin}")
    public ResponseEntity<List<Embarcacion>> getDisponibles(
            @PathVariable String inicio,
            @PathVariable String fin) {
        return new ResponseEntity<>(alquilerRepo.buscarDisponibles(inicio, fin), HttpStatus.OK);
    }

    /* =======================
           POST
    ======================== */

    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> createAlquiler(@RequestBody Alquiler nuevoAlquiler) {

        if (!nuevoAlquiler.getFechaInicio().isAfter(LocalDate.now())) {
            return new ResponseEntity<>("El inicio debe ser en el futuro", HttpStatus.BAD_REQUEST);
        }

        boolean ok = alquilerRepo.addAlquiler(nuevoAlquiler);
        if (!ok) return new ResponseEntity<>("Error al crear el alquiler", HttpStatus.INTERNAL_SERVER_ERROR);

        return new ResponseEntity<>(nuevoAlquiler, HttpStatus.CREATED);
    }

    /* =======================
           PATCH
    ======================== */

    @PatchMapping("/{id}/add/{dni}")
    public ResponseEntity<?> addPasajero(@PathVariable int id, @PathVariable String dni) {

        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null) return new ResponseEntity<>("Alquiler no existe", HttpStatus.NOT_FOUND);

        if (!alquiler.getFechaInicio().isAfter(LocalDate.now()))
            return new ResponseEntity<>("No se puede modificar un alquiler pasado o en curso",
                    HttpStatus.CONFLICT);

        if (socioRepo.obtenerSocioPorDni(dni) == null)
            return new ResponseEntity<>("Socio no existe", HttpStatus.NOT_FOUND);

        List<String> pasajeros = pasajeroRepo.findDnisByAlquilerId(id);
        if (pasajeros.contains(dni))
            return new ResponseEntity<>("El socio ya está vinculado", HttpStatus.CONFLICT);

        pasajeros.add(dni);
        pasajeroRepo.savePasajeros(id, pasajeros);

        return new ResponseEntity<>("Pasajero añadido correctamente", HttpStatus.OK);
    }

    @PatchMapping("/{id}/remove/{dni}")
    public ResponseEntity<?> removePasajero(@PathVariable int id, @PathVariable String dni) {

        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null) return new ResponseEntity<>("Alquiler no existe", HttpStatus.NOT_FOUND);

        List<String> pasajeros = pasajeroRepo.findDnisByAlquilerId(id);
        if (!pasajeros.contains(dni))
            return new ResponseEntity<>("Ese socio no está en el alquiler", HttpStatus.CONFLICT);

        pasajeros.remove(dni);
        pasajeroRepo.deletePasajerosByAlquilerId(id);
        pasajeroRepo.savePasajeros(id, pasajeros);

        return new ResponseEntity<>("Pasajero eliminado correctamente", HttpStatus.OK);
    }

    /* =======================
           DELETE
    ======================== */

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAlquiler(@PathVariable int id) {

        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null) return new ResponseEntity<>("No existe", HttpStatus.NOT_FOUND);

        if (!alquiler.getFechaInicio().isAfter(LocalDate.now()))
            return new ResponseEntity<>("No se puede cancelar un alquiler ya iniciado",
                    HttpStatus.CONFLICT);

        pasajeroRepo.deletePasajerosByAlquilerId(id);
        alquilerRepo.deleteAlquiler(id);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
