package es.uco.pw.practica1.api;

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

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.InscripcionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador REST para gestionar las operaciones CRUD de los socios.
 * Proporciona endpoints para obtener, crear, actualizar y eliminar socios,
 * así como para añadir familiares a una inscripción existente.
 */
@RestController
@RequestMapping(path="/api/socios", produces="application/json")
public class SocioRestController {

    private final SocioRepository socioRepo;
    private final InscripcionRepository inscripcionRepository;

    /**
     * Constructor que inyecta las dependencias de los repositorios.
     *
     * @param socioRepo Repositorio para la gestión de socios.
     * @param inscripcionRepository Repositorio para la gestión de inscripciones.
     */
    public SocioRestController(SocioRepository socioRepo,
                               InscripcionRepository inscripcionRepository){

        this.socioRepo = socioRepo;
        this.inscripcionRepository = inscripcionRepository;

        this.socioRepo.setSQLQueriesFileName("db/sql.properties");
        this.inscripcionRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene la lista completa de todos los socios.
     *
     * @return Una ResponseEntity con la lista de socios y el estado HTTP 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<Socio>> getAllSocios() {
        List<Socio> socios = socioRepo.obtenerSocios();
        return new ResponseEntity<>(socios, HttpStatus.OK);
    }

    /**
     * Obtiene un socio específico por su DNI.
     *
     * @param dni El DNI del socio a buscar.
     * @return Una ResponseEntity con el socio encontrado y estado 200 (OK), o 404 (Not Found) si no existe.
     */
    @GetMapping("/{dni}")
    public ResponseEntity<Socio> getSocioByDni(@PathVariable String dni) {
        Socio socio = socioRepo.obtenerSocioPorDni(dni);

        if (socio == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(socio, HttpStatus.OK);
    }

    /**
     * Crea un nuevo socio sin inscripción.
     * El socio se crea con `idInscripcion = 0`.
     *
     * @param nuevoSocio El objeto Socio a crear, recibido en el cuerpo de la petición.
     * @return Una ResponseEntity con el socio creado y estado 201 (Created), o un error si ya existe o falla la inserción.
     */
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

    /**
     * Añade un nuevo socio como familiar a una inscripción familiar existente.
     *
     * @param dniTitular El DNI del titular de la inscripción familiar.
     * @param nuevoFamiliar El objeto Socio del nuevo familiar a añadir.
     * @return Una ResponseEntity con el familiar creado y estado 201 (Created), o un error si las validaciones fallan.
     */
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

        return new ResponseEntity<>(nuevoFamiliar, HttpStatus.CREATED);
    }

    /**
     * Actualiza parcialmente los datos de un socio existente.
     *
     * @param dni El DNI del socio a actualizar.
     * @param cambios Un objeto Socio con los campos a modificar.
     * @return Una ResponseEntity con el socio actualizado y estado 200 (OK), o un error si no se encuentra o falla la actualización.
     */
    @PatchMapping(path = "/{dni}", consumes = "application/json")
    public ResponseEntity<?> actualizarSocioParcial(
            @PathVariable String dni,
            @RequestBody Socio cambios) {

        // 1. Comprobar si existe
        Socio actual = socioRepo.obtenerSocioPorDni(dni);
        if (actual == null) {
            return new ResponseEntity<>("El socio no existe", HttpStatus.NOT_FOUND);
        }

        // 2. Actualizar SOLO campos no nulos
        if (cambios.getNombre() != null) actual.setNombre(cambios.getNombre());
        if (cambios.getApellidos() != null) actual.setApellidos(cambios.getApellidos());
        if (cambios.getDireccion() != null) actual.setDireccion(cambios.getDireccion());
        if (cambios.getFechaNacimiento() != null) actual.setFechaNacimiento(cambios.getFechaNacimiento());
        if (cambios.getFechaInscripcion() != null) actual.setFechaInscripcion(cambios.getFechaInscripcion());

        // 3. Guardar cambios
        boolean ok = socioRepo.actualizarSocio(actual);

        if (!ok) {
            return new ResponseEntity<>("Error actualizando socio", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(actual, HttpStatus.OK);
    }

    /**
     * Elimina un socio del sistema.
     *
     * @param dni El DNI del socio a eliminar.
     * @return Una ResponseEntity con estado 204 (No Content) si se elimina, o un error si no se encuentra o tiene una inscripción activa.
     */
    @DeleteMapping("/{dni}")
    public ResponseEntity<?> eliminarSocio(@PathVariable String dni) {

        // 1. Comprobar si existe
        Socio socio = socioRepo.obtenerSocioPorDni(dni);
        if (socio == null) {
            return new ResponseEntity<>("El socio no existe", HttpStatus.NOT_FOUND);
        }

        // 2. Comprobar que NO tenga inscripción
        if (socio.getIdInscripcion() != 0) {
            return new ResponseEntity<>("No se puede eliminar un socio con inscripción activa", 
                    HttpStatus.CONFLICT);
        }

        // 3. Eliminar en BD
        boolean ok = socioRepo.eliminarSocio(dni);
        if (!ok) {
            return new ResponseEntity<>("Error eliminando socio", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    }
