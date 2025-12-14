package es.uco.pw.practica1.controller.embarcacion;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

/**
 * Controlador encargado de gestionar la búsqueda de embarcaciones
 * disponibles entre dos fechas determinadas.
 * 
 * Permite mostrar un formulario de búsqueda y procesar la consulta
 * devolviendo las embarcaciones libres en el intervalo indicado.
 * 
 * @author TuNombre
 */
@Controller
public class BuscarDisponiblesPorFechaController {

    /**
     * Repositorio de alquileres.
     * Se utiliza para consultar la disponibilidad de embarcaciones.
     */
    private final AlquilerRepository alquilerRepository;

    /**
     * Repositorio de socios.
     * Se usa para obtener la lista de socios y mostrarla en la vista.
     */
    private final SocioRepository socioRepository;

    /**
     * Constructor del controlador.
     * 
     * @param alquilerRepository repositorio que gestiona los alquileres
     * @param socioRepository repositorio que gestiona los socios
     */
    public BuscarDisponiblesPorFechaController(
            AlquilerRepository alquilerRepository,
            SocioRepository socioRepository) {
        this.alquilerRepository = alquilerRepository;
        this.socioRepository = socioRepository;
    }

    /**
     * Muestra el formulario inicial para buscar embarcaciones disponibles.
     * 
     * @return ModelAndView con la vista del formulario y la lista de socios
     */
    @GetMapping("/buscarDisponibles")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("buscarDisponiblesView");
        mv.addObject("socios", socioRepository.obtenerSocios());
        mv.addObject("embarcacionesDisponibles", null);
        return mv;
    }

    /**
     * Procesa la búsqueda de embarcaciones disponibles entre dos fechas.
     * 
     * Valida las fechas introducidas y consulta el repositorio de alquileres
     * para obtener las embarcaciones libres en ese periodo.
     * 
     * @param dniSocio DNI del socio que realiza la consulta
     * @param inicio fecha de inicio del periodo de búsqueda
     * @param fin fecha de fin del periodo de búsqueda
     * @return ModelAndView con el resultado de la búsqueda o un mensaje de error
     */
    @PostMapping("/buscarDisponibles")
    public ModelAndView procesarBusqueda(
            @RequestParam("dniSocio") String dniSocio,
            @RequestParam("fechaInicio") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam("fechaFin") 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        ModelAndView mv = new ModelAndView("buscarDisponiblesView");
        mv.addObject("socios", socioRepository.obtenerSocios());

        // Validación de fechas
        if (inicio == null || fin == null) {
            mv.addObject("error", "⚠ Debes introducir ambas fechas.");
            return mv;
        }

        if (fin.isBefore(inicio)) {
            mv.addObject("error", "⚠ La fecha de fin no puede ser anterior a la de inicio.");
            return mv;
        }

        try {
            // Búsqueda de embarcaciones disponibles
            List<Embarcacion> disponibles =
                    alquilerRepository.buscarDisponibles(inicio.toString(), fin.toString());

            // Enviar datos a la vista
            mv.addObject("dniSocio", dniSocio);
            mv.addObject("fechaInicio", inicio);
            mv.addObject("fechaFin", fin);
            mv.addObject("embarcacionesDisponibles", disponibles);

            if (disponibles.isEmpty()) {
                mv.addObject("error", "❌ No hay embarcaciones disponibles en esas fechas.");
            } else {
                mv.addObject("mensaje",
                        "✔ Se han encontrado " + disponibles.size() + " embarcaciones disponibles.");
            }

        } catch (Exception e) {
            mv.addObject("error", "❌ Error técnico al buscar: " + e.getMessage());
        }

        return mv;
    }
}
