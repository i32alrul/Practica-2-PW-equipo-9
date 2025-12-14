package es.uco.pw.practica1.cliente.inscripcion;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de ejemplo para demostrar cómo eliminar una inscripción a través de la API REST,
 * identificándola por el DNI de su titular.
 */
public class EjemploDeleteInscripcion {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/inscripciones";

        // DELETE válida: borrar la inscripción cuyo titular es 46870613V
        System.out.println("==== DELETE 1: Eliminar inscripción del titular 46870613V ====");
        try {
            rest.delete(baseURL + "/{dniTitular}", "46870613V");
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
