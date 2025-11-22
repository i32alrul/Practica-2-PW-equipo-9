package es.uco.pw.practica1.controller.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/**
 * Controlador principal encargado de mostrar la página de inicio del sistema.
 *
 * <p>Proporciona acceso al panel principal de la aplicación,
 * desde el cual el usuario puede navegar hacia las distintas operaciones
 * disponibles en el Club Náutico (gestión de socios, embarcaciones,
 * patrones, reservas, etc.).</p>
 */
@Controller
public class HomeController {

    /**
     * GET: Muestra la vista principal del sistema.
     *
     * <p>Responde tanto a la ruta raíz "/" como a "/home", cargando
     * la vista "home" e incluyendo un título identificativo del panel.
     * Esta página actúa como menú inicial para acceder a las distintas
     * funcionalidades de la aplicación.</p>
     *
     * @return ModelAndView con la vista "home" y el atributo "titulo"
     *         para mostrar un encabezado en la interfaz.
     */
    @GetMapping({"/", "/home"})
    public ModelAndView home() {
        ModelAndView mv = new ModelAndView("home");
        mv.addObject("titulo", "Club Náutico - Panel Principal");
        return mv;
    }
}
