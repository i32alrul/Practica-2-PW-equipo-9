package es.uco.pw.practica1.cliente;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploPatchAlquiler {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        String base = "http://localhost:8080/api/alquileres";
        int idAlquiler = 1;
        String dniSocio = "99999999Z";

        // Cabeceras para PATCH -> JSON vacío
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> emptyJson = new HttpEntity<>("{}", headers);

        // ============================
        System.out.println("\n==== PATCH 1: Vincular socio ====");
        try {
            Alquiler r = rest.exchange(
                    base + "/" + idAlquiler + "/vincular/" + dniSocio,
                    HttpMethod.PATCH,
                    emptyJson,
                    Alquiler.class
            ).getBody();
            System.out.println("✔️ Vinculado -> Precio: " + r.getPrecio() + " | Personas: " + r.getNumPersonas());
        } catch (HttpClientErrorException e) {
            System.out.println("❌ Error: " + e.getResponseBodyAsString());
        }

        // ============================
        System.out.println("\n==== PATCH 2: Desvincular socio ====");
        try {
            Alquiler r = rest.exchange(
                    base + "/" + idAlquiler + "/desvincular/" + dniSocio,
                    HttpMethod.PATCH,
                    emptyJson,
                    Alquiler.class
            ).getBody();
            System.out.println("✔️ Desvinculado -> Precio: " + r.getPrecio() + " | Personas: " + r.getNumPersonas());
        } catch (HttpClientErrorException e) {
            System.out.println("❌ Error: " + e.getResponseBodyAsString());
        }
    }
}
