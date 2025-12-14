package es.uco.pw.practica1.controller.alquiler;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.PasajeroRepository;

/**
 * Controlador encargado de gestionar la visualización de los alquileres existentes.
 * <p>
 * Proporciona una vista que lista todos los alquileres registrados en el sistema,
 * incluyendo los pasajeros asociados a cada uno.
 * </p>
 */
@Controller
public class ObtenerAlquileresController {

    /** Repositorio para acceder a los datos de los alquileres. */
    private final AlquilerRepository alquilerRepository;
    
    /** Repositorio para acceder a los datos de los pasajeros (usado para otras operaciones si fuera necesario). */
    private final PasajeroRepository pasajeroRepository;

    /**
     * Constructor que inyecta las dependencias de los repositorios.
     *
     * @param alquilerRepository Repositorio para la gestión de alquileres.
     * @param pasajeroRepository Repositorio para la gestión de pasajeros.
     */
    public ObtenerAlquileresController(AlquilerRepository alquilerRepository, PasajeroRepository pasajeroRepository) {
        this.alquilerRepository = alquilerRepository;
        this.pasajeroRepository = pasajeroRepository;
    }

    /**
     * Maneja la solicitud GET para mostrar todos los alquileres.
     * <p>
     * Obtiene la lista completa de alquileres desde el repositorio. El método
     * {@code obtenerAlquileres} del repositorio ya se encarga de cargar los pasajeros.
     * </p>
     *
     * @return Un {@link ModelAndView} que contiene la vista {@code obtenerAlquileresView}
     *         y la lista de alquileres con sus pasajeros.
     */
    @GetMapping("/verAlquileres")
    public ModelAndView verAlquileres() {
        ModelAndView mv = new ModelAndView("obtenerAlquileresView");

        List<Alquiler> alquileres = alquilerRepository.obtenerAlquileres();

        mv.addObject("alquileres", alquileres);
        return mv;
    }
}
