package es.uco.pw.practica1.cliente.alquiler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;

/**
 * Cliente de ejemplo para demostrar cómo crear un nuevo alquiler a través de la API REST.
 * <p>
 * El proceso consiste en dos pasos:
 * <ol>
 *     <li>Realizar una petición GET para encontrar embarcaciones disponibles en un rango de fechas.</li>
 *     <li>Si se encuentra una embarcación, realizar una petición POST para crear el alquiler con los datos necesarios.</li>
 * </ol>
 * </p>
 */
public class EjemploPostAlquiler {
    /**
     * Método principal que ejecuta el cliente de ejemplo.
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080";
        
        LocalDate fechaInicio = LocalDate.of(2030, 12, 10);
        LocalDate fechaFin = LocalDate.of(2031, 12, 30);
        
        String fechaInicioStr = fechaInicio.toString();
        String fechaFinStr = fechaFin.toString();
        
        String matriculaDisponible = null;

        try {
            String disponibilidadURL = baseURL + "/api/alquileres/disponibles/" + fechaInicioStr + "/" + fechaFinStr;
            
            ResponseEntity<Embarcacion[]> respuesta = rest.getForEntity(disponibilidadURL, Embarcacion[].class);

            List<Embarcacion> disponibles = Arrays.asList(respuesta.getBody());
            
            if (disponibles != null && !disponibles.isEmpty()) {
                Embarcacion embarcacionSeleccionada = disponibles.get(0);
                matriculaDisponible = embarcacionSeleccionada.getMatricula();

                System.out.println("Embarcación disponible encontrada: Matrícula " + matriculaDisponible);
                
            } else {
                System.out.println("No se encontraron Embarcacion disponibles en ese rango de fechas.");
                return;
            }

        } catch (Exception e) {
            System.err.println("Error en la consulta GET de disponibilidad:");
            System.err.println(e.getMessage());
            return;
        }

        if (matriculaDisponible != null) {
            System.out.println("\n--- Intentando crear alquiler ---");
            
            // Creamos el objeto Alquiler con los datos básicos
            // Constructor: DNI Socio, Matrícula, Inicio, Fin
            Alquiler nuevoAlquiler = new Alquiler(
                "24976016V",        // DNI del Socio titular
                matriculaDisponible,
                fechaInicio,
                fechaFin
            );

            List<String> listaPasajeros = new ArrayList<>();
            listaPasajeros.add("DNI-PASA-1"); // Pasajero 1
            listaPasajeros.add("DNI-PASA-2"); // Pasajero 2

            nuevoAlquiler.setPasajeros(listaPasajeros);
            
            
            System.out.println("Solicitando alquiler para " + (listaPasajeros.size() + 1) + " personas (1 Titular + " + listaPasajeros.size() + " Acompañantes).");

            try {
                ResponseEntity<Alquiler> respuestaPost = rest.postForEntity(
                    baseURL + "/api/alquileres",
                    nuevoAlquiler,
                    Alquiler.class
                );

                System.out.println(" Alquiler creado con éxito.");
                System.out.println("HTTP Status: " + respuestaPost.getStatusCode());
                System.out.println("Datos devueltos: " + respuestaPost.getBody());
                
            } catch (HttpClientErrorException e) {
                // Aquí capturamos los errores 400 (Bad Request) o 409 (Conflict/Aforo)
                System.err.println("\n❌ EL SERVIDOR RECHAZÓ EL ALQUILER:");
                System.err.println("Código HTTP: " + e.getStatusCode());
                System.err.println("Mensaje del Servidor: " + e.getResponseBodyAsString());
                
            } catch (Exception e) {
                System.err.println("Error general realizando POST de Alquiler: " + e.getMessage());
            }
        }
    }
}