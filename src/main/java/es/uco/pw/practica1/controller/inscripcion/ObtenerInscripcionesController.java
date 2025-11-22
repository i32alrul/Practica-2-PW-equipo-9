package es.uco.pw.practica1.controller.inscripcion;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.repository.InscripcionRepository;

/**
 * Controlador encargado de obtener la lista de todas las inscripciones registradas.
 * <p>
 * Recupera los datos de inscripciones desde la base de datos y los muestra
 * en la vista correspondiente.
 * </p>
 */
@Controller
public class ObtenerInscripcionesController {

    /** Repositorio utilizado para acceder a los datos de inscripciones. */
    private final InscripcionRepository inscripcionRepository;

    /**
     * Crea una nueva instancia del controlador para obtener inscripciones.
     *
     * @param inscripcionRepository el repositorio que proporciona acceso a los datos de inscripciones
     */
    public ObtenerInscripcionesController(InscripcionRepository inscripcionRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.inscripcionRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene todas las inscripciones registradas en la base de datos y las envía
     * a la vista correspondiente.
     *
     * @return un {@link ModelAndView} que contiene la vista {@code obtenerInscripcionesView}
     *         y un atributo {@code inscripciones} con la lista de todas las inscripciones
     */
    @GetMapping("/verInscripciones")
    public ModelAndView obtenerInscripciones() {
        List<Inscripcion> inscripciones = inscripcionRepository.obtenerInscripciones();
        ModelAndView model = new ModelAndView("obtenerInscripcionesView");
        model.addObject("inscripciones", inscripciones);
        return model;
    }
}
