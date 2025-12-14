package es.uco.pw.practica1.cliente.inscripcion;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.socio.Socio;

/**
 * Cliente de ejemplo para demostrar cómo añadir un nuevo socio (familiar)
 * a una inscripción existente a través de la API REST.
 */
public class EjemploPostFamiliar {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080";

        // ============================
        // 1️ DNI del titular EXISTENTE
        // ============================
        String dniTitular = "79839636N";   

        // ============================
        // 2️ Crear familiar nuevo
        // ============================
        Socio familiar = new Socio(
                "44444444Z",
                "Lucia",
                "Gómez Ruiz",
                "Calle Luna 12",
                LocalDate.of(2015, 5, 6),  // fecha nacimiento
                LocalDate.now(),           // fecha inscripción
                0                   // idInscripcion lo rellena el servidor
        );

        try {
            ResponseEntity<Socio> respuesta = rest.postForEntity(
                    baseURL + "/api/socios/" + dniTitular + "/familiar",
                    familiar,
                    Socio.class
            );

            System.out.println("HTTP: " + respuesta.getStatusCode());
            System.out.println("Respuesta:");
            System.out.println(respuesta.getBody());

        } catch (Exception e) {
            System.out.println("❌ Error realizando POST:");
            System.out.println(e.getMessage());
        }
    }
}
