package es.uco.pw.practica1.controller.reserva;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.ReservaRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador responsable de gestionar la inserción de nuevas reservas.
 * 
 * Proporciona los endpoints para:
 * <ul>
 *   <li>Mostrar el formulario de creación de reservas.</li>
 *   <li>Procesar la inserción de una nueva reserva.</li>
 * </ul>
 * 
 * Utiliza los repositorios de {@link Reserva}, {@link Patron} y {@link Socio}
 * para interactuar con la capa de datos.
 */
@Controller
public class InsertarReservaController {

    private final ReservaRepository reservaRepository;
    private final PatronRepository patronRepository;
    private final SocioRepository socioRepository;

    /**
     * Constructor del controlador.
     * 
     * @param reservaRepository Repositorio para gestionar reservas.
     * @param patronRepository  Repositorio para acceder a patrones.
     * @param socioRepository   Repositorio para acceder a socios.
     */
    public InsertarReservaController(ReservaRepository reservaRepository,
                                     PatronRepository patronRepository,
                                     SocioRepository socioRepository) {
        this.reservaRepository = reservaRepository;
        this.patronRepository = patronRepository;
        this.socioRepository = socioRepository;
    }

    /**
     * Muestra el formulario para insertar una nueva reserva.
     * 
     * Se cargan las listas de patrones y socios disponibles para mostrar en los
     * campos seleccionables del formulario.
     *
     * @return Vista del formulario de inserción de reservas con los datos necesarios.
     */
    @GetMapping("/insertarReserva")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarReservaView");
        mv.addObject("reserva", new Reserva());

        // Añadir listas de patrones y socios a la vista
        List<Patron> patrones = patronRepository.obtenerPatrones();
        List<Socio> socios = socioRepository.obtenerSocios();

        mv.addObject("patrones", patrones);
        mv.addObject("socios", socios);

        return mv;
    }

    /**
     * Procesa los datos enviados desde el formulario de inserción de reserva.
     * 
     * Valida que:
     * <ul>
     *   <li>La fecha no sea anterior al día actual.</li>
     *   <li>El patrón asociado exista.</li>
     * </ul>
     * 
     * Si las validaciones son correctas:
     * <ul>
     *   <li>Calcula el precio de la reserva.</li>
     *   <li>Intenta insertar la reserva en el repositorio.</li>
     * </ul>
     *
     * @param reserva Objeto {@link Reserva} cargado automáticamente desde el formulario.
     * @return Vista con el resultado del proceso (éxito o error).
     */
    @PostMapping("/insertarReserva")
    public ModelAndView insertarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("insertarReservaView");

        // Recargar listas para evitar perder campos en la vista
        mv.addObject("patrones", patronRepository.obtenerPatrones());
        mv.addObject("socios", socioRepository.obtenerSocios());

        try {
            // Validación de fecha
            if (reserva.getFechaReserva().isBefore(LocalDate.now())) {
                mv.addObject("mensaje", "⚠️ La fecha de reserva no puede ser anterior a hoy.");
                return mv;
            }

            // Validación del patrón asociado
            if (!patronRepository.existePatron(reserva.getPatron())) {
                mv.addObject("mensaje", "⚠️ El patrón con DNI " + reserva.getPatron() + " no existe.");
                return mv;
            }

            // Calcular el precio antes de guardar
            reserva.calcularPrecio();

            // Insertar la reserva
            boolean exito = reservaRepository.addReserva(reserva);

            if (exito) {
                mv.addObject("mensaje", "✅ Reserva insertada correctamente. Precio: " + reserva.getPrecio() + " €");
                mv.addObject("reserva", new Reserva()); // Reset del formulario
            } else {
                mv.addObject("mensaje", "⚠️ No se pudo insertar la reserva (verifica los datos).");
            }

        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error al insertar la reserva: " + e.getMessage());
        }

        return mv;
    }

}
