package es.uco.pw.practica1.controller.alquiler;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.PasajeroRepository;

@Controller
public class ObtenerAlquileresController {

    /** Repositorios */
    private final AlquilerRepository alquilerRepository;
    private final PasajeroRepository pasajeroRepository;

    /** Inyección por constructor */
    public ObtenerAlquileresController(AlquilerRepository alquilerRepository, PasajeroRepository pasajeroRepository) {
        this.alquilerRepository = alquilerRepository;
        this.pasajeroRepository = pasajeroRepository;
    }

    /**
     * GET /verAlquileres
     * Obtiene los alquileres y les añade la lista de pasajeros asociados
     */
    @GetMapping("/verAlquileres")
    public ModelAndView verAlquileres() {
        ModelAndView mv = new ModelAndView("obtenerAlquileresView");

        List<Alquiler> alquileres = alquilerRepository.obtenerAlquileres();

        // Añadir pasajeros (DNIs) a cada alquiler
        alquileres.forEach(alquiler -> {
            List<String> pasajeros = pasajeroRepository.findDnisByAlquilerId(alquiler.getId());
            alquiler.setPasajeros(pasajeros);
        });

        mv.addObject("alquileres", alquileres);
        return mv;
    }
}
