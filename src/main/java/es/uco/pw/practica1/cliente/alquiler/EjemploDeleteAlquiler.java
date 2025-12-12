package es.uco.pw.practica1.cliente.alquiler;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploDeleteAlquiler {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String base = "http://localhost:8080/api/alquileres";

        System.out.println("==== DELETE 1: Cancelar alquiler futuro ID 10===");
        deleteAlquiler(rest, base, 21);

        System.out.println("\n==== DELETE 2: Borrar alquiler inexistente ====");
        deleteAlquiler(rest, base, 999);
    }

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
