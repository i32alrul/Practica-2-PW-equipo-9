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

@Controller
public class ConvertirEnPatronController {

    private final SocioRepository socioRepository;
    private final PatronRepository patronRepository;

    public ConvertirEnPatronController(SocioRepository socioRepository, PatronRepository patronRepository) {
        this.socioRepository = socioRepository;
        this.patronRepository = patronRepository;
    }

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

    /** Validación de fecha de expiración */
    private boolean esTituloValido(LocalDate expiracionTituloPatron) {
        return expiracionTituloPatron != null &&
                expiracionTituloPatron.isAfter(LocalDate.now());
    }
}
