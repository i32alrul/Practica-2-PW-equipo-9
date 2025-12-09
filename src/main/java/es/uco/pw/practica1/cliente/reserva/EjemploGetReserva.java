package es.uco.pw.practica1.cliente.reserva;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class EjemploGetReserva {

    public static void main(String[] args) {
        System.out.println("🚢 CLIENTE: Probando GET Reservas...");

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/reservas"))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Status: " + response.statusCode());
            System.out.println("Lista de Reservas: " + response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}