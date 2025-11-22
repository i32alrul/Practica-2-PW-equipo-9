package es.uco.pw.practica1.controller.patron;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.PatronRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador encargado del proceso de conversión de un socio a patrón.
 *
 * <p>Permite cargar los datos del socio a convertir, validar que no sea ya patrón
 * y registrar un nuevo objeto {@link Patron} asociado al socio, verificando
 * previamente la validez del título y su fecha de expiración.</p>
 */
@Controller
public class ConvertirEnPatronController {

    /** Repositorio para acceder a socios registrados en el sistema. */
    private final SocioRepository socioRepository;

    /** Repositorio para consultar y registrar patrones disponibles. */
    private final PatronRepository patronRepository;

    /**
     * Constructor que inicializa los repositorios necesarios para la conversión.
     *
     * @param socioRepository Repositorio de socios.
     * @param patronRepository Repositorio de patrones.
     */
    public ConvertirEnPatronController(SocioRepository socioRepository, PatronRepository patronRepository) {
        this.socioRepository = socioRepository;
        this.patronRepository = patronRepository;
    }

    /**
     * GET: Muestra el formulario de conversión a patrón para el socio indicado.
     *
     * <p>Valida que el socio exista en la base de datos y que aún no esté registrado
     * como patrón. En caso contrario, muestra mensajes de error específicos.</p>
     *
     * @param dni DNI del socio que se desea convertir.
     * @param model Modelo para enviar datos a la vista.
     * @return Nombre de la vista "convertirEnPatron" con los datos del socio cargados.
     */
    @GetMapping("/convertirEnPatron")
    public String mostrarFormulario(@RequestParam("dni") String dni, Model model) {

        Socio socio = socioRepository.obtenerSocioPorDni(dni);

        if (socio == null) {
            model.addAttribute("error", "El socio no existe.");
            return "convertirEnPatron";
        }

        // Validación: el socio ya es patrón
        if (patronRepository.existePatron(dni)) {
            model.addAttribute("error", "Este socio ya es patrón. No se puede convertir de nuevo.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        model.addAttribute("socio", socio);
        return "convertirEnPatron";
    }

    /**
     * POST: Procesa la conversión de un socio en patrón.
     *
     * <p>Realiza las siguientes validaciones:
     * <ul>
     *     <li>Existencia del socio</li>
     *     <li>Comprobación de que no sea ya patrón</li>
     *     <li>Validación del formato de fecha del título</li>
     *     <li>Verificación de que el título no esté caducado</li>
     * </ul>
     * Una vez superadas las validaciones, registra el nuevo patrón en la base de datos.</p>
     *
     * @param dni DNI del socio a convertir.
     * @param expiracion Fecha de expiración del título de patrón.
     * @param model Modelo para datos de vista.
     * @return Vista con el resultado de la conversión.
     */
    @PostMapping("/convertirEnPatron")
    public String convertir(
            @RequestParam("dni") String dni,
            @RequestParam("expiracionTituloPatron") String expiracion,
            Model model
    ) {

        Socio socio = socioRepository.obtenerSocioPorDni(dni);

        if (socio == null) {
            model.addAttribute("error", "El socio no existe.");
            return "convertirEnPatron";
        }

        // Validación: el socio ya es patrón
        if (patronRepository.existePatron(dni)) {
            model.addAttribute("error", "Este socio ya está registrado como patrón.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        /* ------------------------------------------------------------
           Validación de la fecha de expiración del título
           (primero convertir, luego validar)
        ------------------------------------------------------------ */
        LocalDate fechaExp;
        try {
            fechaExp = LocalDate.parse(expiracion);
        } catch (Exception e) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración no tiene un formato válido.");
            return "convertirEnPatron";
        }

        if (!esTituloValido(fechaExp)) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración del título es inválida o ya está caducada.");
            return "convertirEnPatron";
        }

        /* ------------------------------------------------------------
           Construcción del nuevo patrón a partir del socio
        ------------------------------------------------------------ */
        Patron patron = new Patron(
                socio.getNombre().strip(),
                socio.getApellidos().strip(),
                socio.getDni().strip(),
                socio.getFechaNacimiento(),
                fechaExp
        );

        try {
            patronRepository.addPatron(patron);
        } catch (Exception e) {
            model.addAttribute("error", "Error al convertir en patrón: " + e.getMessage());
            return "convertirEnPatron";
        }

        model.addAttribute("mensaje", "¡El socio ha sido convertido en patrón correctamente!");
        model.addAttribute("patron", patron);
        return "resultadoConversionPatron";
    }

    /**
     * Valida la fecha de expiración del título de patrón.
     *
     * <p>El título es válido únicamente si la fecha es posterior a la fecha actual.</p>
     *
     * @param expiracionTituloPatron Fecha de expiración introducida.
     * @return true si la fecha es válida y futura; false en caso contrario.
     */
    private boolean esTituloValido(LocalDate expiracionTituloPatron) {
        if (expiracionTituloPatron == null) {
            return false;
        }
        return expiracionTituloPatron.isAfter(LocalDate.now());
    }
}
