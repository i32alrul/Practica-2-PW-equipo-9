package es.uco.pw.practica1.cliente.inscripcion;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploDeleteInscripcion {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/inscripciones";

        // DELETE válida: borrar la inscripción cuyo titular es 24976016V
        System.out.println("==== DELETE 1: Eliminar inscripción del titular 24976016V ====");
        try {
            rest.delete(baseURL + "/{dniTitular}", "24976016V");
            System.out.println("✔️ Eliminada correctamente.");
        } catch (HttpClientErrorException e) {
            System.out.println("❌ " + e.getStatusCode() + " " + e.getResponseBodyAsString());
        }

        // DELETE inexistente
        System.out.println("==== DELETE 2: Inscripción inexistente ====");
        try {
            rest.delete(baseURL + "/{dniTitular}", "00000000X");
            System.out.println("✔️ Eliminada correctamente.");
        } catch (HttpClientErrorException e) {
            System.out.println("❌ " + e.getStatusCode() + " " + e.getResponseBodyAsString());
        }
    }
}
