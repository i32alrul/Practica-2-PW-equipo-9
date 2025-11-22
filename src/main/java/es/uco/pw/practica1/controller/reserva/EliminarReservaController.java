package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.repository.ReservaRepository;

/**
 * Controlador encargado de gestionar la eliminación de reservas.
 *
 * <p>Permite al usuario borrar una reserva existente a partir de su ID,
 * mostrando posteriormente un mensaje con el resultado de la operación.</p>
 */
@Controller
public class EliminarReservaController {

    /** Repositorio que gestiona el acceso y manipulación de reservas. */
    private final ReservaRepository reservaRepository;

    /**
     * Constructor que inicializa el controlador con el repositorio necesario.
     *
     * @param reservaRepository Repositorio de reservas del sistema.
     */
    public EliminarReservaController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    /**
     * GET: Elimina una reserva a partir de su identificador.
     *
     * <p>Procesa la petición de borrado, comprobando si la operación
     * se realizó correctamente. En función del resultado, añade un
     * mensaje adecuado a la vista de respuesta.</p>
     *
     * @param id Identificador único de la reserva a eliminar.
     * @return Vista "resultadoEliminarReservaView" con un mensaje
     *         sobre el estado final de la operación.
     */
    @GetMapping("/eliminarReserva")
    public ModelAndView eliminarReserva(@RequestParam("id") int id) {
        ModelAndView mv = new ModelAndView("resultadoEliminarReservaView");

        try {
            boolean exito = reservaRepository.eliminarReserva(id);

            if (exito) {
                mv.addObject("mensaje", "Reserva eliminada correctamente");
            } else {
                mv.addObject("mensaje", "No se encontró la reserva con ID " + id);
            }

        } catch (Exception e) {
            mv.addObject("mensaje", "Error al eliminar la reserva: " + e.getMessage());
        }

        return mv;
    }
}
