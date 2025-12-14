package es.uco.pw.practica1.cliente.reserva;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de ejemplo para demostrar cómo eliminar una reserva a través de la API REST.
 * <p>
 * Se realizan pruebas para dos escenarios:
 * <ul>
 *     <li>Eliminar una reserva que existe.</li>
 *     <li>Intentar eliminar una reserva con un ID que no existe.</li>
 * </ul>
 * </p>
 */
public class EjemploDeleteReserva {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String base = "http://localhost:8080/api/reservas";

        // CASO 1: Intentar borrar una reserva que (probablemente) acabas de crear.
        System.out.println("==== DELETE 1: Cancelar reserva ID 10 ===");
        deleteReserva(rest, base, 10);

        // CASO 2: Intentar borrar una reserva que no existe para probar el error 404.
        System.out.println("\n==== DELETE 2: Borrar reserva inexistente (ID 999) ====");
        deleteReserva(rest, base, 999);
    }

    /**
     * Realiza una petición DELETE a la API para eliminar una reserva por su ID.
     *
     * @param rest   La instancia de {@link RestTemplate} para realizar la petición.
     * @param base   La URL base de la API de reservas.
     * @param id     El ID de la reserva a eliminar.
     */
    private static void deleteReserva(RestTemplate rest, String base, int id) {
        try {
            rest.delete(base + "/" + id);
            System.out.println("✔️ Reserva eliminada correctamente.");
        } 
        catch (HttpClientErrorException.NotFound e) {
            System.out.println("⚠️ No existe la reserva con ID " + id);
        } 
        catch (HttpClientErrorException.Conflict e) {
            // Este error salta si intentas borrar una reserva pasada o para mañana (regla de negocio)
            System.out.println("⛔ No se puede cancelar: La reserva ya ha pasado o es para una fecha muy próxima.");
        }
        catch (HttpClientErrorException e) {
            System.out.println("❌ Error HTTP: " + e.getStatusCode());
        } 
        catch (Exception e) {
            System.out.println("❌ Error inesperado: " + e.getMessage());
        }
    }
}