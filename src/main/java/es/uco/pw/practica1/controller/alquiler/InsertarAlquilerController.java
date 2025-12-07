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
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.PasajeroRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;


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
        mv.addObject("embarcaciones", List.of()); // inicialmente vacía

        return mv;
    }

    @PostMapping("/insertarAlquiler")
public ModelAndView insertarAlquiler(@ModelAttribute("alquiler") Alquiler alquiler,
                                     @ModelAttribute(name = "pasajeros") List<String> pasajeros,
                                     @RequestParam(name="accion") String accion) {

    ModelAndView mv = new ModelAndView("insertarAlquilerView");
    mv.addObject("socios", socioRepository.obtenerSocios());

    // Validar fechas antes de buscar barcos
    if (alquiler.getFechaInicio() == null || alquiler.getFechaFin() == null ||
        alquiler.getFechaFin().isBefore(alquiler.getFechaInicio())) {

        mv.addObject("mensaje", "⚠️ Seleccione fechas válidas primero");
        mv.addObject("embarcacionesDisponibles", List.of());
        return mv;
    }

    // Buscar barcos disponibles
    List<Embarcacion> disponibles =
        embarcacionRepository.buscarEmbarcacionesDisponibles(
            alquiler.getFechaInicio(), alquiler.getFechaFin());

    mv.addObject("embarcacionesDisponibles", disponibles);

    // Si la acción es solo buscar barcos → NO guardamos aún
    if ("buscar".equals(accion)) {
        return mv;
    }

    // ----- Desde aquí solo si pulsó Guardar -----

    if (disponibles.stream()
            .noneMatch(e -> e.getMatricula().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()))) {
        mv.addObject("mensaje", "❌ La embarcación no está disponible");
        return mv;
    }

    // Calcular precio
    long dias = java.time.temporal.ChronoUnit.DAYS.between(
            alquiler.getFechaInicio(), alquiler.getFechaFin());
    alquiler.setPrecio(Math.max(1, dias) * 20.0);

    boolean insertado = alquilerRepository.addAlquiler(alquiler);

    if (!insertado) {
        mv.addObject("mensaje", "⚠ Error al guardar el alquiler");
        return mv;
    }

    pasajeros.remove(alquiler.getDniSocio());
    pasajeroRepository.savePasajeros(alquilerRepository.obtenerUltimoIdInsertado(), pasajeros);

    mv.addObject("mensaje", "✔ Alquiler guardado correctamente");
    mv.addObject("alquiler", new Alquiler());
    mv.addObject("embarcacionesDisponibles", List.of());

    return mv;
}

}
