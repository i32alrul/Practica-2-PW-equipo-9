package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.repository.ReservaRepository;

/**
 * Controlador encargado de obtener y mostrar la lista completa de reservas.
 *
 * <p>Proporciona una vista con todas las reservas almacenadas en el sistema.
 * Ante un error durante la carga, se mostrará un mensaje informativo en la vista.</p>
 */
@Controller
public class ObtenerReservasController {

    /** Repositorio utilizado para acceder a las reservas. */
    private final ReservaRepository reservaRepository;

    /**
     * Constructor que inicializa el controlador con el repositorio necesario.
     *
     * @param reservaRepository Repositorio que gestiona la persistencia de reservas.
     */
    public ObtenerReservasController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    /**
     * GET: Obtiene todas las reservas del sistema.
     *
     * <p>Agrega la lista completa al modelo para su visualización.
     * Si ocurre algún error, añade un mensaje descriptivo.</p>
     *
     * @return ModelAndView con la vista "obtenerReservasView" y los datos cargados.
     */
    @GetMapping("/verReservas")
    public ModelAndView obtenerReservas() {
        ModelAndView mv = new ModelAndView("obtenerReservasView");

        try {
            // Obtener lista de reservas y enviarla a la vista
            mv.addObject("reservas", reservaRepository.obtenerReservas());
        } catch (Exception e) {
            // Manejo de errores: se informa en la vista
            mv.addObject("mensaje", "❌ Error al obtener las reservas: " + e.getMessage());
        }

        return mv;
    }
}
