package es.uco.pw.practica1.controller.embarcacion;

import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador encargado de gestionar la inserción de nuevas embarcaciones.
 *
 * <p>Permite mostrar el formulario de registro de embarcaciones,
 * validar los datos ingresados (matrícula, patrón) y persistir la embarcación
 * en la base de datos.</p>
 */
@Controller
public class InsertarEmbarcacionController {

    /** Repositorio para acceder y modificar embarcaciones. */
    private final EmbarcacionRepository embarcacionRepository;

    /** Repositorio para consultar patrones existentes. */
    private final PatronRepository patronRepository;

    /** Patrón de validación para matrículas tipo 1234ABC. */
    private static final Pattern MATRICULA_PATTERN = Pattern.compile("^[0-9]{4}[A-Z]{3}$");

    /**
     * Constructor que inicializa los repositorios necesarios.
     *
     * @param embarcacionRepository Repositorio de embarcaciones.
     * @param patronRepository Repositorio de patrones.
     */
    public InsertarEmbarcacionController(EmbarcacionRepository embarcacionRepository, PatronRepository patronRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.patronRepository = patronRepository;
    }

    /**
     * GET: Muestra el formulario de registro de embarcaciones.
     *
     * @return ModelAndView con la vista "insertarEmbarcacionView", un objeto
     *         Embarcacion vacío y la lista de tipos de embarcación.
     */
    @GetMapping("/insertarEmbarcacion")
    public ModelAndView mostrarFormulario() {
        ModelAndView modelAndView = new ModelAndView("insertarEmbarcacionView");
        modelAndView.addObject("embarcacion", new Embarcacion());
        modelAndView.addObject("tiposBarco", TipoBarco.values());
        modelAndView.addObject("patrones", patronRepository.obtenerPatrones());

        return modelAndView;
    }

    /**
     * POST: Procesa el formulario de inserción de embarcaciones.
     *
     * <p>Valida la matrícula, verifica la existencia del patrón y persiste
     * la embarcación en la base de datos. Devuelve mensajes de éxito o error
     * según corresponda.</p>
     *
     * @param embarcacion Objeto Embarcacion con los datos ingresados en el formulario.
     * @return ModelAndView con la vista "resultadoInsertarEmbarcacionView" y
     *         el mensaje de resultado de la operación.
     */
    @PostMapping("/insertarEmbarcacion")
public ModelAndView insertarEmbarcacion(@ModelAttribute("embarcacion") Embarcacion embarcacion) {

    ModelAndView modelAndView = new ModelAndView("insertarEmbarcacionView");

    // Normalizar los campos
    if (embarcacion.getMatricula() != null)
        embarcacion.setMatricula(embarcacion.getMatricula().trim().toUpperCase());
    if (embarcacion.getNombre() != null)
        embarcacion.setNombre(embarcacion.getNombre().trim().toUpperCase());
    if (embarcacion.getPatron() != null)
        embarcacion.setPatron(embarcacion.getPatron().trim().toUpperCase());

    modelAndView.addObject("tiposBarco", TipoBarco.values());
    modelAndView.addObject("patrones", patronRepository.obtenerPatrones()); // 👈 AÑADIDO

    // Validar matrícula
    if (embarcacion.getMatricula() == null || 
        !MATRICULA_PATTERN.matcher(embarcacion.getMatricula()).matches()) {

        modelAndView.addObject("mensaje", "❌ Matrícula inválida. Formato: 1234ABC");
        modelAndView.addObject("embarcacion", embarcacion);
        return modelAndView;
    }

    // Evitar matrículas repetidas
    if (embarcacionRepository.obtenerEmbarcaciones().stream()
            .anyMatch(e -> e.getMatricula().equalsIgnoreCase(embarcacion.getMatricula()))) {

        modelAndView.addObject("mensaje", "⚠️ Ya existe esa matrícula.");
        modelAndView.addObject("embarcacion", embarcacion);
        return modelAndView;
    }

    // Validar el patrón asignado
    if (embarcacion.getPatron() != null && !embarcacion.getPatron().isEmpty()) {
        Patron patron = patronRepository.obtenerPatronPorDni(embarcacion.getPatron());
        if (patron == null) {
            modelAndView.addObject("mensaje", "❌ El patrón no existe.");
            modelAndView.addObject("embarcacion", embarcacion);
            return modelAndView;
        }
    }

    // Guardar embarcación
    boolean success = embarcacionRepository.addEmbarcacion(embarcacion);

    if (success) {
        modelAndView.addObject("mensaje", "✔ Embarcación guardada correctamente");
        modelAndView.addObject("embarcacion", new Embarcacion());
    } else {
        modelAndView.addObject("mensaje", "⚠ No se pudo registrar la embarcación");
        modelAndView.addObject("embarcacion", embarcacion);
    }

    return modelAndView;
}

}
