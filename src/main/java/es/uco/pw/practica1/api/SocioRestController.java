package es.uco.pw.practica1.api;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.SocioRepository;
import es.uco.pw.practica1.model.repository.InscripcionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path="/api/socios", produces="application/json")
public class SocioRestController {

    private final SocioRepository socioRepo;
    private final InscripcionRepository inscripcionRepository;

    public SocioRestController(SocioRepository socioRepo,
                               InscripcionRepository inscripcionRepository){

        this.socioRepo = socioRepo;
        this.inscripcionRepository = inscripcionRepository;

        this.socioRepo.setSQLQueriesFileName("db/sql.properties");
        this.inscripcionRepository.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping
    public ResponseEntity<List<Socio>> getAllSocios() {
        List<Socio> socios = socioRepo.obtenerSocios();
        return new ResponseEntity<>(socios, HttpStatus.OK);
    }

    @GetMapping("/{dni}")
    public ResponseEntity<Socio> getSocioByDni(@PathVariable String dni) {
        Socio socio = socioRepo.obtenerSocioPorDni(dni);

        if (socio == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(socio, HttpStatus.OK);
    }

    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> createSocio(@RequestBody Socio nuevoSocio) {

        Socio existente = socioRepo.obtenerSocioPorDni(nuevoSocio.getDni());
        if (existente != null) {
            return new ResponseEntity<>("El DNI ya está registrado", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        if (nuevoSocio.getFechaInscripcion() == null) {
            nuevoSocio.setFechaInscripcion(java.time.LocalDate.now());
        }

        nuevoSocio.setIdInscripcion(0);

        boolean ok = socioRepo.addSocio(nuevoSocio);

        if (ok) {
            return new ResponseEntity<>(nuevoSocio, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Error insertando socio", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path="/{dniTitular}/familiar", consumes="application/json")
    public ResponseEntity<?> addFamiliar(
            @PathVariable String dniTitular,
            @RequestBody Socio nuevoFamiliar) {

        Socio titular = socioRepo.obtenerSocioPorDni(dniTitular);
        if (titular == null) {
            return new ResponseEntity<>("El socio titular no existe", HttpStatus.NOT_FOUND);
        }

        int idInscripcion = titular.getIdInscripcion();

        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(idInscripcion);
        if (inscripcion == null) {
            return new ResponseEntity<>("Inscripción no encontrada", HttpStatus.NOT_FOUND);
        }

        if (inscripcion.getTipo() != TipoInscripcion.FAMILIAR) {
            return new ResponseEntity<>("La inscripción no es familiar", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        if (socioRepo.obtenerSocioPorDni(nuevoFamiliar.getDni()) != null) {
            return new ResponseEntity<>("El socio ya existe", HttpStatus.CONFLICT);
        }

        nuevoFamiliar.setIdInscripcion(idInscripcion);

        boolean ok = socioRepo.addSocio(nuevoFamiliar);
        if (!ok) {
            return new ResponseEntity<>("Error insertando socio", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        inscripcion.setFamiliares(
                socioRepo.getSociosByInscripcionId(idInscripcion)
        );
        inscripcion.recalcularCuota();
        inscripcionRepository.updateInscripcion(inscripcion);

        return new ResponseEntity<>(nuevoFamiliar, HttpStatus.CREATED);
    }
}
