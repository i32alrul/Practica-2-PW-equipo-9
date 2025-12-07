package es.uco.pw.practica1.controller.inscripcion;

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

@Controller
public class AmpliarInscripcionController {

    private final InscripcionRepository inscripcionRepository;
    private final SocioRepository socioRepository;

    public AmpliarInscripcionController(InscripcionRepository inscripcionRepository,
                                       SocioRepository socioRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.socioRepository = socioRepository;
    }

    @GetMapping("/ampliarInscripcion")
    public ModelAndView mostrarFormularioInicial() {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        model.addObject("inscripcion", null);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("mensaje", "Introduce el ID de la inscripción a ampliar");
        return model;
    }

    @PostMapping("/buscarInscripcion")
    public ModelAndView buscarInscripcionPorId(@ModelAttribute("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "⚠ No existe inscripción con ID " + id);
            return model;
        }

        inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
        addDatosVista(model, inscripcion);
        return model;
    }

    @GetMapping("/ampliarInscripcion/{id}")
    public ModelAndView mostrarFormulario(@PathVariable("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "⚠ Inscripción no encontrada.");
            return model;
        }

        inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
        addDatosVista(model, inscripcion);
        return model;
    }

    @PostMapping("/ampliarInscripcion/{id}")
    public ModelAndView addFamiliar(@PathVariable("id") int id,
                                    @ModelAttribute("nuevoFamiliar") Socio nuevoFamiliar) {

        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "⚠ Inscripción no encontrada.");
            return model;
        }

        if (!esDniValido(nuevoFamiliar.getDni())) {
            return prepararVistaError(model, inscripcion, "❌ DNI inválido.");
        }

        Socio existente = socioRepository.obtenerSocioPorDni(nuevoFamiliar.getDni());
        String mensajeAccion;

        if (existente != null) {
            if (existente.getIdInscripcion() != id) {
                return prepararVistaError(model, inscripcion,
                        "❌ Ya pertenece a otra inscripción.");
            }
            mensajeAccion = "ℹ Familiar ya estaba en la inscripción.";
        } else {
            nuevoFamiliar.setIdInscripcion(id);
            socioRepository.addSocio(nuevoFamiliar);
            mensajeAccion = "✔ Familiar añadido correctamente.";
        }

        // Actualizar familiares en memoria
        inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));

        // Recalcular cuota correctamente
        inscripcion.recalcularCuota();

        // Si hay menores o múltiples adultos → FAMILIAR
        if (inscripcion.getNumAdultos() > 1 || inscripcion.getNumMenores() > 0) {
            inscripcion.setTipo(TipoInscripcion.FAMILIAR);
        }

        // Guardar tipo + cuota en BD
        inscripcionRepository.updateInscripcion(inscripcion);

        return prepararVistaCorrecta(model, inscripcion, mensajeAccion);
    }

    private void addDatosVista(ModelAndView model, Inscripcion inscripcion) {
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());
    }

    private ModelAndView prepararVistaError(ModelAndView model, Inscripcion inscripcion, String mensaje) {
        addDatosVista(model, inscripcion);
        model.addObject("mensaje", mensaje);
        return model;
    }

    private ModelAndView prepararVistaCorrecta(ModelAndView model, Inscripcion inscripcion, String mensajeAccion) {
        addDatosVista(model, inscripcion);
        model.addObject("mensaje",
                mensajeAccion + String.format(" Cuota actualizada: %.1f €", inscripcion.getCuota()));
        return model;
    }

    private boolean esDniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Z]")) return false;
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        return letras.charAt(numero % 23) == dni.charAt(8);
    }
}
