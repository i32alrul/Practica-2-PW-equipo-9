package es.uco.pw.practica1.controller.inscripcion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.repository.InscripcionRepository;

/**
 * Controlador para gestionar la visualización de las inscripciones existentes.
 * <p>
 * Proporciona una vista que lista todas las inscripciones registradas en el sistema,
 * incluyendo los socios asociados y la cuota recalculada.
 * </p>
 */
@Controller
public class ObtenerInscripcionesController {

    /** Repositorio para acceder a los datos de las inscripciones. */
    private final InscripcionRepository inscripcionRepository;

    /**
     * Constructor que inyecta la dependencia del repositorio de inscripciones.
     *
     * @param inscripcionRepository Repositorio para la gestión de inscripciones.
     */
    public ObtenerInscripcionesController(InscripcionRepository inscripcionRepository) {
        this.inscripcionRepository = inscripcionRepository;
    }

    /**
     * Maneja la solicitud GET para mostrar todas las inscripciones.
     * <p>
     * Obtiene la lista completa de inscripciones desde el repositorio, que ya
     * se encarga de cargar los familiares y recalcular las cuotas.
     * </p>
     *
     * @return un {@link ModelAndView} que contiene la vista {@code obtenerInscripcionesView}
     *         y la lista de todas las inscripciones.
     */
    @GetMapping("/verInscripciones")
    public ModelAndView obtenerInscripciones() {
        List<Inscripcion> inscripciones = inscripcionRepository.obtenerInscripciones();
        ModelAndView model = new ModelAndView("obtenerInscripcionesView");
        model.addObject("inscripciones", inscripciones);
        return model;
    }
}
