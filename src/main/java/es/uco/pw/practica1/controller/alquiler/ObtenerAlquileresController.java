package es.uco.pw.practica1.controller.alquiler;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.repository.AlquilerRepository;

/**
 * Controlador encargado de obtener y mostrar la lista de alquileres registrados
 * en el sistema.  
 * 
 * <p>Este controlador gestiona la petición para visualizar todos los alquileres
 * almacenados en el repositorio y envía los datos a la vista correspondiente.</p>
 * 
 */
@Controller
public class ObtenerAlquileresController {

    /** Repositorio para acceder a los datos de alquileres. */
    private final AlquilerRepository alquilerRepository;

    /**
     * Constructor que inicializa el repositorio de alquileres.
     *
     * @param alquilerRepository Repositorio usado para recuperar los alquileres.
     */
    public ObtenerAlquileresController(AlquilerRepository alquilerRepository) {
        this.alquilerRepository = alquilerRepository;
    }

    /**
     * Gestiona la petición GET a <code>/verAlquileres</code>.  
     * 
     * <p>Obtiene todos los alquileres almacenados en el sistema y los envía a la
     * vista <i>obtenerAlquileresView</i> para su visualización.</p>
     *
     * @return Un objeto {@link ModelAndView} con la vista y la lista de alquileres.
     */
    @GetMapping("/verAlquileres")
    public ModelAndView obtenerAlquileres() {
        List<Alquiler> alquileres = alquilerRepository.obtenerAlquileres();
        ModelAndView mv = new ModelAndView("obtenerAlquileresView");
        mv.addObject("alquileres", alquileres);
        return mv;
    }
}
