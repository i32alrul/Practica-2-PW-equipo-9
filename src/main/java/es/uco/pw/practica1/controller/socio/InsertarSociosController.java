package es.uco.pw.practica1.controller.socio;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.InscripcionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador encargado de la inserción de nuevos socios en el sistema.
 * <p>
 * Permite mostrar el formulario de registro de socios y procesar la creación
 * de un nuevo socio junto con su inscripción.
 * </p>
 */
@Controller
public class InsertarSociosController {

    /** Repositorio para acceder a los datos de socios. */
    private final SocioRepository socioRepository;

    /** Repositorio para gestionar las inscripciones de los socios. */
    private final InscripcionRepository inscripcionRepository;

    /**
     * Crea una nueva instancia del controlador de inserción de socios.
     *
     * @param socioRepository      repositorio para consultar e insertar socios
     * @param inscripcionRepository repositorio para crear inscripciones
     */
    public InsertarSociosController(SocioRepository socioRepository, InscripcionRepository inscripcionRepository) {
        this.socioRepository = socioRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    /**
     * Muestra el formulario para registrar un nuevo socio.
     *
     * @return un {@link ModelAndView} que contiene la vista {@code insertarSocioView}
     *         y un objeto {@link Socio} vacío para el formulario.
     */
    @GetMapping("/insertarSocio")
    public ModelAndView mostrarFormulario() {
        ModelAndView model = new ModelAndView("insertarSocioView");
        model.addObject("socio", new Socio());
        return model;
    }

    /**
     * Procesa la solicitud para añadir un nuevo socio al sistema.
     * <p>
     * Valida que el DNI del socio no esté vacío, verifica que no exista ya un
     * socio con el mismo DNI, genera una nueva inscripción, y finalmente inserta
     * al socio en la base de datos asociando la inscripción.
     * </p>
     *
     * @param socio el objeto {@link Socio} con los datos proporcionados por el formulario
     * @return un {@link ModelAndView} con la vista {@code resultadoInsertarSocioView}
     *         que contiene un mensaje indicando si la inserción fue exitosa o no
     */
    @PostMapping("/insertarSocio")
    public ModelAndView addSocio(@ModelAttribute("socio") Socio socio) {
        ModelAndView model = new ModelAndView("resultadoInsertarSocioView");

        // Validar que el DNI no esté vacío y sea válido
        if (socio.getDni() == null || socio.getDni().isEmpty() || !esDniValido(socio.getDni())) {
            model.addObject("error", "❌ Error: El DNI no es válido.");
            return model;
        }

        // Validar que el socio tenga edad válida
        if (!esEdadValida(socio.getFechaNacimiento())) {
            model.addObject("error", "❌ Error: El socio debe ser mayor de 18 años y no haber nacido antes de 1940.");
            return model;
        }

        // Comprobar si ya existe el socio en la base de datos
        Socio socioExistente = socioRepository.obtenerSocioPorDni(socio.getDni());
        if (socioExistente != null) {
            model.addObject("error", "❌ El socio con DNI " + socio.getDni() + " ya existe.");
            return model;
        }

        // Crear inscripción individual
        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setDni(socio.getDni());
        inscripcion.setTipo(TipoInscripcion.INDIVIDUAL);
        inscripcion.setCuota(300.0);

        boolean inscripcionCreada = inscripcionRepository.addInscripcion(inscripcion);
        if (!inscripcionCreada || inscripcion.getId() == 0) {
            model.addObject("error", "❌ No se pudo crear correctamente la inscripción del socio.");
            return model;
        }

        // Asignar inscripción al socio
        socio.setIdInscripcion(inscripcion.getId());
        socio.setFechaInscripcion(LocalDate.now());

        boolean socioInsertado = socioRepository.addSocio(socio);

        if (socioInsertado) {
            model.addObject("mensaje", "✅ Socio e inscripción creados correctamente (ID Inscripción: " + socio.getIdInscripcion() + ").");
            model.addObject("socio", socio);
        } else {
            model.addObject("error", "⚠️ No se pudo insertar el socio, aunque se creó la inscripción.");
        }

        return model;
    }


    /**
     * Comprueba si un DNI español es válido.
     * <p>
     * Valida el formato (8 números y 1 letra) y que la letra se corresponda
     * con el número según el algoritmo oficial.
     * </p>
     *
     * @param dni el DNI a validar
     * @return {@code true} si el DNI es válido, {@code false} en caso contrario
     */
    private boolean esDniValido(String dni)
    {
        if (!dni.matches("\\d{8}[A-Z]")) {
            return false;
        }
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = letras.charAt(numero % 23);
        return dni.charAt(8) == letraEsperada;
    }

    /**
     * Comprueba si la fecha de nacimiento corresponde a una edad válida para un socio.
     * <p>
     * La edad se considera válida si la persona es mayor de 18 años y no ha nacido
     * antes del año 1940.
     * </p>
     *
     * @param fechaNacimiento la fecha de nacimiento a validar
     * @return {@code true} si la edad es válida, {@code false} en caso contrario
     */
    private boolean esEdadValida(LocalDate fechaNacimiento)
    {
        if (fechaNacimiento == null) {
            return false;
        }
        // Mayor de 18 años
        boolean mayor18 = fechaNacimiento.plusYears(18).isBefore(LocalDate.now());
        // No nacido antes de 1940
        boolean noAntes1940 = fechaNacimiento.getYear() >= 1940;
        return mayor18 && noAntes1940;
    }
}
