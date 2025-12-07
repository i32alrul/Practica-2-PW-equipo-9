package es.uco.pw.practica1.cliente.alquiler;
/*package es.uco.pw.practica1.cliente;

import java.time.LocalDate;
import java.util.List;
import java.util.Arrays;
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

        try {
            String disponibilidadURL = baseURL + "/api/alquileres/disponibles/" + fechaInicioStr + "/" + fechaFinStr;
            
            ResponseEntity<Embarcacion[]> respuesta = rest.getForEntity(disponibilidadURL, Embarcacion[].class);

            List<Embarcacion> disponibles = Arrays.asList(respuesta.getBody());
            
            if (disponibles != null && !disponibles.isEmpty()) {
                Embarcacion embarcacionSeleccionada = disponibles.get(0);
                matriculaDisponible = embarcacionSeleccionada.getMatricula();

                System.out.println("Embarcación disponible encontrada: Matrícula " + matriculaDisponible);
                
            } else {
                System.out.println("No se encontraron Embarcacion disponibles en ese rango de fechas.");
                return;
            }

        } catch (Exception e) {
            System.err.println("Error en la consulta GET de disponibilidad:");
            System.err.println(e.getMessage());
            return;
        }

        if (matriculaDisponible != null) {
            System.out.println("Creando alquiler para la embarcación: " + matriculaDisponible);
            
            Alquiler nuevoAlquiler = new Alquiler(
                "Carlos Jurado",
                "24976016V",
                matriculaDisponible,
                fechaInicio,
                fechaFin,
                3
            );

            try{
                ResponseEntity<Alquiler> respuestaPost = rest.postForEntity(
                    baseURL + "/api/alquileres",
                    nuevoAlquiler,
                    Alquiler.class
                );

                System.out.println("Alquiler creado con éxito.");
                System.out.println("HTTP: " + respuestaPost.getStatusCode());
                System.out.println("Respuesta:");
                System.out.println(respuestaPost.getBody());
                
            } catch (Exception e) {
                System.err.println("Error realizando POST de Alquiler:");
                System.err.println(e.getMessage());
            }
        }
    }
}*/