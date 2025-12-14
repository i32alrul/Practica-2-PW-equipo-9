package es.uco.pw.practica1.cliente.alquiler;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Cliente de ejemplo para demostrar cómo eliminar un alquiler a través de la API REST.
 * <p>
 * Se realizan pruebas para dos escenarios:
 * <ul>
 *     <li>Eliminar un alquiler que existe.</li>
 *     <li>Intentar eliminar un alquiler con un ID que no existe.</li>
 * </ul>
 * </p>
 */
public class EjemploDeleteAlquiler {
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String base = "http://localhost:8080/api/alquileres";

        System.out.println("==== DELETE 1: Cancelar alquiler futuro ID 29===");
        deleteAlquiler(rest, base, 29);

        System.out.println("\n==== DELETE 2: Borrar alquiler inexistente ====");
        deleteAlquiler(rest, base, 999);
    }

    /**
     * Realiza una petición DELETE a la API para eliminar un alquiler por su ID.
     *
     * @param rest   La instancia de {@link RestTemplate} para realizar la petición.
     * @param base   La URL base de la API de alquileres.
     * @param id     El ID del alquiler a eliminar.
     */
    private static void deleteAlquiler(RestTemplate rest, String base, int id) {
        try {
            rest.delete(base + "/" + id);
            System.out.println("✔️ Eliminado correctamente.");
        } 
        catch (HttpClientErrorException.NotFound e) {
            System.out.println("⚠️ No existe el alquiler con ID " + id);
        } 
        catch (HttpClientErrorException e) {
            System.out.println("❌ Error HTTP: " + e.getStatusCode());
        } 
        catch (Exception e) {
            System.out.println("❌ Error inesperado: " + e.getMessage());
        }
    }
}
