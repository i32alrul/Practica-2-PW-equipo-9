package es.uco.pw.practica1.cliente.embarcacion;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;

/**
 * Cliente de ejemplo para demostrar cómo crear una nueva embarcación
 * a través de una petición POST a la API REST.
 */
public class EjemploPostEmbarcacion {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080/api/embarcaciones";

        // 1. Creamos una nueva embarcación sin patrón asignado
        Embarcacion nuevaEmbarcacion = new Embarcacion();
        nuevaEmbarcacion.setMatricula("9876-XYZ"); // Matrícula única
        nuevaEmbarcacion.setNombre("La Perla Negra");
        nuevaEmbarcacion.setTipo(TipoBarco.VELERO);
        nuevaEmbarcacion.setDimensiones(12);
        nuevaEmbarcacion.setNumPlazas(8);
        nuevaEmbarcacion.setPatron(""); // No se asigna patrón

        System.out.println("Intentando crear la embarcación: " + nuevaEmbarcacion.getMatricula());

        try {
            // 2. Realizamos la petición POST
            ResponseEntity<Embarcacion> respuesta = rest.postForEntity(
                    baseURL,
                    nuevaEmbarcacion,
                    Embarcacion.class
            );

            System.out.println("Embarcación creada con éxito.");
            System.out.println("Código HTTP: " + respuesta.getStatusCode());
            System.out.println("Respuesta:");
            System.out.println(respuesta.getBody());

        } catch (HttpClientErrorException e) {
            System.err.println("Error al crear la embarcación:");
            System.err.println("Código HTTP: " + e.getStatusCode());
            System.err.println("Respuesta del servidor: " + e.getResponseBodyAsString());
        }
    }
}