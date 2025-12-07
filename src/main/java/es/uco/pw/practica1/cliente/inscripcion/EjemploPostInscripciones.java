package es.uco.pw.practica1.cliente.inscripcion;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploPostInscripciones {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String base = "http://localhost:8080/api/inscripciones";

        // DNI válidos y sin inscripción
        String dniIndividual = "24976016V";
        String dniFamiliar   = "42024608C";

        System.out.println("\n==== POST 1: Crear Individual ====");
        try {
            ResponseEntity<Inscripcion> r =
                rest.postForEntity(base + "/individual/{dni}", null, Inscripcion.class, dniIndividual);
            System.out.println(r.getStatusCode());
            System.out.println(r.getBody());
        } catch (HttpClientErrorException e) {
            System.out.println("❌ " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        }

        System.out.println("\n==== POST 2: Crear Familiar ====");
        try {
            ResponseEntity<Inscripcion> r =
                rest.postForEntity(base + "/familiar/{dni}", null, Inscripcion.class, dniFamiliar);
            System.out.println(r.getStatusCode());
            System.out.println(r.getBody());
        } catch (HttpClientErrorException e) {
            System.out.println("❌ " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        }
    }
}
