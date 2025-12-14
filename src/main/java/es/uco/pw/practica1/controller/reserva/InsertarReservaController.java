package es.uco.pw.practica1.controller.reserva;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.ReservaRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador encargado de gestionar la inserción de nuevas reservas.
 * 
 * Permite mostrar el formulario de alta de reservas y procesar la información
 * introducida por el usuario, vinculando cada reserva con una embarcación
 * y un socio existentes.
 * 
 * @author TuNombre
 */
@Controller
public class InsertarReservaController {

    /**
     * Repositorio encargado de la persistencia de reservas.
     */
    private final ReservaRepository reservaRepository;

    /**
     * Repositorio de embarcaciones.
     * Se utiliza para obtener la lista de embarcaciones disponibles.
     */
    private final EmbarcacionRepository embarcacionRepository;

    /**
     * Repositorio de socios.
     * Se utiliza para obtener la lista de socios del sistema.
     */
    private final SocioRepository socioRepository;

    /**
     * Constructor del controlador.
     * 
     * @param reservaRepository repositorio de reservas
     * @param embarcacionRepository repositorio de embarcaciones
     * @param socioRepository repositorio de socios
     */
    public InsertarReservaController(ReservaRepository reservaRepository,
                                     EmbarcacionRepository embarcacionRepository,
                                     SocioRepository socioRepository) {
        this.reservaRepository = reservaRepository;
        this.embarcacionRepository = embarcacionRepository;
        this.socioRepository = socioRepository;
    }

    /**
     * Muestra el formulario para insertar una nueva reserva.
     * 
     * Carga en la vista la lista de embarcaciones y la lista de socios,
     * necesarias para seleccionar los datos de la reserva.
     * 
     * @return ModelAndView con la vista del formulario de reservas
     */
    @GetMapping("/insertarReserva")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarReservaView");
        mv.addObject("reserva", new Reserva());

        // Cargar listas de embarcaciones y socios
        List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
        List<Socio> socios = socioRepository.obtenerSocios();

        mv.addObject("embarcaciones", embarcaciones);
        mv.addObject("socios", socios);

        return mv;
    }

    /**
     * Procesa la inserción de una nueva reserva en el sistema.
     * 
     * Realiza validaciones básicas sobre la fecha, la embarcación
     * y el socio seleccionados antes de guardar la reserva.
     * 
     * @param reserva objeto Reserva recibido desde el formulario
     * @return ModelAndView con el resultado de la operación
     */
    @PostMapping("/insertarReserva")
    public ModelAndView insertarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("insertarReservaView");

        // Recargar listas para mantener el formulario funcional en caso de error
        mv.addObject("embarcaciones", embarcacionRepository.obtenerEmbarcaciones());
        mv.addObject("socios", socioRepository.obtenerSocios());

        try {
            // Validación de la fecha de reserva
            if (reserva.getFechaReserva() == null || reserva.getFechaReserva().isBefore(LocalDate.now())) {
                mv.addObject("mensaje", "⚠️ La fecha de reserva no puede ser anterior a hoy.");
                return mv;
            }

            // Validación de la embarcación seleccionada
            if (reserva.getMatriculaEmbarcacion() == null || reserva.getMatriculaEmbarcacion().isEmpty()) {
                mv.addObject("mensaje", "⚠️ Debes seleccionar una embarcación.");
                return mv;
            }

            // Validación del socio seleccionado
            if (reserva.getDniSocio() == null || reserva.getDniSocio().isEmpty()) {
                mv.addObject("mensaje", "⚠️ Debes seleccionar un socio.");
                return mv;
            }

            // Cálculo del precio e inserción de la reserva
            reserva.calcularPrecio();
            boolean exito = reservaRepository.addReserva(reserva);

            if (exito) {
                mv.addObject("mensaje",
                        "✅ Reserva guardada con éxito. Precio: " + reserva.getPrecio() + " €");
                mv.addObject("reserva", new Reserva()); // Limpiar formulario
            } else {
                mv.addObject("mensaje",
                        "⚠️ Error al guardar la reserva. La embarcación podría no estar disponible.");
            }

        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error técnico: " + e.getMessage());
        }

        return mv;
    }
}
