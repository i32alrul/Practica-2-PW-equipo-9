package es.uco.pw.practica1.controller.embarcacion;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository; // <--- Cambio Importante
import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class BuscarDisponiblesPorFechaController {

    // Usamos AlquilerRepository porque es el que tiene el método 'buscarDisponibles'
    private final AlquilerRepository alquilerRepository;
    private final SocioRepository socioRepository;

    public BuscarDisponiblesPorFechaController(
            AlquilerRepository alquilerRepository,
            SocioRepository socioRepository) {
        this.alquilerRepository = alquilerRepository;
        this.socioRepository = socioRepository;
    }

    @GetMapping("/buscarDisponibles")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("buscarDisponiblesView");
        mv.addObject("socios", socioRepository.obtenerSocios());
        mv.addObject("embarcacionesDisponibles", null);
        return mv;
    }

    @PostMapping("/buscarDisponibles")
    public ModelAndView procesarBusqueda(
            @RequestParam("dniSocio") String dniSocio,
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        ModelAndView mv = new ModelAndView("buscarDisponiblesView");
        mv.addObject("socios", socioRepository.obtenerSocios()); // Siempre visible para no romper la vista

        // Validación básica
        if (inicio == null || fin == null) {
            mv.addObject("error", "⚠ Debes introducir ambas fechas.");
            return mv;
        }

        if (fin.isBefore(inicio)) {
            mv.addObject("error", "⚠ La fecha de fin no puede ser anterior a la de inicio.");
            return mv;
        }

        try {
            // CORRECCIÓN: Usamos AlquilerRepository y convertimos LocalDate a String
            List<Embarcacion> disponibles = alquilerRepository.buscarDisponibles(inicio.toString(), fin.toString());

            // Enviar los valores de vuelta a la vista
            mv.addObject("dniSocio", dniSocio);
            mv.addObject("fechaInicio", inicio);
            mv.addObject("fechaFin", fin);
            mv.addObject("embarcacionesDisponibles", disponibles);

            if (disponibles.isEmpty()) {
                mv.addObject("error", "❌ No hay embarcaciones disponibles en esas fechas.");
            } else {
                mv.addObject("mensaje", "✔ Se han encontrado " + disponibles.size() + " embarcaciones disponibles.");
            }

        } catch (Exception e) {
            mv.addObject("error", "❌ Error técnico al buscar: " + e.getMessage());
        }

        return mv;
    }
}