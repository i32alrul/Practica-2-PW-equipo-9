package es.uco.pw.practica1.cliente.reserva;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Cliente de ejemplo para demostrar cómo crear una nueva reserva
 * a través de una petición POST a la API REST, utilizando el cliente HTTP de Java 11.
 */
public class EjemploPostReserva {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {
        System.out.println("🚢 CLIENTE: Probando POST Reserva...");

        // Datos conocidos de tu BD (asegúrate de que existen)
        String json = "{"
                + "\"fechaReserva\": \"2026-09-20\","
                + "\"plazas\": 4,"
                + "\"proposito\": \"Prueba Cliente Java\","
                + "\"dniSocio\": \"49506203Z\","       
                + "\"matriculaEmbarcacion\": \"9231EVJ\"" 
                + "}";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/reservas"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Status: " + response.statusCode());
            System.out.println("Respuesta: " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}