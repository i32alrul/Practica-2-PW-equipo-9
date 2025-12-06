package es.uco.pw.practica1.controller.alquiler;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

/**
 * Controlador encargado de gestionar la inserción de nuevos alquileres.
 * <p>
 * Proporciona la vista del formulario y procesa la creación del alquiler,
 * validando socio, embarcación, fechas y disponibilidad.
 * </p>
 */
@Controller
public class InsertarAlquilerController {

    private final AlquilerRepository alquilerRepository;
    private final SocioRepository socioRepository;
    private final EmbarcacionRepository embarcacionRepository;

    /**
     * Constructor del controlador que inicializa los repositorios necesarios.
     *
     * @param alquilerRepository repositorio para operaciones de alquileres
     * @param socioRepository repositorio para operaciones sobre socios
     * @param embarcacionRepository repositorio para embarcaciones
     */
    public InsertarAlquilerController(AlquilerRepository alquilerRepository,
                                      SocioRepository socioRepository,
                                      EmbarcacionRepository embarcacionRepository) {
        this.alquilerRepository = alquilerRepository;
        this.socioRepository = socioRepository;
        this.embarcacionRepository = embarcacionRepository;
    }

    /**
     * Muestra el formulario para registrar un nuevo alquiler.
     *
     * @return objeto {@link ModelAndView} con la vista del formulario y un objeto {@link Alquiler} vacío
     */
    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        return mv;
    }

    /**
     * Procesa la solicitud de inserción de un nuevo alquiler.
     * <p>
     * Incluye validaciones de:
     * <ul>
     *     <li>Existencia del socio</li>
     *     <li>Existencia de la embarcación</li>
     *     <li>Fechas coherentes</li>
     *     <li>Disponibilidad de la embarcación en el rango solicitado</li>
     * </ul>
     * También calcula automáticamente el precio y el nombre del titular.
     * </p>
     *
     * @param alquiler objeto {@link Alquiler} recibido desde el formulario
     * @return objeto {@link ModelAndView} con la vista y un mensaje del resultado
     */
    @PostMapping("/insertarAlquiler")
    public ModelAndView insertarAlquiler(@ModelAttribute("alquiler") Alquiler alquiler) {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");

        try {
            // === VALIDACIÓN DE SOCIO ===
            Socio socio = socioRepository.obtenerSocioPorDni(alquiler.getDniSocio());
            if (socio == null) {
                mv.addObject("mensaje", "❌ El DNI introducido no pertenece a ningún socio registrado.");
                return mv;
            }

            // Guardamos el nombre del titular para el mensaje de éxito
            String nombreTitular = socio.getNombre() + " " + socio.getApellidos();

            // === VALIDACIÓN DE EMBARCACIÓN ===
            boolean embarcacionExiste = embarcacionRepository.obtenerEmbarcaciones().stream()
                    .anyMatch(e -> e.getMatricula().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()));

            if (!embarcacionExiste) {
                mv.addObject("mensaje", "❌ No existe ninguna embarcación con matrícula " + alquiler.getMatriculaEmbarcacion());
                return mv;
            }

            // === VALIDACIÓN DE FECHAS ===
            if (alquiler.getFechaInicio() == null || alquiler.getFechaFin() == null ||
                alquiler.getFechaFin().isBefore(alquiler.getFechaInicio())) {
                mv.addObject("mensaje", "❌ Las fechas no son válidas.");
                return mv;
            }

            // === COMPROBAR OCUPACIÓN ===
            boolean ocupada = alquilerRepository.obtenerAlquileres().stream().anyMatch(a ->
                a.getMatriculaEmbarcacion().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()) &&
                !(alquiler.getFechaFin().isBefore(a.getFechaInicio()) ||
                  alquiler.getFechaInicio().isAfter(a.getFechaFin()))
            );

            if (ocupada) {
                mv.addObject("mensaje", "❌ La embarcación ya está alquilada en esas fechas.");
                return mv;
            }

            // === CALCULAR PRECIO ===
            alquiler.calcularPrecio();

            // === INSERTAR EN BD ===
            boolean exito = alquilerRepository.addAlquiler(alquiler);

            mv.addObject("mensaje",
                exito ? "✅ Alquiler registrado correctamente. Titular: " + nombreTitular
                      : "⚠️ No se pudo insertar el alquiler");

        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error al insertar: " + e.getMessage());
        }

        return mv;
    }
}
