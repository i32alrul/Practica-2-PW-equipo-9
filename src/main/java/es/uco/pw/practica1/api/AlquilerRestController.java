package es.uco.pw.practica1.api;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path="/api/alquileres", produces="application/json")
public class AlquilerRestController {

    private final AlquilerRepository alquilerRepo;

    public AlquilerRestController(AlquilerRepository alquilerRepo) {
        this.alquilerRepo = alquilerRepo;
        this.alquilerRepo.setSQLQueriesFileName("db/sql.properties");
    }

    // ============================
    // GET /api/alquileres
    // ============================
    @GetMapping
    public ResponseEntity<List<Alquiler>> getAllAlquileres() {
        List<Alquiler> alquileres = alquilerRepo.obtenerAlquileres();
        return new ResponseEntity<>(alquileres, HttpStatus.OK);
    }

    // ============================
    // GET /api/alquileres/fin/{fechaFin}
    // ============================
    @GetMapping("/fin/{fechaFin}")
    public ResponseEntity<List<Alquiler>> getAlquileresByFechaFin(@PathVariable String fechaFin) {
        List<Alquiler> alquileres = alquilerRepo.obtenerAlquileresPorFechaFin(fechaFin);
        return new ResponseEntity<>(alquileres, HttpStatus.OK);
    }

    // ============================
    // GET /api/alquileres/{id}
    // ============================
    @GetMapping("/{id}")
    public ResponseEntity<Alquiler> getAlquilerById(@PathVariable int id) {
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler != null) {
            return new ResponseEntity<>(alquiler, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // ============================
    // GET embarcaciones disponibles
    // ============================
    @GetMapping("/disponibles/{fechaInicio}/{fechaFin}")
    public ResponseEntity<List<Embarcacion>> getAlquileresDisponibles(
            @PathVariable String fechaInicio,
            @PathVariable String fechaFin
    ) {
        List<Embarcacion> embarcaciones = alquilerRepo.buscarDisponibles(fechaInicio, fechaFin);
        return new ResponseEntity<>(embarcaciones, HttpStatus.OK);
    }

    // ============================
    // POST crear alquiler
    // ============================
    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> createAlquiler(@RequestBody Alquiler nuevoAlquiler) {


        boolean exito = alquilerRepo.addAlquiler(nuevoAlquiler);

        if (!exito) {
            return new ResponseEntity<>("Error al crear el alquiler", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(nuevoAlquiler, HttpStatus.CREATED);
    }
}
