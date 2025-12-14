package es.uco.pw.practica1.cliente.socio;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.socio.Socio;

/**
 * Cliente de ejemplo para demostrar cómo crear un nuevo socio
 * a través de una petición POST a la API REST.
 */
public class EjemploPostSocio {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080";

        // Creamos un socio de ejemplo
        Socio nuevo = new Socio(
            "40579204M",
            "Mario",
            "Perez Perea",
            "Calle Machaquito 3",
            LocalDate.of(2003, 9, 5),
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
        System.out.println("\n[OK] SOCIO CREADO CORRECTAMENTE (HTTP " + respuesta.getStatusCode() + ")");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
