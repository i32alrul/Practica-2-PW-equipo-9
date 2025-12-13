package es.uco.pw.practica1.cliente.socio;

import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.socio.Socio;

//import java.time.LocalDate;

/**
 * Cliente de ejemplo para demostrar cómo modificar un socio existente
 * utilizando peticiones PATCH a través de la API REST.
 * <p>
 * Este cliente realiza las siguientes acciones de ejemplo:
 * <ol>
 *     <li>Actualiza la dirección de un socio.</li>
 *     <li>Actualiza el nombre y los apellidos del mismo socio.</li>
 *     <li>Intenta actualizar un socio que no existe.</li>
 * </ol>
 * </p>
 */
public class EjemploPatchSocio {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        String baseURL = "http://localhost:8080/api/socios";

        // ========= EJEMPLO 1: PATCH válido =========
        try {
            System.out.println("==== PATCH 1: Actualizar dirección ====");

            String dni = "99661192F"; // DNI existente en tu BD

            Socio cambios = new Socio();
            cambios.setDireccion("Calle Nueva Actualizada 123");

            Socio socioActualizado = rest.patchForObject(
                    baseURL + "/{dni}",
                    cambios,
                    Socio.class,
                    dni
            );

            System.out.println("Socio actualizado:");
            System.out.println(socioActualizado);

        } catch (RestClientException e) {
            System.out.println("❌ Error PATCH 1: " + e.getMessage());
        }


        // ========= EJEMPLO 2: PATCH con varios campos =========
        try {
            System.out.println("==== PATCH 2: Actualizar nombre + apellidos ====");

            String dni = "99661192F";

            Socio cambios = new Socio();
            cambios.setNombre("Alvaro Modificado");
            cambios.setApellidos("López Actualizado");

            Socio socioActualizado = rest.patchForObject(
                    baseURL + "/{dni}",
                    cambios,
                    Socio.class,
                    dni
            );

            System.out.println(socioActualizado);

        } catch (RestClientException e) {
            System.out.println("❌ Error PATCH 2: " + e.getMessage());
        }


        // ========= EJEMPLO 3: PATCH a socio que NO existe =========
        try {
            System.out.println("==== PATCH 3: Socio inexistente ====");

            String dni = "00000000X";

            Socio cambios = new Socio();
            cambios.setDireccion("Nueva dirección");

            rest.patchForObject(
                    baseURL + "/{dni}",
                    cambios,
                    Socio.class,
                    dni
            );

        } catch (RestClientException e) {
            System.out.println("❌ Error PATCH 3:");
            System.out.println(e.getMessage());
        }
    }
}
