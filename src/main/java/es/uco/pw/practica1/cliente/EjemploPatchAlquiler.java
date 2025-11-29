package es.uco.pw.practica1.cliente;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploPatchAlquiler {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        String base = "http://localhost:8080/api/alquileres";

        // Definimos las variables UNA sola vez al principio
        int idAlquiler = 1; 
        String dniSocio = "99999999Z"; // DNI del socio a vincular/desvincular

        System.out.println("\n==== PATCH 1: Vincular socio ====");
        try {
            Alquiler r = rest.patchForObject(
                base + "/{id}/vincular/{dni}",
                null,
                Alquiler.class,
                idAlquiler, 
                dniSocio
            );
            System.out.println("✅ Vinculado -> Precio: " + r.getPrecio() + " | Personas: " + r.getNumPersonas());
        } catch (HttpClientErrorException e) {
            System.out.println("❌ Error: " + e.getResponseBodyAsString());
        }
        
        System.out.println("\n==== PATCH 2: Desvincular socio ====");
        try {
            // Reutilizamos las variables definidas arriba (sin volver a declarar int idAlquiler)
            Alquiler r = rest.patchForObject(
                base + "/{id}/desvincular/{dni}",
                null, 
                Alquiler.class,
                idAlquiler, 
                dniSocio
            );
            System.out.println("✅ Desvinculado -> Precio: " + r.getPrecio() + " | Personas: " + r.getNumPersonas());

        } catch (HttpClientErrorException e) {
            System.out.println("❌ Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        }
    }
}