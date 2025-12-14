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
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PasajeroRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador para gestionar la creación de nuevos alquileres de embarcaciones.
 * <p>
 * Este controlador maneja la lógica para mostrar el formulario de alquiler,
 * buscar embarcaciones disponibles según un rango de fechas y guardar el
 * nuevo alquiler en la base de datos.
 * </p>
 */
@Controller
public class InsertarAlquilerController {

    /** Repositorio para la gestión de alquileres. */
    private final AlquilerRepository alquilerRepository;
    /** Repositorio para la gestión de pasajeros. */
    private final PasajeroRepository pasajeroRepository;
    /** Repositorio para la gestión de socios. */
    private final SocioRepository socioRepository;
    /** Repositorio para la gestión de embarcaciones. */
    private final EmbarcacionRepository embarcacionRepository;

    /**
     * Constructor que inyecta las dependencias de los repositorios necesarios.
     *
     * @param alquilerRepository    Repositorio para interactuar con los datos de alquileres.
     * @param pasajeroRepository    Repositorio para interactuar con los datos de pasajeros.
     * @param socioRepository       Repositorio para obtener la lista de socios.
     * @param embarcacionRepository Repositorio para interactuar con los datos de embarcaciones.
     */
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

    /**
     * Muestra el formulario inicial para crear un nuevo alquiler.
     * <p>
     * Carga la lista de todos los socios para poblar los selectores en la vista.
     * </p>
     * @return Un {@link ModelAndView} con la vista {@code insertarAlquilerView} y los datos necesarios.
     */
    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        mv.addObject("socios", socioRepository.obtenerSocios());
        mv.addObject("embarcacionesDisponibles", List.of());
        return mv;
    }

    /**
     * Busca y muestra las embarcaciones disponibles en el rango de fechas especificado.
     * <p>
     * Este método se activa con el botón 'buscar' del formulario. Valida las fechas
     * y utiliza el repositorio para encontrar embarcaciones que no se solapen con
     * alquileres existentes.
     * </p>
     * @param alquiler El objeto {@link Alquiler} con las fechas de inicio y fin.
     * @return Un {@link ModelAndView} que recarga la vista con la lista de embarcaciones disponibles.
     */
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

    /**
     * Procesa la solicitud para guardar un nuevo alquiler.
     * <p>
     * Este método se activa con el botón 'guardar'. Recoge todos los datos del formulario,
     * incluyendo los pasajeros, calcula el precio y lo persiste en la base de datos.
     * </p>
     * @param alquiler El objeto {@link Alquiler} con los datos del formulario.
     * @param pasajeros Lista de DNIs de los socios seleccionados como pasajeros.
     * @return Un {@link ModelAndView} que muestra un mensaje de éxito o error.
     */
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

        // Asigna los pasajeros al alquiler, asegurándose de no incluir al socio titular.
        if (pasajeros != null && !pasajeros.isEmpty()) {
            pasajeros.remove(alquiler.getDniSocio()); // evitar duplicar titular
            alquiler.setPasajeros(pasajeros);
        } else {
            alquiler.setPasajeros(List.of());
        }

        // La lógica de negocio para calcular el precio se invoca desde el modelo.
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
