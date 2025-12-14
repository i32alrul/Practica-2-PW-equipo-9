package es.uco.pw.practica1.controller.patron;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador para gestionar la eliminación de patrones del sistema.
 * <p>
 * Este controlador recibe una solicitud para eliminar un patrón por su DNI,
 * valida el formato del DNI y procede a la eliminación a través del repositorio.
 * </p>
 */
@Controller
public class EliminarPatronController {

    /** Repositorio para la gestión de datos de patrones. */
    private final PatronRepository patronRepository;

    /**
     * Constructor que inyecta la dependencia del repositorio de patrones.
     *
     * @param patronRepository Repositorio para interactuar con los datos de patrones.
     */
    public EliminarPatronController(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
        this.patronRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Procesa la solicitud para eliminar un patrón por su DNI.
     * <p>
     * Valida el DNI, intenta eliminar el patrón y muestra un mensaje con el resultado.
     * </p>
     *
     * @param dni El DNI del patrón a eliminar.
     * @return Un {@link ModelAndView} con la vista de resultado y un mensaje informativo.
     */
    @PostMapping("/eliminarPatron")
    public ModelAndView eliminarPatron(@RequestParam("dni") String dni) {
        ModelAndView mv = new ModelAndView("resultadoEliminacionPatronView");
        System.out.println("DEBUG: eliminarPatron() called with dni=" + dni);
        try {
            if (dni == null || dni.trim().isEmpty() || !esDniValido(dni.trim().toUpperCase())) {
                mv.addObject("mensaje", "DNI inválido.");
                return mv;
            }
            String dniKey = dni.trim().toUpperCase();
            System.out.println("DEBUG: Normalized DNI=" + dniKey);
            boolean eliminado = patronRepository.eliminarPatron(dniKey);
            System.out.println("DEBUG: eliminarPatron result=" + eliminado);
            if (eliminado) {
                mv.addObject("mensaje", "Patrón con DNI " + dniKey + " eliminado correctamente.");
            } else {
                mv.addObject("mensaje", "No se encontró ningún patrón con DNI " + dniKey + ".");
            }
            return mv;
        } catch (Exception e) {
            System.err.println("ERROR in eliminarPatron: " + e.getMessage());
            e.printStackTrace();
            mv.addObject("mensaje", "Error al eliminar patrón: " + e.getMessage());
            return mv;
        }
    }

    /**
     * Valida si un DNI español tiene el formato y la letra correctos.
     *
     * @param dni El DNI a validar.
     * @return {@code true} si el DNI es válido, {@code false} en caso contrario.
     */
    private boolean esDniValido(String dni) {
        if (!dni.matches("\\d{8}[A-Z]")) {
            return false;
        }
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = letras.charAt(numero % 23);
        return dni.charAt(8) == letraEsperada;
    }
}
