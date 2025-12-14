package es.uco.pw.practica1.controller.patron;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador para gestionar la inserción de nuevos patrones en el sistema.
 * <p>
 * Proporciona métodos para mostrar el formulario de registro y para procesar
 * la inserción, validando todos los datos de entrada como DNI, edad y fecha
 * de expiración del título.
 * </p>
 */
@Controller
public class InsertarPatronController {

    private final PatronRepository patronRepository;

    /**
     * Constructor que inyecta la dependencia del repositorio de patrones.
     * 
     * @param repository Repositorio de acceso a datos de patrón
     */
    public InsertarPatronController(PatronRepository repository) {
        this.patronRepository = repository;
        this.patronRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Muestra el formulario inicial para registrar un nuevo patrón.
     * @param model El modelo de Spring para pasar datos a la vista.
     * @return El nombre de la vista {@code insertarPatronView} a renderizar.
     */
    @GetMapping("/insertarPatron")
    public String mostrarFormularioInsertar(Model model) {
        // Inicializamos variables para evitar errores en la vista Thymeleaf
        model.addAttribute("tipoError", null);
        model.addAttribute("tipoExito", false);

        return "insertarPatronView"; // Nombre de la vista HTML
    }

    /**
     * Procesa la solicitud para insertar un nuevo patrón.
     * <p>
     * Normaliza y valida todos los campos del formulario. Si hay errores,
     * devuelve a la misma vista mostrando un mensaje. Si todo es correcto,
     * inserta el patrón y muestra un mensaje de éxito.
     * </p>
     * @param dni DNI del nuevo patrón.
     * @param nombre Nombre del nuevo patrón.
     * @param apellidos Apellidos del nuevo patrón.
     * @param fechaNacimiento Fecha de nacimiento en formato "YYYY-MM-DD".
     * @param expiracionTituloPatron Fecha de expiración del título en formato "YYYY-MM-DD".
     * @param model El modelo de Spring para pasar datos a la vista.
     * @return El nombre de la vista {@code insertarPatronView} con el resultado de la operación.
     */
    @PostMapping("/insertarPatron")
    public String insertarPatron(
        @RequestParam("dni") String dni,
        @RequestParam("nombre") String nombre,
        @RequestParam("apellidos") String apellidos,
        @RequestParam("fechaNacimiento") String fechaNacimiento,
        @RequestParam("expiracionTituloPatron") String expiracionTituloPatron,
        Model model
    ) {

        // Normalización de datos: eliminar espacios y pasar a mayúsculas
        if (dni != null) dni = dni.trim().toUpperCase();
        if (nombre != null) nombre = nombre.trim().toUpperCase();
        if (apellidos != null) apellidos = apellidos.trim().toUpperCase();

        // Pasamos datos a la vista para mostrarlos en caso de error
        model.addAttribute("dni", dni);
        model.addAttribute("nombre", nombre);
        model.addAttribute("apellidos", apellidos);
        model.addAttribute("fechaNacimiento", fechaNacimiento);
        model.addAttribute("expiracionTituloPatron", expiracionTituloPatron);

        /* ----------------------------------------------------------
           🔍 VALIDACIÓN DE DNI
        ---------------------------------------------------------- */
        if (dni == null || dni.isEmpty() || !esDniValido(dni)) {
            model.addAttribute("resultado", "El DNI no es válido.");
            model.addAttribute("tipoError", "dni");
            return "insertarPatronView";
        }

        /* ----------------------------------------------------------
           🔍 VALIDACIÓN DE APELLIDOS (mínimo 2)
        ---------------------------------------------------------- */
        if (apellidos == null || apellidos.trim().split("\\s+").length < 2) {
            model.addAttribute("resultado", "Debe introducir al menos dos apellidos.");
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }

        /* ----------------------------------------------------------
           🔍 VALIDACIÓN DE FECHA DE EXPIRACIÓN DEL TÍTULO
        ---------------------------------------------------------- */
        LocalDate fechaExp;
        try {
            fechaExp = LocalDate.parse(expiracionTituloPatron);
        } catch (Exception e) {
            model.addAttribute("resultado", "La fecha de expiración no tiene un formato válido.");
            model.addAttribute("tipoError", "expiracionTituloPatron");
            return "insertarPatronView";
        }

        if (!esTituloValido(fechaExp)) {
            model.addAttribute("resultado", "La fecha del título es inválida o ya está caducada.");
            model.addAttribute("tipoError", "expiracionTituloPatron");
            return "insertarPatronView";
        }

        /* ----------------------------------------------------------
           🔍 VALIDACIÓN DE FECHA DE NACIMIENTO
        ---------------------------------------------------------- */
        LocalDate fechaNac;
        try {
            fechaNac = LocalDate.parse(fechaNacimiento);
        } catch (Exception e) {
            model.addAttribute("resultado", "La fecha de nacimiento no es válida.");
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }

        if (!esEdadValida(fechaNac)) {
            model.addAttribute("resultado", "El patrón debe tener más de 18 años y no haber nacido antes de 1940.");
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }

        /* ----------------------------------------------------------
           🔍 COMPROBAR SI YA EXISTE EL PATRÓN
        ---------------------------------------------------------- */
        try {
            if (patronRepository.existePatron(dni)) {
                model.addAttribute("resultado", "Error: el patrón con DNI " + dni + " ya existe.");
                model.addAttribute("tipoError", "dni");
                return "insertarPatronView";
            }
        } catch (Exception e) {
            model.addAttribute("resultado", "Error comprobando existencia del patrón: " + e.getMessage());
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }

        /* ----------------------------------------------------------
           📝 CREAR PATRÓN Y GUARDARLO EN BD
        ---------------------------------------------------------- */
        try {
            Patron patron = new Patron(
                    dni,        //DNI
                    nombre,     // Nombre
                    apellidos,  // Apellidos
                    fechaNac,   // Fecha nacimiento
                    fechaExp    // Fecha expiración título
                );


            boolean exito = patronRepository.addPatron(patron);

            if (exito) {
                model.addAttribute("resultado", "Patrón insertado correctamente");
                model.addAttribute("tipoExito", true);
            } else {
                model.addAttribute("resultado", "Error al insertar el patrón.");
                model.addAttribute("tipoError", "otros");
            }

        } catch (Exception e) {
            model.addAttribute("resultado", "Error: " + e.getMessage());
            model.addAttribute("tipoError", "otros");
        }

        return "insertarPatronView";
    }

    /**
     * Valida si un DNI español tiene el formato y la letra correctos.
     *
     * @param dni El DNI a validar.
     * @return {@code true} si el DNI es válido, {@code false} en caso contrario.
     */
    private boolean esDniValido(String dni) {
        if (!dni.matches("\\d{8}[A-Z]")) return false;
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        return dni.charAt(8) == letras.charAt(numero % 23);
    }

    /**
     * Comprueba si la fecha de nacimiento corresponde a una edad válida para un patrón.
     * <p>
     * La edad se considera válida si la persona es mayor de 18 años y no ha nacido
     * antes del año 1940.
     * </p>
     * @param fechaNacimiento La fecha de nacimiento a validar.
     * @return {@code true} si la edad es válida, {@code false} en caso contrario.
     */
    private boolean esEdadValida(LocalDate fechaNacimiento) {
        boolean mayor18 = fechaNacimiento.plusYears(18).isBefore(LocalDate.now());
        boolean noAntes1940 = fechaNacimiento.getYear() >= 1940;
        return mayor18 && noAntes1940;
    }

    /**
     * Valida que la fecha de expiración del título sea posterior a la fecha actual.
     *
     * @param expiracionTituloPatron La fecha de expiración a validar.
     * @return {@code true} si la fecha es válida y futura, {@code false} en caso contrario.
     */
    private boolean esTituloValido(LocalDate expiracionTituloPatron) {
        return expiracionTituloPatron != null && expiracionTituloPatron.isAfter(LocalDate.now());
    }
}
