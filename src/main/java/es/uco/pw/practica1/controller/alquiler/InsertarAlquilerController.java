package es.uco.pw.practica1.controller.alquiler;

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
//    private final PasajeroRepository pasajeroRepository;
    private final SocioRepository socioRepository;
//    private final EmbarcacionRepository embarcacionRepository;

    public InsertarAlquilerController(
            AlquilerRepository alquilerRepository,
            PasajeroRepository pasajeroRepository,
            SocioRepository socioRepository,
            EmbarcacionRepository embarcacionRepository) {

        this.alquilerRepository = alquilerRepository;
//        this.pasajeroRepository = pasajeroRepository;
        this.socioRepository = socioRepository;
//        this.embarcacionRepository = embarcacionRepository;
    }

    // ===============================
    // MOSTRAR FORMULARIO
    // ===============================
    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        mv.addObject("socios", socioRepository.obtenerSocios());
        mv.addObject("embarcacionesDisponibles", List.of());
        return mv;
    }

    // ===============================
    // BUSCAR EMBARCACIONES DISPONIBLES
    // ===============================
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

        List<Embarcacion> disponibles = alquilerRepository.buscarDisponibles(
                alquiler.getFechaInicio().toString(),
                alquiler.getFechaFin().toString()
        );

        mv.addObject("embarcacionesDisponibles", disponibles);
        mv.addObject("alquiler", alquiler);
        return mv;
    }

    // ===============================
    // GUARDAR ALQUILER
    // ===============================
    @PostMapping(value = "/insertarAlquiler", params = "guardar")
    public ModelAndView guardarAlquiler(
            @ModelAttribute("alquiler") Alquiler alquiler,
            @RequestParam(name = "pasajeros", required = false) List<String> pasajeros) {

        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("socios", socioRepository.obtenerSocios());

        if (alquiler.getMatriculaEmbarcacion() == null || alquiler.getMatriculaEmbarcacion().isEmpty()) {
            mv.addObject("mensaje", "⚠️ Seleccione una embarcación primero");
            return mv;
        }

        // ===============================
        // PASAJEROS (sin incluir al titular)
        // ===============================
        if (pasajeros != null && !pasajeros.isEmpty()) {
            pasajeros.remove(alquiler.getDniSocio()); // evitar duplicar titular
            alquiler.setPasajeros(pasajeros);
        } else {
            alquiler.setPasajeros(List.of());
        }

        // ===============================
        // CALCULAR PRECIO (MODELO)
        // ===============================
        alquiler.calcularPrecio();

        boolean insertado = alquilerRepository.addAlquiler(alquiler);

        if (!insertado) {
            mv.addObject("mensaje", "⚠️ Error al guardar el alquiler (aforo o fechas)");
            return mv;
        }

        mv.addObject("mensaje", "✔ Alquiler guardado correctamente");
        mv.addObject("alquiler", new Alquiler());
        mv.addObject("embarcacionesDisponibles", List.of());

        return mv;
    }
}
