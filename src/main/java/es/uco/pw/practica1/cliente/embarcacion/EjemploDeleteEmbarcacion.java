package es.uco.pw.practica1.cliente.embarcacion;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de ejemplo para demostrar cómo eliminar una embarcación a través de la API REST.
 * <p>
 * Se realizan pruebas para tres escenarios:
 * <ol>
 *     <li>Eliminar una embarcación que existe y no tiene dependencias.</li>
 *     <li>Intentar eliminar una embarcación con una matrícula que no existe.</li>
 *     <li>Intentar eliminar una embarcación que tiene alquileres o reservas (conflicto).</li>
 * </ol>
 * </p>
 */
public class EjemploDeleteEmbarcacion {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/embarcaciones";

        // ========= EJEMPLO 1: DELETE válido - Embarcación sin alquileres ni reservas =========
        try {
            System.out.println("\n==== DELETE 1: Eliminar embarcación sin vínculos ====");

            // Asegúrate de que esta matrícula exista en tu BD y NO esté vinculada a alquileres/reservas
            String matriculaAEliminar = "2510VFT"; 

            rest.delete(baseURL + "/{matricula}", matriculaAEliminar);
            System.out.println("Embarcación con matrícula " + matriculaAEliminar + " eliminada con éxito.");

        } catch (HttpClientErrorException e) {
            System.err.println("Error en DELETE 1: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 2: DELETE a embarcación que NO existe =========
        try {
            System.out.println("\n==== DELETE 2: Eliminar embarcación inexistente ====");

            String matriculaInexistente = "0000-XXX"; 

            rest.delete(baseURL + "/{matricula}", matriculaInexistente);
            System.out.println("Embarcación con matrícula " + matriculaInexistente + " eliminada con éxito (esto no debería pasar).");

        } catch (HttpClientErrorException e) {
            System.err.println("Respuesta esperada. Error en DELETE 2: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 3: DELETE a embarcación con ALQUILERES/RESERVAS (CONFLICT) =========
        try {
            System.out.println("\n==== DELETE 3: Eliminar embarcación con alquileres/reservas ====");

            // Para que esta prueba funcione, la matrícula '9876-XYZ' debe tener un alquiler o reserva en la BD.
            String matriculaVinculada = "0987ERT"; 
            
            rest.delete(baseURL + "/{matricula}", matriculaVinculada);
            System.out.println("Embarcación con matrícula " + matriculaVinculada + " eliminada con éxito (esto no debería pasar).");

        } catch (HttpClientErrorException e) {
            System.err.println("Respuesta esperada. Error en DELETE 3: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }
    }
}
