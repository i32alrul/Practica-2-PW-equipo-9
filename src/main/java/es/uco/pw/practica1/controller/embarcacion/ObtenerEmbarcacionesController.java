package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

/**
 * Controlador encargado de obtener y mostrar todas las embarcaciones
 * registradas en el sistema.
 *
 * <p>Proporciona la vista con la lista completa de embarcaciones para
 * su visualización en la interfaz de usuario.</p>
 */
@Controller
public class ObtenerEmbarcacionesController {

    /** Repositorio para acceder a los datos de embarcaciones. */
    private final EmbarcacionRepository embarcacionRepository;

    /**
     * Constructor que inicializa el repositorio de embarcaciones
     * y configura el archivo de consultas SQL.
     *
     * @param embarcacionRepository Repositorio de embarcaciones.
     */
    public ObtenerEmbarcacionesController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.embarcacionRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Recupera todas las embarcaciones y muestra la vista correspondiente.
     *
     * <p>Agrega la lista de embarcaciones bajo la clave "embarcaciones"
     * para ser utilizada en la vista "obtenerEmbarcacionesView".</p>
     *
     * @return ModelAndView con la vista y la lista de embarcaciones.
     */
    @GetMapping("/verEmbarcaciones")
    public ModelAndView obtenerEmbarcaciones() {
        List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
        ModelAndView modelAndView = new ModelAndView("obtenerEmbarcacionesView");
        modelAndView.addObject("embarcaciones", embarcaciones);
        return modelAndView;
    }
}
