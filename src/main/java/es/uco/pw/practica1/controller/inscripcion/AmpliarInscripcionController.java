package es.uco.pw.practica1.controller.inscripcion;

import java.util.ArrayList;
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
 * Controlador encargado de gestionar la ampliación de inscripciones.
 *
 * <p>Permite buscar una inscripción existente, visualizar su información,
 * añadir familiares vinculados y recalcular la cuota correspondiente.
 * Incluye validaciones de DNI, control de inscripciones asignadas
 * y actualización de datos persistentes en la base de datos.</p>
 */
@Controller
public class AmpliarInscripcionController {

    /** Repositorio que gestiona la lectura y modificación de inscripciones. */
    private final InscripcionRepository inscripcionRepository;

    /** Repositorio encargado de gestionar socios y familiares registrados. */
    private final SocioRepository socioRepository;

    /**
     * Constructor que inicializa los repositorios utilizados por este controlador.
     *
     * @param inscripcionRepository Repositorio para acceder a inscripciones.
     * @param socioRepository Repositorio para gestionar los socios registrados.
     */
    public AmpliarInscripcionController(InscripcionRepository inscripcionRepository,
                                       SocioRepository socioRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.socioRepository = socioRepository;
    }

    /* ================================================================
       1️⃣ FORMULARIO INICIAL – GET /ampliarInscripcion
       Muestra el formulario inicial donde se solicita el ID de inscripción.
    ================================================================ */
    /**
     * GET: Muestra la vista inicial para iniciar el proceso de ampliación.
     *
     * <p>Proporciona un formulario para introducir el ID de una inscripción
     * existente con el fin de recuperarla y ampliarla posteriormente.</p>
     *
     * @return ModelAndView con la vista "ampliarInscripcionView"
     *         y un mensaje informativo inicial.
     */
    @GetMapping("/ampliarInscripcion")
    public ModelAndView mostrarFormularioInicial() {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        model.addObject("inscripcion", null);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("mensaje", "Introduce el ID de la inscripción que deseas ampliar.");
        return model;
    }

    /* ================================================================
       2️⃣ BUSCAR INSCRIPCIÓN – POST /buscarInscripcion
       Recupera una inscripción por ID introducido en el formulario.
    ================================================================ */
    /**
     * POST: Busca una inscripción a partir del ID proporcionado.
     *
     * <p>Si la inscripción existe, muestra sus datos y permite proceder
     * con la ampliación. De lo contrario, muestra un mensaje de error.</p>
     *
     * @param id Identificador numérico de la inscripción a buscar.
     * @return ModelAndView con la inscripción encontrada o con el error correspondiente.
     */
    @PostMapping("/buscarInscripcion")
    public ModelAndView buscarInscripcionPorId(@ModelAttribute("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");

        try {
            Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

            if (inscripcion == null) {
                model.addObject("mensaje", "⚠ No existe ninguna inscripción con el ID " + id);
                return model;
            }

            model.addObject("inscripcion", inscripcion);
            model.addObject("nuevoFamiliar", new Socio());
            model.addObject("numAdultos", inscripcion.getNumAdultos());
            model.addObject("numMenores", inscripcion.getNumMenores());
            return model;

        } catch (Exception e) {
            model.addObject("mensaje", "⚠ Error al recuperar la inscripción. Verifique el ID ingresado.");
            return model;
        }
    }

    /* ================================================================
       3️⃣ MOSTRAR FORMULARIO DE AMPLIACIÓN – GET /ampliarInscripcion/{id}
       Permite acceder directamente al formulario con un ID predefinido.
    ================================================================ */
    /**
     * GET: Muestra el formulario de ampliación para una inscripción concreta.
     *
     * <p>Permite acceder de forma directa mediante URL al proceso de ampliación,
     * recuperando automáticamente la inscripción cuyo ID se indica.</p>
     *
     * @param id Identificador de la inscripción.
     * @return ModelAndView con los datos de la inscripción o un mensaje de error.
     */
    @GetMapping("/ampliarInscripcion/{id}")
    public ModelAndView mostrarFormulario(@PathVariable("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");

        try {
            Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

            if (inscripcion == null) {
                model.addObject("mensaje", "⚠ Inscripción no encontrada.");
                return model;
            }

            if (inscripcion.getFamiliares() == null) {
                inscripcion.setFamiliares(new ArrayList<>());
            }

            model.addObject("inscripcion", inscripcion);
            model.addObject("nuevoFamiliar", new Socio());
            model.addObject("numAdultos", inscripcion.getNumAdultos());
            model.addObject("numMenores", inscripcion.getNumMenores());

            return model;

        } catch (Exception e) {
            model.addObject("mensaje", "⚠ Error al recuperar la inscripción.");
            return model;
        }
    }

