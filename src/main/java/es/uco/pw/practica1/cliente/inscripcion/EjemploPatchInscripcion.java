package es.uco.pw.practica1.cliente.inscripcion;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploPatchInscripcion {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        String base = "http://localhost:8080/api/inscripciones";

        int idInsc = 20; // Inscripción FAMILIAR válida
        String dniFamiliar = "40579204M"; // ESTE tiene idInscripcion = 0

        System.out.println("\n==== PATCH 1: Añadir familiar ====");
        try {
            Inscripcion r = rest.patchForObject(
                base + "/{id}/add/{dni}",
                null,
                Inscripcion.class,
                idInsc, dniFamiliar
            );
            System.out.println(r);
        } catch (HttpClientErrorException e) {
            System.out.println("❌ " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        }

        System.out.println("\n==== PATCH 2: Quitar familiar ====");
        try {
            Inscripcion r = rest.patchForObject(
                base + "/{id}/remove/{dni}",
                null,
                Inscripcion.class,
                idInsc, dniFamiliar
            );
            System.out.println(r);
        } catch (HttpClientErrorException e) {
            System.out.println("❌ " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        }
    }
}
