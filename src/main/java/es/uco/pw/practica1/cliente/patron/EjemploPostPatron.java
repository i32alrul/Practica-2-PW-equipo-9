package es.uco.pw.practica1.cliente.patron;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.patron.Patron;

/**
 * Cliente de ejemplo para demostrar cómo crear un nuevo patrón
 * a través de una petición POST a la API REST.
 */
public class EjemploPostPatron {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/patrones";

        // 1. Creamos un nuevo patrón
        Patron nuevoPatron = new Patron();
        nuevoPatron.setDni("15549751A"); // DNI único
        nuevoPatron.setNombre("Alvaro");
        nuevoPatron.setApellidos("Pérez García");
        nuevoPatron.setFechaNacimiento(LocalDate.of(1985, 5, 15));
        nuevoPatron.setExpiracionTituloPatron(LocalDate.of(2030, 12, 31));

        System.out.println("Intentando crear el patrón: " + nuevoPatron.getDni());

        try {
            // 2. Realizamos la petición POST
            ResponseEntity<Patron> respuesta = rest.postForEntity(
                    baseURL,
                    nuevoPatron,
                    Patron.class
            );

            System.out.println("✔️ Patrón creado con éxito.");
            System.out.println("Código HTTP: " + respuesta.getStatusCode());
            System.out.println("Respuesta:");
            System.out.println(respuesta.getBody());

        } catch (HttpClientErrorException e) {
            System.err.println("❌ Error al crear el patrón:");
            System.err.println("Código HTTP: " + e.getStatusCode());
            System.err.println("Respuesta del servidor: " + e.getResponseBodyAsString());
        }
    }
}