package es.uco.pw.practica1.cliente.socio;

import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de ejemplo para demostrar cómo eliminar un socio a través de la API REST.
 * <p>
 * Se realizan pruebas para tres escenarios:
 * <ol>
 *     <li>Eliminar un socio que existe y no tiene inscripción.</li>
 *     <li>Intentar eliminar un socio con una inscripción activa (esperando un conflicto).</li>
 *     <li>Intentar eliminar un socio que no existe.</li>
 * </ol>
 * </p>
 */
public class EjemploDeleteSocio {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/socios";

        // ========= EJEMPLO 1: DELETE válido =========
        try {
            System.out.println("==== DELETE 1: Socio sin inscripción ====");

            String dni = "99661192F";   // debe existir y tener idInscripcion = 0

            rest.delete(baseURL + "/{dni}", dni);
            System.out.println("Socio eliminado con éxito.");

        } catch (RestClientException e) {
            System.out.println("❌ Error DELETE 1: " + e.getMessage());
        }


        // ========= EJEMPLO 2: DELETE → socio con inscripción (CONFLICT) =========
        try {
            System.out.println("==== DELETE 2: Socio con inscripción activa ====");

            String dni = "94059622H";   // este tiene inscripción familiar

            rest.delete(baseURL + "/{dni}", dni);

        } catch (RestClientException e) {
            System.out.println("❌ Error DELETE 2:");
            System.out.println(e.getMessage());
        }


        // ========= EJEMPLO 3: DELETE → socio que no existe =========
        try {
            System.out.println("==== DELETE 3: Socio inexistente ====");

            String dni = "00000000X";

            rest.delete(baseURL + "/{dni}", dni);

        } catch (RestClientException e) {
            System.out.println("❌ Error DELETE 3:");
            System.out.println(e.getMessage());
        }
    }
}
