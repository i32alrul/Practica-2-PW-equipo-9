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
 * Controlador para gestionar la visualización de los patrones existentes.
 * <p>
 * Proporciona una vista que lista todos los patrones registrados en el sistema,
 * obteniendo los datos a través del repositorio correspondiente.
 * </p>
 */
@Controller
public class ObtenerPatronesController {

    /** Repositorio para la gestión de datos de patrones. */
    private final PatronRepository patronRepository;
    
    /** Logger para registrar información sobre las operaciones del controlador. */
    private static final Logger logger = LoggerFactory.getLogger(ObtenerPatronesController.class);

    /**
     * Constructor que inyecta la dependencia del repositorio de patrones.
     *
     * @param patronRepository Repositorio para interactuar con los datos de patrones.
     */
    public ObtenerPatronesController(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * Maneja la solicitud GET para mostrar todos los patrones.
     * <p>
     * Obtiene la lista completa de patrones desde el repositorio y la pasa a la vista.
     * Se asegura de que la lista no sea nula para evitar errores en la renderización.
     * </p>
     *
     * @return Un {@link ModelAndView} que contiene la vista {@code obtenerPatronesView}
     *         y la lista de patrones.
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

}
