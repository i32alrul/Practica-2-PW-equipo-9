package es.uco.pw.practica1.controller.alquiler;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador encargado de gestionar la inserción de nuevos alquileres.
 */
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

    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        return mv;
    }

    @PostMapping("/insertarAlquiler")
    public ModelAndView insertarAlquiler(@ModelAttribute("alquiler") Alquiler alquiler,
                                         @RequestParam(name = "dnisPasajeros", required = false) String dnisPasajeros) {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");

        try {
            // =========================================================
            // 1. VALIDACIÓN DEL TITULAR (SOCIO RESPONSABLE)
            // =========================================================
            Socio socio = socioRepository.obtenerSocioPorDni(alquiler.getDniSocio());
            if (socio == null) {
                mv.addObject("mensaje", "❌ El DNI del titular no pertenece a ningún socio registrado.");
                return mv;
            }
            // Asignar nombre del titular automáticamente
            alquiler.setTitular(socio.getNombre() + " " + socio.getApellidos());

            // =========================================================
            // 2. VALIDACIÓN DE LA EMBARCACIÓN
            // =========================================================
            boolean embarcacionExiste = embarcacionRepository.obtenerEmbarcaciones().stream()
                    .anyMatch(e -> e.getMatricula().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()));

            if (!embarcacionExiste) {
                mv.addObject("mensaje", "❌ No existe ninguna embarcación con matrícula " + alquiler.getMatriculaEmbarcacion());
                return mv;
            }

            // =========================================================
            // 3. VALIDACIÓN DE FECHAS
            // =========================================================
            if (alquiler.getFechaInicio() == null || alquiler.getFechaFin() == null ||
                alquiler.getFechaFin().isBefore(alquiler.getFechaInicio())) {
                mv.addObject("mensaje", "❌ Las fechas no son válidas (la fecha fin es anterior a la inicio).");
                return mv;
            }

            // =========================================================
            // 4. COMPROBAR DISPONIBILIDAD (SI YA ESTÁ ALQUILADA)
            // =========================================================
            boolean ocupada = alquilerRepository.obtenerAlquileres().stream().anyMatch(a ->
                a.getMatriculaEmbarcacion().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()) &&
                !(alquiler.getFechaFin().isBefore(a.getFechaInicio()) ||
                  alquiler.getFechaInicio().isAfter(a.getFechaFin()))
            );

            if (ocupada) {
                mv.addObject("mensaje", "❌ La embarcación ya está reservada en esas fechas.");
                return mv;
            }

            // =========================================================
            // 5. VALIDACIÓN Y PROCESADO DE PASAJEROS (CRÍTICO)
            // =========================================================
            if (dnisPasajeros != null && !dnisPasajeros.trim().isEmpty()) {
                
                // A) Limpiamos la lista (quitamos espacios y vacíos)
                List<String> listaDnis = Arrays.stream(dnisPasajeros.split(","))
                                               .map(String::trim)
                                               .filter(dni -> !dni.isEmpty())
                                               .collect(Collectors.toList());

                // B) VERIFICAMOS QUE CADA PASAJERO SEA UN SOCIO REAL
                // Esto es obligatorio porque tu BD tiene una Foreign Key que apunta a 'socio'
                for (String dniPasajero : listaDnis) {
                    if (socioRepository.obtenerSocioPorDni(dniPasajero) == null) {
                        mv.addObject("mensaje", "❌ Error: El pasajero con DNI " + dniPasajero + " no está registrado como socio.");
                        return mv; // Detenemos el proceso aquí
                    }
                }

                // C) Si todos existen, los añadimos al objeto Alquiler
                alquiler.setDnisPasajeros(listaDnis);
            }

            // =========================================================
            // 6. CALCULAR PRECIO Y GUARDAR
            // =========================================================
            alquiler.calcularPrecio();

            // Llamamos al repositorio (que debe ejecutar el INSERT del alquiler + el INSERT de los pasajeros)
            boolean exito = alquilerRepository.addAlquiler(alquiler);

            mv.addObject("mensaje",
                exito ? "✅ Alquiler registrado correctamente. Precio: " + alquiler.getPrecio() + "€"
                      : "⚠️ Hubo un error técnico al guardar el alquiler en la base de datos.");

        } catch (Exception e) {
            e.printStackTrace(); // Imprime el error en la consola del servidor para que lo veas
            mv.addObject("mensaje", "❌ Error inesperado: " + e.getMessage());
        }

        return mv;
    }
}