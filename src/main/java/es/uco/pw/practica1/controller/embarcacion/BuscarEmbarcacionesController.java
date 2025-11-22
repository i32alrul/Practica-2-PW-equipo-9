package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

/**
 * Controlador encargado de la búsqueda y filtrado de embarcaciones.
 *
 * <p>Permite listar todas las embarcaciones disponibles o filtrar
 * por tipo de embarcación según un parámetro opcional.</p>
 */
@Controller
public class BuscarEmbarcacionesController {

    /** Repositorio para acceder a la información de embarcaciones. */
    private final EmbarcacionRepository embarcacionRepository;

    /**
     * Constructor que inicializa el repositorio de embarcaciones.
     *
     * @param embarcacionRepository Repositorio para consultar embarcaciones.
     */
    public BuscarEmbarcacionesController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
    }

    /**
     * Método que procesa la solicitud GET para buscar embarcaciones.
     *
     * <p>Si se proporciona el parámetro "tipo", filtra las embarcaciones
     * por ese tipo; si no se proporciona, se muestran todas las disponibles.</p>
     *
     * @param tipo Tipo de embarcación a filtrar (opcional).
     * @return ModelAndView con la vista "buscarEmbarcacionesView" y la lista
     *         de embarcaciones bajo la clave "embarcaciones". Incluye mensajes
     *         de error en caso de fallo en la consulta.
     */
    @GetMapping("/buscarEmbarcaciones")
    public ModelAndView buscarEmbarcaciones(@RequestParam(required = false) String tipo) {
        ModelAndView modelAndView = new ModelAndView("buscarEmbarcacionesView");

        try {
            List<Embarcacion> disponibles;

            // Filtrado por tipo si se especifica, de lo contrario listamos disponibles
            if (tipo != null && !tipo.isEmpty()) {
                disponibles = embarcacionRepository.buscarPorTipo(tipo);
            } else {
                disponibles = embarcacionRepository.buscarDisponibles();
            }

            modelAndView.addObject("embarcaciones", disponibles);

        } catch (Exception e) {
            // Mensaje de error en caso de excepción durante la consulta
            modelAndView.addObject("mensaje", " Error al buscar embarcaciones: " + e.getMessage());
        }

        return modelAndView;
    }
}
