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
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class BuscarDisponiblesPorFechaController {

    private final EmbarcacionRepository embarcacionRepository;

    public BuscarDisponiblesPorFechaController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
    }

    @GetMapping("/buscarDisponibles")
    public ModelAndView mostrarFormulario() {
        return new ModelAndView("buscarDisponiblesView");
    }

    @PostMapping("/buscarDisponibles")
    public ModelAndView procesarBusqueda(
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        ModelAndView model = new ModelAndView("buscarDisponiblesView");

        if (fin.isBefore(inicio)) {
            model.addObject("mensaje", "⚠ La fecha fin no puede ser anterior a la fecha inicio.");
            return model;
        }

        List<Embarcacion> disponibles = embarcacionRepository.buscarEmbarcacionesDisponibles(inicio, fin);

        model.addObject("disponibles", disponibles);
        model.addObject("mensaje",
                disponibles.isEmpty() ? "❌ No hay embarcaciones disponibles." : "✔ Embarcaciones encontradas.");

        return model;
    }
}

