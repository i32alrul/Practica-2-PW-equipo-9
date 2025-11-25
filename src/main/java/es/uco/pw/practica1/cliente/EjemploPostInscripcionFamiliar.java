package es.uco.pw.practica1.cliente;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;

public class EjemploPostInscripcionFamiliar {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/inscripciones";

        // DNI del socio titular adulto sin inscripción previa
        String dniTitular = "32165498H"; // <-- CAMBIA ESTO por un DNI válido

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
