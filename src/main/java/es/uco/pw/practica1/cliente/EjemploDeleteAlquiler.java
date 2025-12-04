package es.uco.pw.practica1.cliente;

import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploDeleteAlquiler {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        // Aunque DELETE es estándar, mantener la factoría no hace daño y previene errores
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        
        String base = "http://localhost:8080/api/alquileres";

        // ID del alquiler FUTURO que quieres borrar
        int idAlquiler = 2; 

        System.out.println("\n==== DELETE: Cancelar Alquiler ====");
        System.out.println("Intentando borrar alquiler ID: " + idAlquiler);

        try {
            // El método delete de RestTemplate devuelve void, 
            // por lo que si no lanza excepción, es que fue bien (200 o 204).
            rest.delete(base + "/{id}", idAlquiler);
            
            System.out.println("✅ Éxito: El alquiler ha sido cancelado y eliminado.");

        } catch (HttpClientErrorException e) {
            // Aquí capturamos si devuelve 404 (No existe) o 409 (Ya iniciado)
            System.out.println("❌ Error (" + e.getStatusCode() + "): " + e.getResponseBodyAsString());
        } catch (Exception e) {
            System.out.println("❌ Error de conexión: " + e.getMessage());
        }
    }
}