package es.uco.pw.practica1.cliente.inscripcion;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;

/**
 * Cliente de ejemplo para demostrar cómo crear una nueva inscripción de tipo FAMILIAR
 * para un socio titular a través de la API REST.
 */
public class EjemploPostInscripcionFamiliar {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/inscripciones";

        // DNI del socio titular adulto sin inscripción previa
        String dniTitular = "46870613V"; // 

        try {
            ResponseEntity<Inscripcion> respuesta = rest.postForEntity(
                    baseURL + "/familiar/" + dniTitular,
                    null,
                    Inscripcion.class
            );

            System.out.println("HTTP: " + respuesta.getStatusCode());
            System.out.println("Inscripción familiar creada:");
            System.out.println(respuesta.getBody());

        } catch (Exception e) {
            System.out.println("❌ Error POST inscripcion familiar:");
            System.out.println(e.getMessage());
        }
    }
}
