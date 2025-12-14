package es.uco.pw.practica1.cliente.inscripcion;

import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;

/**
 * Cliente de ejemplo para demostrar cómo modificar una inscripción existente
 * utilizando peticiones PATCH a través de la API REST.
 * <p>
 * Este cliente prueba a añadir y luego a eliminar un familiar de una inscripción.
 * </p>
 */
public class EjemploPatchInscripcion {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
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
