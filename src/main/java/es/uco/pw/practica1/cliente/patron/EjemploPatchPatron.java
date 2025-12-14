package es.uco.pw.practica1.cliente.patron;

import java.time.LocalDate;

import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.patron.Patron;

/**
 * Cliente de ejemplo para demostrar cómo modificar un patrón existente
 * utilizando peticiones PATCH a través de la API REST.
 * <p>
 * Este cliente realiza las siguientes acciones de ejemplo:
 * <ol>
 *     <li>Actualiza los apellidos y la fecha de expiración de un patrón existente.</li>
 *     <li>Intenta actualizar un patrón que no existe.</li>
 *     <li>Intenta realizar una petición con un DNI con formato inválido.</li>
 * </ol>
 * </p>
 */
public class EjemploPatchPatron {

    /**
     * Método principal que ejecuta el cliente de ejemplo.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {

        // Necesario para poder usar el método PATCH
        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        String baseURL = "http://localhost:8080/api/patrones";

        // ========= EJEMPLO 1: PATCH válido - Actualizar apellidos y fecha de expiración =========
        try {
            System.out.println("\n==== PATCH 1: Actualizar apellidos y expiración del título ====");

            String dni = "15549751A"; // DNI de un patrón existente

            // Creamos un objeto solo con los campos que queremos cambiar
            Patron cambios = new Patron();
            cambios.setNombre("Juan");
            cambios.setApellidos("Cabeza Marques");
            cambios.setFechaNacimiento(LocalDate.of(2000,2,22));
            cambios.setExpiracionTituloPatron(LocalDate.of(2033, 10, 31));

            Patron patronActualizado = rest.patchForObject(
                    baseURL + "/{dni}",
                    cambios,
                    Patron.class,
                    dni
            );

            System.out.println("Patrón actualizado con éxito:");
            System.out.println(patronActualizado);

        } catch (HttpClientErrorException e) {
            System.err.println("Error en PATCH 1: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 2: PATCH a un patrón que NO existe =========
        try {
            System.out.println("\n==== PATCH 2: Patrón inexistente ====");

            String dni = "00000000X"; // DNI que no existe

            Patron cambios = new Patron();
            cambios.setNombre("Usuario Fantasma");

            rest.patchForObject(baseURL + "/{dni}", cambios, Patron.class, dni);

        } catch (HttpClientErrorException e) {
            System.err.println("Respuesta esperada. Error en PATCH 2: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 3: PATCH con DNI inválido en la URL =========
        try {
            System.out.println("\n==== PATCH 3: DNI con formato inválido en URL ====");

            String dni = "12345"; // DNI inválido

            rest.patchForObject(baseURL + "/{dni}", new Patron(), Patron.class, dni);

        } catch (HttpClientErrorException e) {
            System.err.println("Respuesta esperada. Error en PATCH 3: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }
    }
}