package es.uco.pw.practica1.controller.socio;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador encargado de la gestión de la eliminación de socios.
 * <p>
 * Permite mostrar el formulario de eliminación y procesar la eliminación
 * de un socio identificado por su DNI.
 * </p>
 */
@Controller
public class EliminarSocioController {

    /** Repositorio que proporciona acceso a los datos de los socios. */
    private final SocioRepository socioRepository;

    /**
     * Crea una nueva instancia del controlador con el repositorio de socios.
     *
     * @param socioRepository Repositorio utilizado para consultar y eliminar socios.
     */
    public EliminarSocioController(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
    }

    /**
     * Muestra el formulario para eliminar un socio.
     *
     * @return un objeto {@link ModelAndView} que contiene la vista
     *         {@code eliminarSocioView} para mostrar el formulario de eliminación.
     */
    @GetMapping("/eliminarSocio")
    public ModelAndView mostrarFormulario() {
        return new ModelAndView("eliminarSocioView");
    }

    /**
     * Procesa la solicitud para eliminar un socio según su DNI.
     * <p>
     * Valida que el DNI proporcionado no esté vacío, comprueba si el socio
     * existe y, si es así, lo elimina mediante el repositorio.
     * Devuelve un mensaje indicando si la operación fue exitosa o no.
     * </p>
     *
     * @param dni el DNI del socio que se desea eliminar; no puede estar vacío
     * @return un objeto {@link ModelAndView} con la vista {@code resultadoEliminarSocioView}
     *         que contiene un mensaje indicando el resultado de la operación
     */
    @PostMapping("/eliminarSocio")
    public ModelAndView eliminarSocio(@RequestParam("dni") String dni) {
        ModelAndView model = new ModelAndView("resultadoEliminarSocioView");

        // Validar que el DNI no esté vacío
        if (dni == null || dni.trim().isEmpty()) {
            model.addObject("mensaje", "Error: El DNI no puede estar vacío.");
            return model;
        }

        // Comprobar si el socio existe antes de eliminar
        var socioExistente = socioRepository.obtenerSocioPorDni(dni);

        if (socioExistente == null) {
            model.addObject("mensaje", "No existe ningún socio con el DNI: " + dni);
            return model;
        }

        // Intentar eliminar el socio
        boolean exito = socioRepository.eliminarSocio(dni);

        if (exito) {
            model.addObject("mensaje", "Socio con DNI " + dni + " eliminado correctamente.");
        } else {
            model.addObject("mensaje", "Error al eliminar el socio con DNI " + dni + ".");
        }

        return model;
    }
}
