package es.uco.pw.practica1.cliente;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays; // Import necesario
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;

public class EjemploPostAlquiler {
    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        String baseURL = "http://localhost:8080";
        
        LocalDate fechaInicio = LocalDate.of(2025, 12, 20);
        LocalDate fechaFin = LocalDate.of(2025, 12, 30);
        
        String fechaInicioStr = fechaInicio.toString();
        String fechaFinStr = fechaFin.toString();
        
        String matriculaDisponible = null;

        // 1. PRIMER PASO: Buscar disponibilidad
        try {
            String disponibilidadURL = baseURL + "/api/alquileres/disponibles/" + fechaInicioStr + "/" + fechaFinStr;
            
            ResponseEntity<Embarcacion[]> respuesta = rest.getForEntity(disponibilidadURL, Embarcacion[].class);

            List<Embarcacion> disponibles = Arrays.asList(respuesta.getBody());
            
            if (disponibles != null && !disponibles.isEmpty()) {
                Embarcacion embarcacionSeleccionada = disponibles.get(0);
                matriculaDisponible = embarcacionSeleccionada.getMatricula();

                System.out.println("✅ Embarcación disponible encontrada: Matrícula " + matriculaDisponible);
                
            } else {
                System.out.println("❌ No se encontraron Embarcaciones disponibles en ese rango de fechas.");
                return;
            }

        } catch (Exception e) {
            System.err.println("⚠️ Error en la consulta GET de disponibilidad:");
            System.err.println(e.getMessage());
            return;
        }

        // 2. SEGUNDO PASO: Crear el alquiler (POST)
        if (matriculaDisponible != null) {
            System.out.println("Creando alquiler para la embarcación: " + matriculaDisponible);
            
            // === NUEVO: Crear la lista de pasajeros ===
            // IMPORTANTE: Asegúrate de que estos DNIs existen en tu tabla 'socio'
            // Si no existen, el servidor devolverá un error.
            List<String> misPasajeros = new ArrayList<>();
            misPasajeros.add("12345678A"); // Ejemplo pasajero 1
            misPasajeros.add("87654321B"); // Ejemplo pasajero 2
            
            // Creamos el objeto Alquiler pasando la lista en lugar del número entero
            Alquiler nuevoAlquiler = new Alquiler();
            nuevoAlquiler.setTitular("Carlos Jurado");
            nuevoAlquiler.setDniSocio("24976016V"); // El titular debe ser socio
            nuevoAlquiler.setMatriculaEmbarcacion(matriculaDisponible);
            nuevoAlquiler.setFechaInicio(fechaInicio);
            nuevoAlquiler.setFechaFin(fechaFin);
            nuevoAlquiler.setDnisPasajeros(misPasajeros); // <--- AQUI ESTA EL CAMBIO
            nuevoAlquiler.calcularPrecio();

            try{
                ResponseEntity<Alquiler> respuestaPost = rest.postForEntity(
                    baseURL + "/api/alquileres",
                    nuevoAlquiler,
                    Alquiler.class
                );

                System.out.println("✅ Alquiler creado con éxito.");
                System.out.println("HTTP: " + respuestaPost.getStatusCode());
                System.out.println("Respuesta del servidor:");
                System.out.println(respuestaPost.getBody());
                
            } catch (Exception e) {
                System.err.println("❌ Error realizando POST de Alquiler:");
                // Imprimir el error completo para ver si falla por validación de DNIs
                e.printStackTrace(); 
            }
        }
    }
}