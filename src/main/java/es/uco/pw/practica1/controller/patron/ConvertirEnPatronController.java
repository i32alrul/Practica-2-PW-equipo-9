package es.uco.pw.practica1.controller.patron;

import java.time.LocalDate;
import java.time.Period;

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
 * Controlador para gestionar la conversión de un socio existente en un patrón.
 * <p>
 * Este controlador maneja la lógica para buscar un socio por su DNI,
 * mostrar un formulario con sus datos y procesar la solicitud para registrarlo
 * como patrón, realizando las validaciones necesarias (mayoría de edad, título vigente).
 * </p>
 */
@Controller
public class ConvertirEnPatronController {

    /** Repositorio para la gestión de datos de socios. */
    private final SocioRepository socioRepository;
    /** Repositorio para la gestión de datos de patrones. */
    private final PatronRepository patronRepository;

    /**
     * Constructor que inyecta las dependencias de los repositorios.
     *
     * @param socioRepository  Repositorio para interactuar con los datos de socios.
     * @param patronRepository Repositorio para interactuar con los datos de patrones.
     */
    public ConvertirEnPatronController(SocioRepository socioRepository, PatronRepository patronRepository) {
        this.socioRepository = socioRepository;
        this.patronRepository = patronRepository;
    }

    /**
     * Muestra el formulario para convertir un socio en patrón.
     * <p>
     * Busca al socio por el DNI proporcionado. Si el socio no existe o ya es patrón,
     * muestra un mensaje de error. De lo contrario, muestra el formulario con los
     * datos del socio.
     * </p>
     * @param dni   El DNI del socio a convertir.
     * @param model El modelo de Spring para pasar datos a la vista.
     * @return El nombre de la vista {@code convertirEnPatron} a renderizar.
     */
    @GetMapping("/convertirEnPatron")
    public String mostrarFormulario(@RequestParam("dni") String dni, Model model) {
        Socio socio = socioRepository.obtenerSocioPorDni(dni);

        if (socio == null) {
            model.addAttribute("error", "❌ El socio no existe.");
            return "convertirEnPatron";
        }

        if (patronRepository.existePatron(dni)) {
            model.addAttribute("error", "⚠️ Este socio ya es patrón.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        model.addAttribute("socio", socio);
        return "convertirEnPatron";
    }

    /**
     * Procesa la solicitud para convertir un socio en patrón.
     * <p>
     * Realiza una serie de validaciones:
     * <ul>
     *     <li>Que el socio exista.</li>
     *     <li>Que el socio no sea ya un patrón.</li>
     *     <li>Que el socio sea mayor de 18 años.</li>
     *     <li>Que la fecha de expiración del título sea válida y futura.</li>
     * </ul>
     * Si todas las validaciones son correctas, crea y guarda el nuevo patrón.
     * </p>
     * @param dni        El DNI del socio a convertir.
     * @param expiracion La fecha de expiración del título en formato "YYYY-MM-DD".
     * @param model      El modelo de Spring para pasar datos a la vista.
     * @return El nombre de la vista a renderizar: {@code resultadoConversionPatron} en caso de éxito o {@code convertirEnPatron} en caso de error.
     */
    @PostMapping("/convertirEnPatron")
    public String convertir(
            @RequestParam("dni") String dni,
            @RequestParam("expiracionTituloPatron") String expiracion,
            Model model) {

        Socio socio = socioRepository.obtenerSocioPorDni(dni);

        if (socio == null) {
            model.addAttribute("error", "❌ El socio no existe.");
            return "convertirEnPatron";
        }

        if (patronRepository.existePatron(dni)) {
            model.addAttribute("error", "⚠️ Este socio ya está registrado como patrón.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        // Validar mayoría de edad
        int edad = Period.between(socio.getFechaNacimiento(), LocalDate.now()).getYears();
        if (edad < 18) {
            model.addAttribute("error", "🚫 El socio debe ser mayor de 18 años para ser patrón.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        // Validar expiración del título
        LocalDate fechaExp;
        try {
            fechaExp = LocalDate.parse(expiracion);
        } catch (Exception e) {
            model.addAttribute("error", "⚠️ La fecha de expiración no tiene un formato válido.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        if (!esTituloValido(fechaExp)) {
            model.addAttribute("error", "⚠️ La fecha de expiración del título es inválida o ya caducó.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        // Crear patrón
        Patron patron = new Patron(
                socio.getDni().strip(),
                socio.getNombre().strip(),
                socio.getApellidos().strip(),
                socio.getFechaNacimiento(),
                fechaExp
        );

        try {
            patronRepository.addPatron(patron);
        } catch (Exception e) {
            model.addAttribute("error", "❌ Error al convertir en patrón: " + e.getMessage());
            return "convertirEnPatron";
        }

        model.addAttribute("mensaje", "✔ ¡Socio convertido en patrón con éxito!");
        model.addAttribute("patron", patron);
        return "resultadoConversionPatron";
    }

    /**
     * Valida que la fecha de expiración del título sea posterior a la fecha actual.
     *
     * @param expiracionTituloPatron La fecha de expiración a validar.
     * @return {@code true} si la fecha es válida y futura, {@code false} en caso contrario.
     */
    private boolean esTituloValido(LocalDate expiracionTituloPatron) {
        return expiracionTituloPatron != null &&
                expiracionTituloPatron.isAfter(LocalDate.now());
    }
}
