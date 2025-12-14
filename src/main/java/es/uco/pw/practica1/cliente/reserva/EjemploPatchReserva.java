package es.uco.pw.practica1.cliente.reserva;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;

/**
 * Cliente de ejemplo para demostrar cómo modificar una reserva existente
 * utilizando una petición PATCH con el cliente HTTP de Java 11.
 * <p>
 * En este caso, se modifican las plazas y el propósito de la reserva.
 * </p>
 */
public class EjemploPatchReserva {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {
        
        // 1. Configuración
        String base = "http://localhost:8080/api/reservas";
        int idReserva = 11; // <--- Asegúrate de que este es el ID que creaste con el POST

        System.out.println("==== PATCH: Modificando reserva ID " + idReserva + " ====");

        // 2. Preparamos los datos (JSON) manualmente
        // Queremos cambiar plazas a 10 y el propósito
        String jsonBody = "{"
                + "\"plazas\": 3,"
                + "\"proposito\": \"Modificado con Cliente Java\""
                + "}";

        // 3. Creamos el cliente moderno (Soporta PATCH)
        HttpClient client = HttpClient.newHttpClient();

        try {
            // Construimos la petición PATCH
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(base + "/" + idReserva))
                    .header("Content-Type", "application/json")
                    .method("PATCH", BodyPublishers.ofString(jsonBody)) // Aquí usamos PATCH
                    .build();

            // 4. Enviamos la petición
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 5. Analizamos el resultado
            System.out.println("Status Code: " + response.statusCode());

            if (response.statusCode() == 200) {
                System.out.println("✔️ Reserva modificada correctamente.");
                System.out.println("📄 Respuesta del servidor: " + response.body());
            } else {
                System.out.println("❌ Error: " + response.statusCode());
                System.out.println("   " + response.body());
            }

        } catch (Exception e) {
            System.out.println("❌ Error inesperado: " + e.getMessage());
        }
    }
}