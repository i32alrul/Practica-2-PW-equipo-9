package es.uco.pw.practica1.cliente.embarcacion;

import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;

public class EjemploPatchEmbarcacion {

    public static void main(String[] args) {

        // Necesario para poder usar el método PATCH
        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        String baseURL = "http://localhost:8080/api/embarcaciones";

        // ========= EJEMPLO 1: PATCH válido - Actualizar nombre y plazas =========
        try {
            System.out.println("\n==== PATCH 1: Actualizar nombre y número de plazas ====");

<<<<<<< HEAD
            String matricula = "4567UYT"; // Matrícula de una embarcación existente
=======
            String matricula = "0987ERT"; // Matrícula de una embarcación existente
>>>>>>> 7ced6d61cf0bb77cfa075acf50a75b6037cf6af8

            // Creamos un objeto solo con los campos que queremos cambiar
            Embarcacion cambios = new Embarcacion();
            cambios.setNombre("El Fantasma del Niagara");
            cambios.setTipo(TipoBarco.KAYAK);
            cambios.setDimensiones(22);
            cambios.setNumPlazas(10);

            Embarcacion embarcacionActualizada = rest.patchForObject(
                    baseURL + "/{matricula}",
                    cambios,
                    Embarcacion.class,
                    matricula
            );

            System.out.println("Embarcación actualizada con éxito:");
            System.out.println(embarcacionActualizada);

        } catch (HttpClientErrorException e) {
            System.err.println("Error en PATCH 1: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 2: Asignar un patrón a la embarcación =========
        try {
            System.out.println("\n==== PATCH 2: Asignar un patrón ====");

<<<<<<< HEAD
            String matricula = "4567UYT"; // Misma matrícula
            String dniPatron = "14614836S"; // DNI de un patrón existente
=======
            String matricula = "0987ERT"; // Misma matrícula
            String dniPatron = "38449667S"; // DNI de un patrón existente
>>>>>>> 7ced6d61cf0bb77cfa075acf50a75b6037cf6af8

            Embarcacion cambios = new Embarcacion();
            cambios.setPatron(dniPatron);

            Embarcacion embarcacionActualizada = rest.patchForObject(
                    baseURL + "/{matricula}",
                    cambios,
                    Embarcacion.class,
                    matricula
            );

            System.out.println("Patrón asignado con éxito:");
            System.out.println(embarcacionActualizada);

        } catch (HttpClientErrorException e) {
            System.err.println("Error en PATCH 2: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 3: PATCH a embarcación que NO existe =========
        try {
            System.out.println("\n==== PATCH 3: Embarcación inexistente ====");

            String matricula = "0000-ABC"; // Matrícula que no existe

            Embarcacion cambios = new Embarcacion();
            cambios.setNombre("Barco Fantasma");

            rest.patchForObject(baseURL + "/{matricula}", cambios, Embarcacion.class, matricula);

        } catch (HttpClientErrorException e) {
            System.err.println(" Respuesta esperada. Error en PATCH 3: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }

        // ========= EJEMPLO 4: Desvincular un patrón de la embarcación =========
        try {
            System.out.println("\n==== PATCH 4: Desvincular un patrón ====");

<<<<<<< HEAD
            String matricula = "4567UYT"; // Matrícula de una embarcación con patrón
=======
            String matricula = "0987ERT"; // Matrícula de una embarcación con patrón
>>>>>>> 7ced6d61cf0bb77cfa075acf50a75b6037cf6af8

            // No se necesita cuerpo de petición, la acción está en la URL
            Embarcacion embarcacionActualizada = rest.patchForObject(
                    baseURL + "/{matricula}/patron",
                    null, // El cuerpo es nulo
                    Embarcacion.class,
                    matricula
            );

            System.out.println("Patrón desvinculado con éxito:");
            System.out.println(embarcacionActualizada);

        } catch (HttpClientErrorException e) {
            System.err.println("Error en PATCH 4: " + e.getStatusCode() + " -> " + e.getResponseBodyAsString());
        }
    }
}