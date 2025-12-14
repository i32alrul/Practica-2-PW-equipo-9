package es.uco.pw.practica1.cliente.patron;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de ejemplo para demostrar cómo eliminar un patrón a través de la API REST.
 * <p>
 * Se realizan pruebas para tres escenarios:
 * <ol>
 *     <li>Eliminar un patrón que existe y no tiene embarcaciones asignadas.</li>
 *     <li>Intentar eliminar un patrón con un DNI que no existe.</li>
 *     <li>Intentar eliminar un patrón que está vinculado a una embarcación (conflicto).</li>
 * </ol>
 * </p>
 */
public class EjemploDeletePatron {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/patrones";

        // ========= EJEMPLO 1: DELETE válido - Patrón sin embarcaciones asignadas =========
        try {
            System.out.println("\n==== DELETE 1: Eliminar patrón sin embarcaciones ====");

            // Asegúrate de que este DNI exista y NO esté asignado a ninguna embarcación
            String dniAEliminar = "15549751A"; 

            rest.delete(baseURL + "/{dni}", dniAEliminar);
            System.out.println("Patrón con DNI " + dniAEliminar + " eliminado con éxito.");

        } catch (HttpClientErrorException e) {
            System.err.println(" Error en DELETE 1: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 2: DELETE a patrón que NO existe =========
        try {
            System.out.println("\n==== DELETE 2: Eliminar patrón inexistente ====");

            String dniInexistente = "00000000X"; 

            rest.delete(baseURL + "/{dni}", dniInexistente);
            System.out.println(" Patrón con DNI " + dniInexistente + " eliminado con éxito (esto no debería pasar).");

        } catch (HttpClientErrorException e) {
            System.err.println("Respuesta esperada. Error en DELETE 2: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 3: DELETE a patrón VINCULADO a una embarcación (CONFLICT) =========
        try {
            System.out.println("\n==== DELETE 3: Eliminar patrón vinculado a una embarcación ====");

            // Asegúrate de que este DNI exista y SÍ esté asignado a una embarcación
            String dniVinculado = "14614836S"; 

            rest.delete(baseURL + "/{dni}", dniVinculado);
            System.out.println(" Patrón con DNI " + dniVinculado + " eliminado con éxito (esto no debería pasar).");

        } catch (HttpClientErrorException e) {
            System.err.println("Respuesta esperada. Error en DELETE 3: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }
    }
}