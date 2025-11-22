package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

/**
 * Controlador encargado de gestionar la eliminación de embarcaciones.
 *
 * <p>Permite mostrar la lista de embarcaciones, seleccionar una para eliminar,
 * realizar validaciones previas (alquileres activos o reservas existentes) y
 * ejecutar la eliminación en la base de datos.</p>
 *
 * <p>Incluye manejo de errores y proporciona mensajes claros sobre el resultado
 * de la operación.</p>
 */
@Controller
public class EliminarEmbarcacionController {

    /** Repositorio para acceder y modificar datos de embarcaciones. */
    private final EmbarcacionRepository embarcacionRepository;

    /**
     * Construye el controlador e inicializa el repositorio de embarcaciones.
     *
     * @param embarcacionRepository Repositorio para acceder a las embarcaciones.
     */
    public EliminarEmbarcacionController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.embarcacionRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * Muestra la lista de embarcaciones disponibles para seleccionar cuál eliminar.
     *
     * @return ModelAndView con la vista "eliminarEmbarcacionView" y los datos:
     *         <ul>
     *             <li><b>embarcaciones</b>: lista de embarcaciones.</li>
     *             <li><b>mensaje</b>: mensaje de error en caso de excepción.</li>
     *         </ul>
     */
    @GetMapping("/eliminarEmbarcacion")
    public ModelAndView mostrarEmbarcaciones() {
        ModelAndView modelAndView = new ModelAndView("eliminarEmbarcacionView");
        try {
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            modelAndView.addObject("embarcaciones", embarcaciones);
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al cargar las embarcaciones: " + e.getMessage());
        }
        return modelAndView;
    }

    /**
     * Procesa la eliminación de una embarcación desde el formulario de la vista.
     *
     * @param matricula Matrícula de la embarcación a eliminar.
     * @return ModelAndView con el resultado de la eliminación.
     */
    @PostMapping("/eliminarEmbarcacion")
    public ModelAndView eliminarEmbarcacionDirecto(@RequestParam("matricula") String matricula) {
        // Reutiliza el método central de eliminación
        return procesarEliminacion(matricula);
    }

    /**
     * Procesa la eliminación de la embarcación indicada por matrícula.
     *
     * <p>Se realizan validaciones previas:
     * <ul>
     *     <li>Si la embarcación está alquilada.</li>
     *     <li>Si tiene reservas activas.</li>
     * </ul>
     * Solo se permite la eliminación si no existen conflictos.</p>
     *
     * @param matricula Matrícula de la embarcación a eliminar.
     * @return ModelAndView con la vista "resultadoEliminacionView" y atributos:
     *         <ul>
     *             <li><b>mensaje</b>: texto explicativo del resultado.</li>
     *             <li><b>exito</b>: boolean indicando si la operación fue correcta.</li>
     *         </ul>
     */
    @PostMapping("/procesarEliminacion")
    public ModelAndView procesarEliminacion(@RequestParam("matricula") String matricula) {
        ModelAndView modelAndView = new ModelAndView("resultadoEliminacionView");
        try {
            // Buscar la embarcación
            Embarcacion embarcacion = embarcacionRepository.obtenerEmbarcaciones().stream()
                .filter(e -> e.getMatricula().equals(matricula))
                .findFirst()
                .orElse(null);

            if (embarcacion == null) {
                modelAndView.addObject("mensaje", "Error: No se encontró la embarcación con matrícula " + matricula);
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            // Validación: embarcación alquilada
            boolean estaAlquilada = embarcacionRepository.estaAlquilada(matricula);
            if (estaAlquilada) {
                modelAndView.addObject("mensaje", "No se puede eliminar la embarcación '" + embarcacion.getNombre() +
                           "' porque actualmente está alquilada. Debe finalizar el alquiler antes de eliminarla.");
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            // Validación: reservas activas
            boolean tieneReservas = embarcacionRepository.tieneReservas(matricula);
            if (tieneReservas) {
                modelAndView.addObject("mensaje", "No se puede eliminar la embarcación '" + embarcacion.getNombre() +
                           "' porque tiene reservas activas. Debe cancelar las reservas antes de eliminarla.");
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            // Eliminación final
            boolean eliminacionExitosa = embarcacionRepository.eliminarEmbarcacion(matricula);
            if (eliminacionExitosa) {
                modelAndView.addObject("mensaje", "Embarcación '" + embarcacion.getNombre() +
                           "' (Matrícula: " + matricula + ") eliminada correctamente de la base de datos.");
                modelAndView.addObject("exito", true);
            } else {
                modelAndView.addObject("mensaje", "Error: No se pudo eliminar la embarcación de la base de datos.");
                modelAndView.addObject("exito", false);
            }

        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al eliminar la embarcación: " + e.getMessage());
            modelAndView.addObject("exito", false);
        }

        return modelAndView;
    }

    /**
     * Método auxiliar para probar la eliminación mediante GET (solo pruebas rápidas).
     *
     * @param matricula Matrícula de la embarcación a eliminar.
     * @return ModelAndView con el resultado de la eliminación.
     */
    @GetMapping("/eliminarEmbarcacion/{matricula}")
    public ModelAndView eliminarPorGet(@PathVariable("matricula") String matricula) {
        return procesarEliminacion(matricula);
    }
}
