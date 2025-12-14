package es.uco.pw.practica1.controller.reserva;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion; // <--- Cambio importante
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.ReservaRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository; // <--- Cambio importante
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador responsable de gestionar la inserción de nuevas reservas.
 * ACTUALIZADO: Adaptado para vincular reservas a EMBARCACIONES en lugar de Patrones.
 */
@Controller
public class InsertarReservaController {

    private final ReservaRepository reservaRepository;
    private final EmbarcacionRepository embarcacionRepository; // <--- Ahora usamos este repo
    private final SocioRepository socioRepository;

    public InsertarReservaController(ReservaRepository reservaRepository,
                                     EmbarcacionRepository embarcacionRepository,
                                     SocioRepository socioRepository) {
        this.reservaRepository = reservaRepository;
        this.embarcacionRepository = embarcacionRepository;
        this.socioRepository = socioRepository;
    }

    /**
     * Muestra el formulario para insertar una nueva reserva.
     * Carga la lista de EMBARCACIONES y Socios.
     */
    @GetMapping("/insertarReserva")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarReservaView");
        mv.addObject("reserva", new Reserva());

        // Añadir listas de embarcaciones y socios a la vista
        List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
        List<Socio> socios = socioRepository.obtenerSocios();

        mv.addObject("embarcaciones", embarcaciones); // <--- Enviamos barcos
        mv.addObject("socios", socios);

        return mv;
    }

    /**
     * Procesa la inserción de la reserva.
     */
    @PostMapping("/insertarReserva")
    public ModelAndView insertarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("insertarReservaView");

        // Recargar listas para que el formulario no se rompa si hay error
        mv.addObject("embarcaciones", embarcacionRepository.obtenerEmbarcaciones());
        mv.addObject("socios", socioRepository.obtenerSocios());

        try {
            // 1. Validación de fecha
            if (reserva.getFechaReserva() == null || reserva.getFechaReserva().isBefore(LocalDate.now())) {
                mv.addObject("mensaje", "⚠️ La fecha de reserva no puede ser anterior a hoy.");
                return mv;
            }

            // 2. Validación de barco seleccionado
            if (reserva.getMatriculaEmbarcacion() == null || reserva.getMatriculaEmbarcacion().isEmpty()) {
                mv.addObject("mensaje", "⚠️ Debes seleccionar una embarcación.");
                return mv;
            }

            // 3. Validación de socio seleccionado
            if (reserva.getDniSocio() == null || reserva.getDniSocio().isEmpty()) {
                mv.addObject("mensaje", "⚠️ Debes seleccionar un socio.");
                return mv;
            }

            // 4. Calcular precio e insertar
            reserva.calcularPrecio();
            boolean exito = reservaRepository.addReserva(reserva);

            if (exito) {
                mv.addObject("mensaje", "✅ Reserva guardada con éxito. Precio: " + reserva.getPrecio() + " €");
                mv.addObject("reserva", new Reserva()); // Limpiar formulario
            } else {
                mv.addObject("mensaje", "⚠️ Error al guardar en base de datos. Verifica si el barco ya está ocupado.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mv.addObject("mensaje", "❌ Error técnico: " + e.getMessage());
        }

        return mv;
    }
}