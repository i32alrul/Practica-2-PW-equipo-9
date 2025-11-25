package es.uco.pw.practica1.api;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.InscripcionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path="/api/inscripciones", produces="application/json")
public class InscripcionRestController {

    private final InscripcionRepository inscripcionRepo;
    private final SocioRepository socioRepo;

    public InscripcionRestController(InscripcionRepository inscripcionRepo, SocioRepository socioRepo) {
        this.inscripcionRepo = inscripcionRepo;
        this.socioRepo = socioRepo;

        this.inscripcionRepo.setSQLQueriesFileName("db/sql.properties");
        this.socioRepo.setSQLQueriesFileName("db/sql.properties");
    }

    // ============================
    // 1️⃣ GET /api/inscripciones
    // ============================
    @GetMapping
    public ResponseEntity<List<Inscripcion>> getAllInscripciones() {
        List<Inscripcion> lista = inscripcionRepo.obtenerInscripciones();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    // ============================
    // 2️⃣ GET /api/inscripciones/individual
    // ============================
    @GetMapping("/individual")
    public ResponseEntity<List<Inscripcion>> getIndividuales() {
        List<Inscripcion> lista = inscripcionRepo.obtenerInscripciones()
                .stream()
                .filter(i -> i.getTipo() == TipoInscripcion.INDIVIDUAL)
                .toList();

        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    // ============================
    // 3️⃣ GET /api/inscripciones/familiar
    // ============================
    @GetMapping("/familiar")
    public ResponseEntity<List<Inscripcion>> getFamiliares() {
        List<Inscripcion> lista = inscripcionRepo.obtenerInscripciones()
                .stream()
                .filter(i -> i.getTipo() == TipoInscripcion.FAMILIAR)
                .toList();

        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    // ============================
    // 4️⃣ GET /api/inscripciones/titular/{dni}
    // ============================
    @GetMapping("/titular/{dni}")
    public ResponseEntity<Inscripcion> getInscripcionByDniTitular(@PathVariable String dni) {
        List<Inscripcion> todas = inscripcionRepo.obtenerInscripciones();

        Inscripcion encontrada = todas.stream()
                .filter(i -> i.getDni().equals(dni))
                .findFirst()
                .orElse(null);

        if (encontrada == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(encontrada, HttpStatus.OK);
    }

    // ============================
    // 5️⃣ POST /individual/{dniTitular}
    // ============================
    @PostMapping(path="/individual/{dniTitular}")
    public ResponseEntity<?> crearInscripcionIndividual(@PathVariable String dniTitular) {

        Socio titular = socioRepo.obtenerSocioPorDni(dniTitular);
        if (titular == null) {
            return new ResponseEntity<>("El socio no existe", HttpStatus.NOT_FOUND);
        }

        if (titular.getIdInscripcion() != 0) {
            return new ResponseEntity<>("El socio ya tiene inscripción", HttpStatus.CONFLICT);
        }

        Inscripcion nueva = new Inscripcion(
                TipoInscripcion.INDIVIDUAL,
                dniTitular,
                0,
                300  // cuota fija
        );

        boolean ok = inscripcionRepo.addInscripcion(nueva);
        if (!ok) {
            return new ResponseEntity<>("Error creando inscripción", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        socioRepo.actualizarIdInscripcionPorDni(dniTitular, nueva.getId());

        return new ResponseEntity<>(nueva, HttpStatus.CREATED);
    }

    // ============================
    // 6️⃣ POST /familiar/{dniTitular}
    // ============================
    @PostMapping(path="/familiar/{dniTitular}")
    public ResponseEntity<?> crearInscripcionFamiliar(@PathVariable String dniTitular) {

        Socio titular = socioRepo.obtenerSocioPorDni(dniTitular);
        if (titular == null) {
            return new ResponseEntity<>("El socio no existe", HttpStatus.NOT_FOUND);
        }

        if (titular.getIdInscripcion() != 0) {
            return new ResponseEntity<>("El socio ya tiene inscripción", HttpStatus.CONFLICT);
        }

        Inscripcion nueva = new Inscripcion(
                TipoInscripcion.FAMILIAR,
                dniTitular,
                0,
                300  // cuota base: un adulto
        );

        boolean ok = inscripcionRepo.addInscripcion(nueva);
        if (!ok) {
            return new ResponseEntity<>("Error creando inscripción", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        socioRepo.actualizarIdInscripcionPorDni(dniTitular, nueva.getId());

        return new ResponseEntity<>(nueva, HttpStatus.CREATED);
    }
}

