package es.uco.pw.practica1.cliente.alquiler;

import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;

public class EjemploPatchAlquiler {

    public static void main(String[] args) {
        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        String baseURL = "http://localhost:8080/api/alquileres";

        // DATOS DE PRUEBA
        int idAlquiler = 14; 
        String dniPasajero = "96327943X"; 

        System.out.println("=== TEST PATCH ===");

        // 0. ESTADO INICIAL
        mostrarEstadoActual(rest, baseURL, idAlquiler, "Estado Inicial");

        //PATCH VINCULAR UN NUEVO SOCIO COMO PASAJERO AL ALQUILER
        // 1. AÑADIR PASAJERO
        System.out.println("\n>>> PATCH 1: Añadiendo pasajero: " + dniPasajero);
        realizarPatch(rest, baseURL + "/" + idAlquiler + "/add/" + dniPasajero);
        
        mostrarEstadoActual(rest, baseURL, idAlquiler, "Después de añadir");

        //PATCH DESVINCULAR UN NUEVO SOCIO COMO PASAJERO AL ALQUILER

        // 2. ELIMINAR PASAJERO
        System.out.println("\n>>> PATCH 2: Eliminando pasajero: " + dniPasajero);
        realizarPatch(rest, baseURL + "/" + idAlquiler + "/remove/" + dniPasajero);
        
        mostrarEstadoActual(rest, baseURL, idAlquiler, "Después de eliminar");
    }

    private static void realizarPatch(RestTemplate rest, String url) {
        try {
            ResponseEntity<String> respuesta = rest.exchange(
                url, HttpMethod.PATCH, null, String.class
            );
            System.out.println("Resultado: " + respuesta.getBody());

        } catch (HttpClientErrorException e) {
            System.out.println("Error HTTP " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }

    private static void mostrarEstadoActual(RestTemplate rest, String base, int id, String momento) {
        try {
            // 1. Recuperamos el alquiler
            String urlAlquiler = base + "/" + id;
            Alquiler a = rest.getForObject(urlAlquiler, Alquiler.class);
            
            if (a != null) {
                // 2. Recuperamos la capacidad del barco usando el nuevo endpoint
                // URL: /api/alquileres/capacidad/{matricula}
                String urlCapacidad = base + "/capacidad/" + a.getMatriculaEmbarcacion();
                Integer capacidadMaxima = rest.getForObject(urlCapacidad, Integer.class);

                // 3. Calculamos ocupación
                // Ocupados = 1 (Socio Titular) + Nº Pasajeros en la lista
                int numPasajerosLista = (a.getPasajeros() != null) ? a.getPasajeros().size() : 0;
                int totalOcupados = 1 + numPasajerosLista;
                
                int disponibles = capacidadMaxima - totalOcupados;

                // 4. Imprimimos
                System.out.println("--- " + momento + " ---");
                System.out.println("ID: " + a.getId());
                System.out.println("Barco: " + a.getMatriculaEmbarcacion() + " (Capacidad: " + capacidadMaxima + ")");
                System.out.println("Ocupados: " + totalOcupados + " (1 Titular + " + numPasajerosLista + " Pasajeros)");
                
                System.out.println(">> HUECOS DISPONIBLES: " + disponibles);
            }
        } catch (Exception e) {
            System.out.println("No se pudo leer el alquiler o la capacidad: " + e.getMessage());
        }
    }
}