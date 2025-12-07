package es.uco.pw.practica1.controller.alquiler;

import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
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
        mv.addObject("embarcacionesDisponibles", List.of()); // inicialmente vacía

        return mv;
    }

    @PostMapping("/insertarAlquiler")
    public ModelAndView insertarAlquiler(
            @ModelAttribute("alquiler") Alquiler alquiler,
            @ModelAttribute(name = "pasajeros") List<String> pasajeros) {

        ModelAndView mv = new ModelAndView("insertarAlquilerView");

        mv.addObject("socios", socioRepository.obtenerSocios());

        try {
            // 1️⃣ Validación fechas
            if (alquiler.getFechaInicio() == null || alquiler.getFechaFin() == null ||
                alquiler.getFechaFin().isBefore(alquiler.getFechaInicio())) {

                mv.addObject("mensaje", "❌ Fechas inválidas.");
                mv.addObject("embarcacionesDisponibles", List.of());
                return mv;
            }

            // 2️⃣ Recargar barcos disponibles según fechas
            List<Embarcacion> disponibles =
                    embarcacionRepository.buscarEmbarcacionesDisponibles(
                            alquiler.getFechaInicio(), alquiler.getFechaFin());

            mv.addObject("embarcacionesDisponibles", disponibles);

            // 3️⃣ Validar socio titular
            Socio socio = socioRepository.obtenerSocioPorDni(alquiler.getDniSocio());
            if (socio == null) {
                mv.addObject("mensaje", "❌ El socio no existe.");
                return mv;
            }

            // 4️⃣ Validar embarcación seleccionada
            Embarcacion barco = disponibles.stream()
                    .filter(e -> e.getMatricula().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()))
                    .findFirst().orElse(null);

            if (barco == null) {
                mv.addObject("mensaje", "❌ La embarcación no está disponible en esas fechas.");
                return mv;
            }

            // 5️⃣ Precio
            long dias = ChronoUnit.DAYS.between(alquiler.getFechaInicio(), alquiler.getFechaFin());
            if (dias < 1) dias = 1;
            alquiler.setPrecio(dias * 20.0);

            // 6️⃣ Guardar alquiler
            boolean insertado = alquilerRepository.addAlquiler(alquiler);
            if (!insertado) {
                mv.addObject("mensaje", "⚠ Error al guardar alquiler.");
                return mv;
            }

            int idAlquiler = alquilerRepository.obtenerUltimoIdInsertado();

            // 7️⃣ Guardar pasajeros → Evitar insertar al socio titular
            if (pasajeros != null) {
                pasajeros.remove(alquiler.getDniSocio());
                pasajeroRepository.savePasajeros(idAlquiler, pasajeros);
            }

            mv.addObject("mensaje",
                    "✔ Alquiler registrado con éxito. Precio: " + alquiler.getPrecio() + "€");

            mv.addObject("alquiler", new Alquiler());
            mv.addObject("embarcacionesDisponibles", List.of());

        } catch (Exception e) {
            e.printStackTrace();
            mv.addObject("mensaje", "❌ Error técnico: " + e.getMessage());
        }

        return mv;
    }
}
