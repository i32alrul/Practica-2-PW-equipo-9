package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.repository.ReservaRepository;

/**
 * Controlador encargado de gestionar la edición y actualización
 * de reservas existentes en el sistema.
 *
 * <p>Permite cargar una reserva específica para su modificación y
 * posteriormente procesar los cambios enviados por el usuario.</p>
 */
@Controller
public class ActualizarReservaController {

    /** Repositorio para acceder y manipular las reservas almacenadas. */
    private final ReservaRepository reservaRepository;

    /**
     * Constructor que inicializa el controlador con el repositorio necesario.
     *
     * @param reservaRepository Repositorio de reservas del sistema.
     */
    public ActualizarReservaController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    /**
     * GET: Muestra el formulario de edición de una reserva concreta.
     *
     * <p>Busca la reserva correspondiente al ID recibido. En caso de error,
     * se añade un mensaje informativo a la vista.</p>
     *
     * @param id Identificador único de la reserva a editar.
     * @return Vista "editarReservaView" con la reserva cargada si existe.
     */
    @GetMapping("/editarReserva/{id}")
    public ModelAndView mostrarFormularioEdicion(@PathVariable int id) {
        ModelAndView mv = new ModelAndView("editarReservaView");

        try {
            // Recuperación manual entre todas las reservas disponibles
            Reserva reserva = reservaRepository.obtenerReservas()
                    .stream()
                    .filter(r -> r.getId() == id)
                    .findFirst()
                    .orElse(null);

            mv.addObject("reserva", reserva);

        } catch (Exception e) {
            mv.addObject("mensaje", "Error al cargar la reserva: " + e.getMessage());
        }

        return mv;
    }

    /**
     * POST: Procesa los cambios realizados sobre una reserva existente.
     *
     * <p>Recibe un objeto {@link Reserva} ya rellenado desde el formulario, e
     * intenta actualizarlo a través del repositorio. Responde con una vista que
     * muestra el resultado de la operación.</p>
     *
     * @param reserva Objeto reserva con la información modificada.
     * @return Vista "resultadoActualizarReservaView" con el mensaje final.
     */
    @PostMapping("/editarReserva")
    public ModelAndView actualizarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("resultadoActualizarReservaView");

        try {
            boolean exito = reservaRepository.actualizarReserva(reserva);

            if (exito) {
                mv.addObject("mensaje", "Reserva actualizada correctamente");
            } else {
                mv.addObject("mensaje", "No se pudo actualizar la reserva.");
            }

        } catch (Exception e) {
            mv.addObject("mensaje", "Error al actualizar: " + e.getMessage());
        }

        return mv;
    }
}
