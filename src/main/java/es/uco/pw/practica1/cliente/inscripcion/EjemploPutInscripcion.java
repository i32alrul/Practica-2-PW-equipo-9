package es.uco.pw.practica1.cliente.inscripcion;

//import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EjemploPutInscripcion {

    public static void main(String[] args) {

        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        String base = "http://localhost:8080/api/inscripciones";

        System.out.println("\n==== PUT 1: Convertir a familiar ====");
        try {
            rest.put(base + "/{id}/convertir-familiar", null, 16); // ejemplo
            System.out.println("✔ Convertida correctamente");
        } catch (HttpClientErrorException e) {
            System.out.println("❌ " + e.getStatusCode() + ": " + e.getResponseBodyAsString());
        }
    }
}
