package es.uco.pw.practica1.controller.inscripcion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.InscripcionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador para gestionar la ampliación de inscripciones.
 * <p>
 * Permite a los usuarios buscar una inscripción existente por su ID y añadir
 * nuevos socios (familiares) a ella. El controlador se encarga de validar
 * los datos del nuevo socio, actualizar el tipo de inscripción a FAMILIAR si es
 * necesario, recalcular la cuota y persistir los cambios.
 * </p>
 */
@Controller
public class AmpliarInscripcionController {

    /** Repositorio para la gestión de datos de inscripciones. */
    private final InscripcionRepository inscripcionRepository;
    /** Repositorio para la gestión de datos de socios. */
    private final SocioRepository socioRepository;

    /**
     * Constructor que inyecta las dependencias de los repositorios.
     *
     * @param inscripcionRepository Repositorio para interactuar con las inscripciones.
     * @param socioRepository       Repositorio para interactuar con los socios.
     */
    public AmpliarInscripcionController(InscripcionRepository inscripcionRepository,
                                       SocioRepository socioRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.socioRepository = socioRepository;
    }

    /**
     * Muestra el formulario inicial para buscar una inscripción por su ID.
     *
     * @return Un {@link ModelAndView} con la vista para iniciar el proceso de ampliación.
     */
    @GetMapping("/ampliarInscripcion")
    public ModelAndView mostrarFormularioInicial() {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        model.addObject("inscripcion", null);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("mensaje", "Introduce el ID de la inscripción a ampliar");
        return model;
    }

    /**
     * Busca una inscripción por el ID proporcionado en el formulario.
     *
     * @param id El ID de la inscripción a buscar.
     * @return Un {@link ModelAndView} que muestra los detalles de la inscripción encontrada o un mensaje de error.
     */
    @PostMapping("/buscarInscripcion")
    public ModelAndView buscarInscripcionPorId(@ModelAttribute("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "⚠ No existe inscripción con ID " + id);
            return model;
        }

        inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
        addDatosVista(model, inscripcion);
        return model;
    }

    /**
     * Muestra el formulario de ampliación para una inscripción específica a través de una URL con el ID.
     *
     * @param id El ID de la inscripción a mostrar.
     * @return Un {@link ModelAndView} con los detalles de la inscripción.
     */
    @GetMapping("/ampliarInscripcion/{id}")
    public ModelAndView mostrarFormulario(@PathVariable("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "⚠ Inscripción no encontrada.");
            return model;
        }

        inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
        addDatosVista(model, inscripcion);
        return model;
    }

    /**
     * Procesa la adición de un nuevo familiar a una inscripción existente.
     * <p>
     * Valida el DNI del nuevo socio, comprueba si ya existe, lo añade si es nuevo,
     * actualiza el tipo de inscripción y la cuota, y guarda los cambios.
     * </p>
     * @param id El ID de la inscripción que se está ampliando.
     * @param nuevoFamiliar El objeto {@link Socio} con los datos del nuevo familiar.
     * @return Un {@link ModelAndView} con el resultado de la operación.
     */
    @PostMapping("/ampliarInscripcion/{id}")
    public ModelAndView addFamiliar(@PathVariable("id") int id,
                                    @ModelAttribute("nuevoFamiliar") Socio nuevoFamiliar) {

        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "⚠ Inscripción no encontrada.");
            return model;
        }

        if (!esDniValido(nuevoFamiliar.getDni())) {
            return prepararVistaError(model, inscripcion, "❌ DNI inválido.");
        }

        Socio existente = socioRepository.obtenerSocioPorDni(nuevoFamiliar.getDni());
        String mensajeAccion;

        if (existente != null) {
            if (existente.getIdInscripcion() != id) {
                return prepararVistaError(model, inscripcion,
                        "❌ Ya pertenece a otra inscripción.");
            }
            mensajeAccion = "ℹ Familiar ya estaba en la inscripción.";
        } else {
            nuevoFamiliar.setIdInscripcion(id);
            socioRepository.addSocio(nuevoFamiliar);
            mensajeAccion = "✔ Familiar añadido correctamente.";
        }

        // Actualizar familiares en memoria
        inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));

        // Recalcular cuota correctamente
        inscripcion.recalcularCuota();

        // Si hay menores o múltiples adultos → FAMILIAR
        if (inscripcion.getNumAdultos() > 1 || inscripcion.getNumMenores() > 0) {
            inscripcion.setTipo(TipoInscripcion.FAMILIAR);
        }

        // Guardar tipo + cuota en BD
        inscripcionRepository.updateInscripcion(inscripcion);

        return prepararVistaCorrecta(model, inscripcion, mensajeAccion);
    }

    /**
     * Método auxiliar para añadir los datos comunes a la vista.
     *
     * @param model El {@link ModelAndView} al que se añadirán los datos.
     * @param inscripcion La inscripción cuyos datos se van a mostrar.
     */
    private void addDatosVista(ModelAndView model, Inscripcion inscripcion) {
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());
    }

    /**
     * Prepara la vista para mostrar un mensaje de error, manteniendo los datos del formulario.
     *
     * @param model El {@link ModelAndView} a configurar.
     * @param inscripcion La inscripción actual.
     * @param mensaje El mensaje de error a mostrar.
     * @return El {@link ModelAndView} configurado.
     */
    private ModelAndView prepararVistaError(ModelAndView model, Inscripcion inscripcion, String mensaje) {
        addDatosVista(model, inscripcion);
        model.addObject("mensaje", mensaje);
        return model;
    }

    /**
     * Prepara la vista para mostrar un mensaje de éxito tras una operación.
     *
     * @param model El {@link ModelAndView} a configurar.
     * @param inscripcion La inscripción actualizada.
     * @param mensajeAccion El mensaje que describe la acción realizada.
     * @return El {@link ModelAndView} configurado.
     */
    private ModelAndView prepararVistaCorrecta(ModelAndView model, Inscripcion inscripcion, String mensajeAccion) {
        addDatosVista(model, inscripcion);
        model.addObject("mensaje",
                mensajeAccion + String.format(" Cuota actualizada: %.1f €", inscripcion.getCuota()));
        return model;
    }

    /**
     * Valida si un DNI español tiene el formato y la letra correctos.
     *
     * @param dni El DNI a validar.
     * @return {@code true} si el DNI es válido, {@code false} en caso contrario.
     */
    private boolean esDniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Z]")) return false;
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        return letras.charAt(numero % 23) == dni.charAt(8);
    }
}
