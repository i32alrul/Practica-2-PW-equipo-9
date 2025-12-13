package es.uco.pw.practica1.cliente.reserva;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;

/**
 * Cliente de ejemplo para demostrar cómo modificar la fecha de una reserva existente
 * utilizando una petición PATCH con el cliente HTTP de Java 11.
 */
public class EjemploPatchFecha {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {
        
        // --- CONFIGURACIÓN ---
        String base = "http://localhost:8080/api/reservas";
        
        // IMPORTANTE: Pon aquí el ID de una reserva que sepas que existe.
        // Ejemplo: Si creaste una para el 2026-02-02, usaremos su ID.
        int idReserva = 11; 

        // FECHA NUEVA: Debe ser POSTERIOR a la que tiene la reserva ahora mismo.
        // Si la original es 2026-02-02, probamos con 2026-03-01.
        String nuevaFecha = "2027-03-01"; 

        System.out.println("==== PATCH: Cambiando fecha de la reserva ID " + idReserva + " ====");
        System.out.println("📅 Intentando moverla al: " + nuevaFecha);

        // JSON con solo el campo que queremos cambiar
        String jsonBody = "{\"fechaReserva\": \"" + nuevaFecha + "\"}";

        HttpClient client = HttpClient.newHttpClient();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(base + "/" + idReserva))
                    .header("Content-Type", "application/json")
                    .method("PATCH", BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Status Code: " + response.statusCode());
            System.out.println("Respuesta: " + response.body());

            if (response.statusCode() == 200) {
                System.out.println("✅ ¡Éxito! La fecha se ha actualizado.");
            } else if (response.statusCode() == 409) {
                System.out.println("⛔ Fallo esperado (o no): Conflicto de reglas.");
                System.out.println("   Puede ser que la fecha no sea posterior o el barco esté ocupado.");
            }

        // ... código anterior ...
        } catch (Exception e) {
            System.out.println("❌ Ocurrió un error en el cliente:");
            e.printStackTrace(); // <--- ESTO ES LO IMPORTANTE
        }
    }
}
    