package es.uco.pw.practica1.cliente.socio;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.socio.Socio;

public class EjemploPostSocio {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080";

        // Creamos un socio de ejemplo
        Socio nuevo = new Socio(
            "42024608C",
            "Marcos",
            "Prieto Ruiz",
            "Calle Azul 2",
            LocalDate.of(2005, 4, 5),
            LocalDate.now(),
            0
        );


        try {
            // POST -> Crear socio
            ResponseEntity<Socio> respuesta = rest.postForEntity(
                    baseURL + "/api/socios",
                    nuevo,
                    Socio.class
            );

            System.out.println("Código HTTP: " + respuesta.getStatusCode());
            System.out.println("Cuerpo:");
            System.out.println(respuesta.getBody());

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

