package es.uco.pw.practica1.controller.alquiler;

import java.time.temporal.ChronoUnit;
//import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.socio.Socio;
//import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class InsertarAlquilerController {

    private final AlquilerRepository alquilerRepository;
    private final SocioRepository socioRepository;
    private final EmbarcacionRepository embarcacionRepository;

    public InsertarAlquilerController(AlquilerRepository alquilerRepository,
                                      SocioRepository socioRepository,
                                      EmbarcacionRepository embarcacionRepository) {
        this.alquilerRepository = alquilerRepository;
        this.socioRepository = socioRepository;
        this.embarcacionRepository = embarcacionRepository;
    }

    /**
     * Muestra el formulario.
     * MEJORA: Carga las listas de Socios y Barcos para los desplegables.
     */
    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        
        // Cargamos las listas para facilitar la elección al usuario
        mv.addObject("socios", socioRepository.obtenerSocios());
        mv.addObject("embarcaciones", embarcacionRepository.obtenerEmbarcaciones());
        
        return mv;
    }

    /**
     * Procesa la inserción.
     */
    @PostMapping("/insertarAlquiler")
    public ModelAndView insertarAlquiler(@ModelAttribute("alquiler") Alquiler alquiler) {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        
        // Recargar listas en caso de error para que no desaparezcan
        mv.addObject("socios", socioRepository.obtenerSocios());
        mv.addObject("embarcaciones", embarcacionRepository.obtenerEmbarcaciones());

        try {
            // 1. Validar Fechas
            if (alquiler.getFechaInicio() == null || alquiler.getFechaFin() == null) {
                mv.addObject("mensaje", "❌ Debes seleccionar fecha de inicio y fin.");
                return mv;
            }
            if (alquiler.getFechaFin().isBefore(alquiler.getFechaInicio())) {
                mv.addObject("mensaje", "❌ La fecha de fin no puede ser anterior a la de inicio.");
                return mv;
            }

            // 2. Validar Socio
            Socio socio = socioRepository.obtenerSocioPorDni(alquiler.getDniSocio());
            if (socio == null) {
                mv.addObject("mensaje", "❌ El socio seleccionado no existe.");
                return mv;
            }

            // 3. Validar Disponibilidad (Lógica simple en memoria)
            // Comprobamos si el barco ya tiene un alquiler que choque con estas fechas
            boolean ocupado = alquilerRepository.obtenerAlquileres().stream().anyMatch(a -> 
                a.getMatriculaEmbarcacion().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()) &&
                // Lógica de solapamiento de fechas:
                !(alquiler.getFechaFin().isBefore(a.getFechaInicio()) || 
                  alquiler.getFechaInicio().isAfter(a.getFechaFin()))
            );

            if (ocupado) {
                mv.addObject("mensaje", "❌ La embarcación ya está alquilada en esas fechas.");
                return mv;
            }

            // 4. Calcular Precio (20€ por día)
            long dias = ChronoUnit.DAYS.between(alquiler.getFechaInicio(), alquiler.getFechaFin());
            if (dias < 1) dias = 1; // Mínimo 1 día
            double precioTotal = dias * 20.0; 
            alquiler.setPrecio(precioTotal);

            // 5. Guardar
            boolean exito = alquilerRepository.addAlquiler(alquiler);

            if (exito) {
                mv.addObject("mensaje", "✅ Alquiler registrado. Precio: " + precioTotal + "€");
                mv.addObject("alquiler", new Alquiler()); // Limpiar formulario
            } else {
                mv.addObject("mensaje", "⚠️ Error al guardar en base de datos.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mv.addObject("mensaje", "❌ Error técnico: " + e.getMessage());
        }

        return mv;
    }
}