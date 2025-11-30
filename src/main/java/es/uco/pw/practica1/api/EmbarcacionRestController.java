package es.uco.pw.practica1.api;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping(path="/api/embarcaciones", produces="application/json")
public class EmbarcacionRestController {
    private final EmbarcacionRepository embarcacionRepo;
    public EmbarcacionRestController(EmbarcacionRepository embarcacionRepo){

        this.embarcacionRepo = embarcacionRepo;

        this.embarcacionRepo.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping
    public ResponseEntity<List<Embarcacion>> getEmbarcaciones(@RequestParam(required = false) String tipo) {
        List<Embarcacion> embarcaciones;

        if (tipo != null && !tipo.isEmpty()) {
            // Asumo que existe un método en el repositorio para buscar por tipo
            embarcaciones = embarcacionRepo.buscarPorTipo(tipo);
        } else {
            embarcaciones = embarcacionRepo.obtenerEmbarcaciones();
        }

        return new ResponseEntity<>(embarcaciones, HttpStatus.OK);
    }

    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> crearEmbarcacion(@RequestBody Embarcacion nuevaEmbarcacion) {
        // Asumo que existe un método en el repositorio para buscar por matrícula
        Embarcacion existente = embarcacionRepo.obtenerEmbarcacionPorMatricula(nuevaEmbarcacion.getMatricula());
        if (existente != null) {
            return new ResponseEntity<>("Ya existe una embarcación con la matrícula " + nuevaEmbarcacion.getMatricula(), HttpStatus.CONFLICT);
        }

        // Nos aseguramos de que no se asocie un patrón si no se especifica
        if (nuevaEmbarcacion.getPatron() == null) {
            nuevaEmbarcacion.setPatron(""); // O null, dependiendo de cómo lo gestione la BD
        }

        // Añadimos la nueva embarcación a la base de datos
        boolean exito = embarcacionRepo.addEmbarcacion(nuevaEmbarcacion);

        if (exito) {
            return new ResponseEntity<>(nuevaEmbarcacion, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Error al crear la embarcación", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
}
