package es.uco.pw.practica1.controller.alquiler;

import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.PasajeroRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class InsertarAlquilerController {

    private final AlquilerRepository alquilerRepository;
    private final PasajeroRepository pasajeroRepository;
    private final SocioRepository socioRepository;
    private final EmbarcacionRepository embarcacionRepository;

    public InsertarAlquilerController(
            AlquilerRepository alquilerRepository,
            PasajeroRepository pasajeroRepository,
            SocioRepository socioRepository,
            EmbarcacionRepository embarcacionRepository) {

        this.alquilerRepository = alquilerRepository;
        this.pasajeroRepository = pasajeroRepository;
        this.socioRepository = socioRepository;
        this.embarcacionRepository = embarcacionRepository;
    }

    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        mv.addObject("socios", socioRepository.obtenerSocios());
        mv.addObject("embarcacionesDisponibles", List.of());
        return mv;
    }

    @PostMapping(value = "/insertarAlquiler", params = "buscar")
    public ModelAndView buscarBarcos(@ModelAttribute("alquiler") Alquiler alquiler) {

        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("socios", socioRepository.obtenerSocios());

        if (alquiler.getFechaInicio() == null || alquiler.getFechaFin() == null
                || alquiler.getFechaFin().isBefore(alquiler.getFechaInicio())) {
            mv.addObject("mensaje", "⚠️ Seleccione fechas válidas primero");
            mv.addObject("embarcacionesDisponibles", List.of());
            return mv;
        }

        List<Embarcacion> disponibles =
                embarcacionRepository.buscarEmbarcacionesDisponibles(
                        alquiler.getFechaInicio(), alquiler.getFechaFin());

        mv.addObject("embarcacionesDisponibles", disponibles);
        return mv;
    }

    @PostMapping(value = "/insertarAlquiler", params = "guardar")
    public ModelAndView guardarAlquiler(
            @ModelAttribute("alquiler") Alquiler alquiler,
            @RequestParam(name = "pasajeros", required = false) List<String> pasajeros) {

        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("socios", socioRepository.obtenerSocios());

        // Validación simple: si no hay barco → no se puede guardar
        if (alquiler.getMatriculaEmbarcacion() == null || alquiler.getMatriculaEmbarcacion().isEmpty()) {
            mv.addObject("mensaje", "⚠️ Seleccione una embarcación primero");
            return mv;
        }

        // Calcular precio
        long dias = ChronoUnit.DAYS.between(alquiler.getFechaInicio(), alquiler.getFechaFin());
        alquiler.setPrecio(Math.max(1, dias) * 20.0);

        boolean insertado = alquilerRepository.addAlquiler(alquiler);

        if (!insertado) {
            mv.addObject("mensaje", "⚠️ Error al guardar el alquiler");
            return mv;
        }

        int idAlquiler = alquilerRepository.obtenerUltimoIdInsertado();

        // Guardar pasajeros (menos el titular)
        if (pasajeros != null) {
            pasajeros.remove(alquiler.getDniSocio());
            pasajeroRepository.savePasajeros(idAlquiler, pasajeros);
        }

        mv.addObject("mensaje", "✔ Alquiler guardado correctamente");
        mv.addObject("alquiler", new Alquiler());
        mv.addObject("embarcacionesDisponibles", List.of());

        return mv;
    }
}
