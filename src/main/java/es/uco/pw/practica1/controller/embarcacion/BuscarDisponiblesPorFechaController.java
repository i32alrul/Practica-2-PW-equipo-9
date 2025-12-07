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
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class BuscarDisponiblesPorFechaController {

    private final EmbarcacionRepository embarcacionRepository;
    private final SocioRepository socioRepository;

    public BuscarDisponiblesPorFechaController(
            EmbarcacionRepository embarcacionRepository,
            SocioRepository socioRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.socioRepository = socioRepository;
    }

    @GetMapping("/buscarDisponibles")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("buscarDisponiblesView");
        mv.addObject("socios", socioRepository.obtenerSocios());
        return mv;
    }

    @PostMapping("/buscarDisponibles")
    public ModelAndView procesarBusqueda(
            @RequestParam("dniSocio") String dniSocio,
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        ModelAndView mv = new ModelAndView("buscarDisponiblesView");
        mv.addObject("socios", socioRepository.obtenerSocios()); // Siempre visible

        if (fin.isBefore(inicio)) {
            mv.addObject("error", "⚠ La fecha de fin no puede ser anterior a la de inicio.");
            return mv;
        }

        List<Embarcacion> disponibles =
                embarcacionRepository.buscarEmbarcacionesDisponibles(inicio, fin);

        // Enviar los valores de la búsqueda al siguiente paso
        mv.addObject("dniSocio", dniSocio);
        mv.addObject("fechaInicio", inicio);
        mv.addObject("fechaFin", fin);
        mv.addObject("embarcacionesDisponibles", disponibles);

        if (disponibles.isEmpty()) {
            mv.addObject("error", "❌ No hay embarcaciones disponibles en esas fechas.");
        } else {
            mv.addObject("mensaje", "✔ Embarcaciones disponibles encontradas.");
        }

        return mv;
    }
}
