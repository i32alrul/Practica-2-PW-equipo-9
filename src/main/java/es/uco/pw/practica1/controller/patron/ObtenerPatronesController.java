package es.uco.pw.practica1.controller.patron;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador encargado de la recuperación y visualización 
 * de todos los patrones registrados en el sistema.
 *
 * <p>Este controlador consulta la base de datos mediante el
 * {@link PatronRepository} y construye una vista donde se muestran
 * los patrones disponibles. La operación no requiere parámetros y
 * se utiliza principalmente con fines de administración y consulta.</p>
 */
@Controller
public class ObtenerPatronesController {

    private final PatronRepository patronRepository;
    private static final Logger logger = LoggerFactory.getLogger(ObtenerPatronesController.class);

    /**
     * Crea el controlador e inicializa el repositorio de patrones.
     *
     * <p>Este repositorio utiliza un archivo de propiedades SQL que
     * contiene las consultas necesarias para acceder a la información,
     * el cual se configura explícitamente en el constructor.</p>
     *
     * @param patronRepository Repositorio responsable de la gestión de patrones.
     */
    public ObtenerPatronesController(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * GET: Obtiene la lista completa de patrones existentes en la base de datos.
     *
     * <p>Tras la recuperación, la lista se añade al modelo bajo la clave "patrones"
     * para que pueda ser mostrada en la vista correspondiente. En caso de no
     * recibir una lista válida (null), se asigna una lista vacía para evitar errores
     * de renderizado en la interfaz.</p>
     *
     * @return ModelAndView configurado con la vista "obtenerPatronesView"
     *         y la lista de patrones obtenida.
     */
    @GetMapping("/verPatrones")
    public ModelAndView obtenerPatrones() {

        // Solicitar lista de patrones al repositorio
        List<Patron> patrones = patronRepository.obtenerPatrones();

        // Evitar valores nulos para asegurar una correcta renderización
        if (patrones == null) {
            patrones = Collections.emptyList();
        }

        // Registro informativo del número de patrones recuperados
        logger.info("ObtenerPatronesController: returning {} patrones", patrones.size());

        // Preparación de la vista
        ModelAndView modelAndView = new ModelAndView("obtenerPatronesView");
        modelAndView.addObject("patrones", patrones);

        return modelAndView;
    }

    /**
     * Punto destinado a manejo de errores asociado a esta vista.
     *
     * <p>Actualmente no implementa lógica adicional, pero sirve como
     * extensión natural para posibles redirecciones, mensajes de error
     * o control de excepciones específicas relacionadas con la gestión
     * de patrones.</p>
     */
    // (Método de manejo de errores pendiente de implementación)

}