    /* ================================================================
       4️⃣ AÑADIR FAMILIAR – POST /ampliarInscripcion/{id}
       Procesa la ampliación añadiendo un nuevo familiar a la inscripción.
    ================================================================ */
    /**
     * POST: Añade un familiar a la inscripción correspondiente.
     *
     * <p>Incluye validación del DNI, control de inscripciones asignadas
     * y actualización de la cuota tras modificar el número de miembros.</p>
     *
     * @param id ID de la inscripción a ampliar.
     * @param nuevoFamiliar Datos del nuevo familiar introducido en el formulario.
     * @return ModelAndView con el resultado de la operación (éxito o error).
     */
    @PostMapping("/ampliarInscripcion/{id}")
    public ModelAndView addFamiliar(@PathVariable("id") int id,
                                    @ModelAttribute("nuevoFamiliar") Socio nuevoFamiliar) {

        ModelAndView model = new ModelAndView("ampliarInscripcionView");

        try {
            Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

            if (inscripcion == null) {
                model.addObject("mensaje", "⚠ Inscripción no encontrada.");
                return model;
            }

            // Si la inscripción era individual, se transforma automáticamente a familiar
            if (inscripcion.getTipo() == TipoInscripcion.INDIVIDUAL) {
                inscripcion.setTipo(TipoInscripcion.FAMILIAR);
            }

            /* Validación estricta del DNI */
            if (!esDniValido(nuevoFamiliar.getDni())) {
                prepararVistaError(model, inscripcion, "❌ El DNI introducido no es válido.");
                return model;
            }

            /* Verificar si el socio ya existe */
            Socio socioExistente = socioRepository.obtenerSocioPorDni(nuevoFamiliar.getDni());
            String mensajeAccion;

            if (socioExistente != null) {

                // Evitar mover un socio a otra inscripción
                if (socioExistente.getIdInscripcion() != id) {
                    prepararVistaError(model, inscripcion,
                            "❌ Este socio ya pertenece a otra inscripción (ID "
                                    + socioExistente.getIdInscripcion()
                                    + "). No puede añadirse a esta.");
                    return model;
                }

                mensajeAccion = "Este socio ya pertenecía a esta inscripción.";

            } else {
                /* Registrar un nuevo familiar */
                nuevoFamiliar.setIdInscripcion(id);
                socioRepository.addSocio(nuevoFamiliar);
                mensajeAccion = "Familiar añadido correctamente.";
            }

            /* Actualizar listado de familiares y recalcular cuota */
            inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
            inscripcion.recalcularCuota();
            inscripcionRepository.updateInscripcion(inscripcion);

            prepararVistaCorrecta(model, inscripcion, mensajeAccion);
            return model;

        } catch (Exception e) {
            model.addObject("mensaje", "❌ Error al procesar la ampliación. Intente nuevamente.");
            return model;
        }
    }

    /* ================================================================
       MÉTODOS AUXILIARES PARA GENERAR RESPUESTAS CONSISTENTES
    ================================================================ */

    /**
     * Prepara la vista en caso de error, preservando la información de la inscripción.
     */
    private void prepararVistaError(ModelAndView model, Inscripcion inscripcion, String mensaje) {
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());
        model.addObject("mensaje", mensaje);
    }

    /**
     * Prepara la vista para un resultado correcto, mostrando mensaje y cuota actualizada.
     */
    private void prepararVistaCorrecta(ModelAndView model, Inscripcion inscripcion, String mensajeAccion) {
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());
        model.addObject("mensaje",
                mensajeAccion + String.format(" Cuota actualizada a: %.1f €", inscripcion.getCuota()));
    }

    /* ================================================================
       5️⃣ VALIDADOR DE DNI
    ================================================================ */
    /**
     * Valida que el DNI tenga 8 números seguidos de una letra y que la letra sea correcta
     * según el algoritmo oficial.
     *
     * @param dni DNI proporcionado.
     * @return true si el formato y letra son válidos, false en caso contrario.
     */
    private boolean esDniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Z]"))
            return false;

        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = letras.charAt(numero % 23);
        char letraActual = dni.charAt(8);

        return letraEsperada == letraActual;
    }
}
