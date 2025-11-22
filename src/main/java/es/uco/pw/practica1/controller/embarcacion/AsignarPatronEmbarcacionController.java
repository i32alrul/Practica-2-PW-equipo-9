package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador encargado de la asignación de un patrón a una embarcación.
 *
 * <p>Permite mostrar la lista de embarcaciones disponibles,
 * seleccionar una embarcación y asignarle un patrón registrado en el sistema.
 * Incluye validaciones de existencia y formato de datos antes de persistir
 * la asignación en la base de datos.</p>
 */
@Controller
public class AsignarPatronEmbarcacionController {

    /** Repositorio para acceder y modificar información de embarcaciones. */
    private final EmbarcacionRepository embarcacionRepository;

    /** Repositorio para consultar patrones disponibles. */
    private final PatronRepository patronRepository;

    /**
     * Constructor que inicializa los repositorios y configura el archivo de consultas SQL.
     *
     * @param embarcacionRepository Repositorio para acceder a embarcaciones.
     * @param patronRepository Repositorio para acceder a patrones.
     */
    public AsignarPatronEmbarcacionController(EmbarcacionRepository embarcacionRepository, PatronRepository patronRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.embarcacionRepository.setSQLQueriesFileName(sqlQueriesFileName);
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * GET: Muestra la vista con la lista de embarcaciones disponibles para asignación de patrón.
     *
     * @return ModelAndView con la vista "seleccionarEmbarcacionView" y la lista
     *         de embarcaciones bajo la clave "embarcaciones". Incluye mensaje
     *         de error en caso de fallo en la consulta.
     */
    @GetMapping("/asignarPatronEmbarcacion")
    public ModelAndView mostrarEmbarcaciones() {
        ModelAndView modelAndView = new ModelAndView("seleccionarEmbarcacionView");
        try {
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            modelAndView.addObject("embarcaciones", embarcaciones);
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al cargar las embarcaciones: " + e.getMessage());
        }
        return modelAndView;
    }

    /**
     * POST: Muestra los patrones disponibles para una embarcación seleccionada.
     *
     * <p>Recibe la matrícula de la embarcación seleccionada y devuelve la vista
     * "asignarPatronEmbarcacionView" con la embarcación y la lista de patrones.</p>
     *
     * @param embarcacionMatricula Matrícula de la embarcación a asignar patrón.
     * @return ModelAndView con la vista "asignarPatronEmbarcacionView", la
     *         embarcación seleccionada y la lista de patrones. Incluye mensaje
     *         de error si ocurre alguna excepción.
     */
    @PostMapping("/seleccionarEmbarcacion")
    public ModelAndView mostrarPatrones(@RequestParam("embarcacionMatricula") String embarcacionMatricula) {
        ModelAndView modelAndView = new ModelAndView("asignarPatronEmbarcacionView");
        try {
            final String matriculaKey = embarcacionMatricula != null ? embarcacionMatricula.trim().toUpperCase() : null;
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacionSeleccionada = embarcaciones.stream()
                    .filter(e -> e.getMatricula() != null && e.getMatricula().equals(matriculaKey))
                    .findFirst()
                    .orElse(null);
            List<Patron> patrones = patronRepository.obtenerPatrones();
            modelAndView.addObject("embarcacionSeleccionada", embarcacionSeleccionada);
            modelAndView.addObject("patrones", patrones);
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al cargar los patrones: " + e.getMessage());
        }
        return modelAndView;
    }

    /**
     * POST: Procesa la asignación de un patrón a una embarcación.
     *
     * <p>Valida existencia de la embarcación y patrón, formato del DNI,
     * y persiste la asignación en la base de datos.</p>
     *
     * @param embarcacionMatricula Matrícula de la embarcación a asignar.
     * @param patronDni DNI del patrón a asignar (formato 8 números + letra).
     * @return ModelAndView con la vista "resultadoAsignacionView" e incluye
     *         claves "mensaje" y "exito" indicando si la operación fue exitosa.
     */
    @PostMapping("/procesarAsignacion")
    public ModelAndView procesarAsignacion(@RequestParam("embarcacionMatricula") String embarcacionMatricula,
                                           @RequestParam("patronDni") String patronDni) {
        ModelAndView modelAndView = new ModelAndView("resultadoAsignacionView");
        try {
            final String matriculaKey = embarcacionMatricula != null ? embarcacionMatricula.trim().toUpperCase() : null;
            final String patronDniKey = patronDni != null ? patronDni.trim().toUpperCase() : null;

            if (patronDniKey == null || !patronDniKey.matches("^[0-9]{8}[A-Z]$")) {
                modelAndView.addObject("mensaje", "DNI de patrón inválido. Debe tener 8 números seguidos de una letra.");
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacion = embarcaciones.stream()
                    .filter(e -> e.getMatricula() != null && e.getMatricula().equals(matriculaKey))
                    .findFirst()
                    .orElse(null);

            List<Patron> patrones = patronRepository.obtenerPatrones();
            Patron patron = patrones.stream()
                    .filter(p -> p.getDni() != null && p.getDni().equals(patronDniKey))
                    .findFirst()
                    .orElse(null);

            if (embarcacion != null && patron != null) {
                boolean asignacionExitosa = embarcacionRepository.asignarPatron(matriculaKey, patronDniKey);
                if (asignacionExitosa) {
                    modelAndView.addObject("mensaje", "Patrón " + patron.getNombre() + " " + patron.getApellidos() +
                            " (DNI: " + patronDniKey + ") asignado correctamente a la embarcación " +
                            embarcacion.getNombre() + " (Matrícula: " + matriculaKey + ")");
                    modelAndView.addObject("exito", true);
                } else {
                    modelAndView.addObject("mensaje", "Error: No se pudo realizar la asignación en la base de datos");
                    modelAndView.addObject("exito", false);
                }
            } else {
                modelAndView.addObject("mensaje", "Error: No se encontró la embarcación o el patrón especificado");
                modelAndView.addObject("exito", false);
            }

        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al asignar el patrón: " + e.getMessage());
            modelAndView.addObject("exito", false);
        }
        return modelAndView;
    }
}
