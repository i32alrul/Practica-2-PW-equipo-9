package es.uco.pw.practica1.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.InscripcionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador REST para gestionar las operaciones de las inscripciones.
 * Proporciona endpoints para obtener, crear, modificar y eliminar inscripciones,
 * así como para gestionar los familiares asociados.
 */
@RestController
@RequestMapping(path="/api/inscripciones", produces="application/json")
public class InscripcionRestController {

    private final InscripcionRepository inscripcionRepo;
    private final SocioRepository socioRepo;

    /**
     * Constructor que inyecta las dependencias de los repositorios.
     *
     * @param inscripcionRepo Repositorio para la gestión de inscripciones.
     * @param socioRepo Repositorio para la gestión de socios.
     */
    public InscripcionRestController(InscripcionRepository inscripcionRepo, SocioRepository socioRepo) {
        this.inscripcionRepo = inscripcionRepo;
        this.socioRepo = socioRepo;

        this.inscripcionRepo.setSQLQueriesFileName("db/sql.properties");
        this.socioRepo.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene la lista completa de todas las inscripciones.
     *
     * @return Una ResponseEntity con la lista de inscripciones y estado 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<Inscripcion>> getAllInscripciones() {
        List<Inscripcion> lista = inscripcionRepo.obtenerInscripciones();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    /**
     * Obtiene todas las inscripciones de tipo INDIVIDUAL.
     *
     * @return Una ResponseEntity con la lista de inscripciones individuales y estado 200 (OK).
     */
    @GetMapping("/individual")
    public ResponseEntity<List<Inscripcion>> getIndividuales() {
        List<Inscripcion> lista = inscripcionRepo.obtenerInscripciones()
                .stream()
                .filter(i -> i.getTipo() == TipoInscripcion.INDIVIDUAL)
                .toList();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    /**
     * Obtiene todas las inscripciones de tipo FAMILIAR.
     *
     * @return Una ResponseEntity con la lista de inscripciones familiares y estado 200 (OK).
     */
    @GetMapping("/familiar")
    public ResponseEntity<List<Inscripcion>> getFamiliares() {
        List<Inscripcion> lista = inscripcionRepo.obtenerInscripciones()
                .stream()
                .filter(i -> i.getTipo() == TipoInscripcion.FAMILIAR)
                .toList();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    /**
     * Obtiene una inscripción buscando por el DNI de su titular.
     *
     * @param dni El DNI del socio titular.
     * @return Una ResponseEntity con la inscripción encontrada y estado 200 (OK), o 404 (Not Found) si no existe.
     */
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

    /**
     * Crea una nueva inscripción de tipo INDIVIDUAL para un socio existente.
     *
     * @param dniTitular El DNI del socio que será el titular.
     * @return Una ResponseEntity con la inscripción creada y estado 201 (Created), o un error si el socio no existe o ya tiene inscripción.
     */
    @PostMapping(path="/individual/{dniTitular}")
    public ResponseEntity<?> crearInscripcionIndividual(@PathVariable String dniTitular) {
        Socio titular = socioRepo.obtenerSocioPorDni(dniTitular);
        if (titular == null) return new ResponseEntity<>("El socio no existe", HttpStatus.NOT_FOUND);
        if (titular.getIdInscripcion() != 0) return new ResponseEntity<>("El socio ya tiene inscripción", HttpStatus.CONFLICT);

        Inscripcion nueva = new Inscripcion(TipoInscripcion.INDIVIDUAL, dniTitular, 0, 300);
        boolean ok = inscripcionRepo.addInscripcion(nueva);
        if (!ok) return new ResponseEntity<>("Error creando inscripción", HttpStatus.INTERNAL_SERVER_ERROR);

        socioRepo.actualizarIdInscripcionPorDni(dniTitular, nueva.getId());
        return new ResponseEntity<>(nueva, HttpStatus.CREATED);
    }

    /**
     * Crea una nueva inscripción de tipo FAMILIAR para un socio existente.
     *
     * @param dniTitular El DNI del socio que será el titular.
     * @return Una ResponseEntity con la inscripción creada y estado 201 (Created), o un error si el socio no existe o ya tiene inscripción.
     */
    @PostMapping(path="/familiar/{dniTitular}")
    public ResponseEntity<?> crearInscripcionFamiliar(@PathVariable String dniTitular) {
        Socio titular = socioRepo.obtenerSocioPorDni(dniTitular);
        if (titular == null) return new ResponseEntity<>("El socio no existe", HttpStatus.NOT_FOUND);
        if (titular.getIdInscripcion() != 0) return new ResponseEntity<>("El socio ya tiene inscripción", HttpStatus.CONFLICT);

        Inscripcion nueva = new Inscripcion(TipoInscripcion.FAMILIAR, dniTitular, 0, 300);
        boolean ok = inscripcionRepo.addInscripcion(nueva);
        if (!ok) return new ResponseEntity<>("Error creando inscripción", HttpStatus.INTERNAL_SERVER_ERROR);

        socioRepo.actualizarIdInscripcionPorDni(dniTitular, nueva.getId());
        return new ResponseEntity<>(nueva, HttpStatus.CREATED);
    }

    /**
     * Convierte una inscripción de tipo INDIVIDUAL a FAMILIAR.
     *
     * @param id El ID de la inscripción a convertir.
     * @return Una ResponseEntity con la inscripción actualizada y estado 200 (OK), o un error si no se encuentra o no es individual.
     */
    @PutMapping("/{id}/convertir-familiar")
    public ResponseEntity<?> convertirInscripcionFamiliar(@PathVariable int id) {
        Inscripcion inscripcion = inscripcionRepo.getInscripcionById(id);
        if (inscripcion == null) return new ResponseEntity<>("Inscripción no encontrada", HttpStatus.NOT_FOUND);
        if (inscripcion.getTipo() != TipoInscripcion.INDIVIDUAL) return new ResponseEntity<>("La inscripción no es individual", HttpStatus.CONFLICT);

        inscripcion.setTipo(TipoInscripcion.FAMILIAR);
        boolean ok = inscripcionRepo.updateInscripcion(inscripcion);

        return ok ? new ResponseEntity<>(inscripcion, HttpStatus.OK) 
                  : new ResponseEntity<>("Error actualizando inscripción", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Añade un socio como familiar a una inscripción de tipo FAMILIAR.
     *
     * @param id El ID de la inscripción familiar.
     * @param dni El DNI del socio a añadir.
     * @return Una ResponseEntity con la inscripción actualizada y estado 200 (OK), o un error si falla alguna validación.
     */
    @PatchMapping("/{id}/add/{dni}")
    public ResponseEntity<?> addFamiliar(@PathVariable int id, @PathVariable String dni) {

        Inscripcion insc = inscripcionRepo.getInscripcionById(id);
        if (insc == null)
            return new ResponseEntity<>("Inscripción no encontrada", HttpStatus.NOT_FOUND);

        if (insc.getTipo() != TipoInscripcion.FAMILIAR)
            return new ResponseEntity<>("No es una inscripción familiar", HttpStatus.CONFLICT);

        Socio socio = socioRepo.obtenerSocioPorDni(dni);
        if (socio == null)
            return new ResponseEntity<>("El socio no existe", HttpStatus.NOT_FOUND);

        if (socio.getIdInscripcion() != 0)
            return new ResponseEntity<>("El socio ya pertenece a una inscripción", HttpStatus.CONFLICT);

        //  Vincular socio
        socioRepo.actualizarIdInscripcionPorDni(dni, id);

        //  Recargar inscripción ya con familiares
        Inscripcion actualizada = inscripcionRepo.getInscripcionById(id);

        //  Recalcular cuota
        actualizada.recalcularCuota();

        //  Guardar cuota
        inscripcionRepo.updateInscripcion(actualizada);

        return new ResponseEntity<>(actualizada, HttpStatus.OK);
    }


    /**
     * Elimina un socio familiar de una inscripción de tipo FAMILIAR.
     *
     * @param id El ID de la inscripción familiar.
     * @param dni El DNI del socio a eliminar.
     * @return Una ResponseEntity con la inscripción actualizada y estado 200 (OK), o un error si falla alguna validación.
     */
        @PatchMapping("/{id}/remove/{dni}")
    public ResponseEntity<?> removeFamiliar(@PathVariable int id, @PathVariable String dni) {

        Inscripcion insc = inscripcionRepo.getInscripcionById(id);
        if (insc == null)
            return new ResponseEntity<>("Inscripción no encontrada", HttpStatus.NOT_FOUND);

        if (insc.getTipo() != TipoInscripcion.FAMILIAR)
            return new ResponseEntity<>("No es una inscripción familiar", HttpStatus.CONFLICT);

        Socio socio = socioRepo.obtenerSocioPorDni(dni);
        if (socio == null)
            return new ResponseEntity<>("Socio no encontrado", HttpStatus.NOT_FOUND);

        if (socio.getIdInscripcion() != id)
            return new ResponseEntity<>("Ese socio no pertenece a la inscripción", HttpStatus.CONFLICT);

        //  Desvincular socio
        socioRepo.actualizarIdInscripcionPorDni(dni, 0);

        //  Recargar inscripción
        Inscripcion actualizada = inscripcionRepo.getInscripcionById(id);

        //  Recalcular cuota
        actualizada.recalcularCuota();

        //  Guardar
        inscripcionRepo.updateInscripcion(actualizada);

        return new ResponseEntity<>(actualizada, HttpStatus.OK);
    }


    /**
     * Elimina una inscripción y desvincula a todos sus socios.
     *
     * @param dniTitular El DNI del titular de la inscripción a eliminar.
     * @return Una ResponseEntity con estado 204 (No Content) si se elimina, o 404 (Not Found) si no se encuentra.
     */
    @DeleteMapping("/{dniTitular}")
    public ResponseEntity<?> eliminarInscripcion(@PathVariable String dniTitular) {
        List<Inscripcion> todas = inscripcionRepo.obtenerInscripciones();
        Inscripcion insc = todas.stream()
                .filter(i -> i.getDni().equals(dniTitular))
                .findFirst()
                .orElse(null);

        if (insc == null) return new ResponseEntity<>("Inscripción no encontrada", HttpStatus.NOT_FOUND);

        int id = insc.getId();
        // Desvincular socios antes de borrar
        List<Socio> socios = socioRepo.getSociosByInscripcionId(id);
        for (Socio s : socios) {
            socioRepo.actualizarIdInscripcionPorDni(s.getDni(), 0);
        }

        inscripcionRepo.deleteInscripcion(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}