package es.uco.pw.practica1.cliente.reserva;

import java.util.HashMap;
import java.util.Map;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploPatchReserva {

    public static void main(String[] args) {
        
        RestTemplate rest = new RestTemplate();
        String base = "http://localhost:8080/api/reservas";

        // ID de la reserva a modificar (Asegúrate de que existe, por ejemplo la 1)
        int idReserva = 1;

        System.out.println("==== PATCH: Modificando reserva ID " + idReserva + " ====");

        // Preparamos los datos a cambiar (JSON parcial)
        // Spring Boot convierte este Map automáticamente a JSON
        Map<String, Object> cambios = new HashMap<>();
        cambios.put("plazas", 10); // Cambiamos a 10 plazas
        cambios.put("proposito", "Evento Actualizado desde Java");

        try {
            // Hacemos la petición PATCH
            // patchForObject(url, objeto_con_datos, clase_respuesta)
            Object respuesta = rest.patchForObject(base + "/" + idReserva, cambios, Object.class);
            
            System.out.println("✔️ Reserva modificada correctamente.");
            System.out.println("📄 Respuesta del servidor: " + respuesta);

        } 
        catch (HttpClientErrorException.NotFound e) {
            System.out.println("⚠️ No existe la reserva con ID " + idReserva);
        }
        catch (HttpClientErrorException.Conflict e) {
            System.out.println("⛔ Error de conflicto (quizás falta capacidad en el barco o fecha no válida):");
            System.out.println("   " + e.getResponseBodyAsString());
        }
        catch (Exception e) {
            // Nota: El RestTemplate por defecto de Java a veces da error con PATCH ("Invalid HTTP method").
            // Si te pasa eso, avísame y usamos una librería extra, pero en Spring Boot suele ir bien.
            System.out.println("❌ Error inesperado: " + e.getMessage());
        }
    }
}