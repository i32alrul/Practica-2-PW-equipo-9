package es.uco.pw.practica1.controller.socio;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador encargado de obtener la lista de todos los socios del sistema.
 * <p>
 * Permite recuperar los datos de los socios desde la base de datos y mostrarlos
 * en la vista correspondiente.
 * </p>
 */
@Controller
public class ObtenerSociosController {

    /** Repositorio utilizado para acceder a los datos de los socios. */
    private final SocioRepository socioRepository;

    /**
     * Crea una nueva instancia del controlador para obtener socios.
     * 
     * @param socioRepository el repositorio que proporciona acceso a los datos de socios
     */
    public ObtenerSociosController(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
        this.socioRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene todos los socios registrados en la base de datos y los envía
     * a la vista correspondiente.
     * 
     * @return un {@link ModelAndView} que contiene la vista {@code obtenerSociosView}
     *         y un atributo {@code socios} con la lista de todos los socios
     */
    @GetMapping("/obtenerSocios")
    public ModelAndView obtenerSocios() {
        List<Socio> socios = socioRepository.obtenerSocios();
        ModelAndView model = new ModelAndView("obtenerSociosView");
        model.addObject("socios", socios);
        return model;
    }
}
