package es.uco.pw.practica1.cliente.inscripcion;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;

/**
 * Cliente de ejemplo para demostrar cómo crear una nueva inscripción de tipo INDIVIDUAL
 * para un socio titular a través de la API REST.
 */
public class EjemploPostInscripcionIndividual {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/inscripciones";

        // DNI del socio existente sin inscripción
        String dniTitular = "99661192F"; // <-- CAMBIAR ESTO por un DNI válido

        try {
            ResponseEntity<Inscripcion> respuesta = rest.postForEntity(
                    baseURL + "/individual/" + dniTitular,
                    null,          // No enviamos cuerpo JSON
                    Inscripcion.class
            );

            System.out.println("HTTP: " + respuesta.getStatusCode());
            System.out.println("Inscripción creada:");
            System.out.println(respuesta.getBody());

        } catch (Exception e) {
            System.out.println("❌ Error POST inscripcion individual:");
            System.out.println(e.getMessage());
        }
    }
}
