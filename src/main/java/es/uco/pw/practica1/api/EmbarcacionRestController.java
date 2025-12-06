package es.uco.pw.practica1.api;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping(path="/api/embarcaciones", produces="application/json")
public class EmbarcacionRestController {
    private final EmbarcacionRepository embarcacionRepo;
    public EmbarcacionRestController(EmbarcacionRepository embarcacionRepo){

        this.embarcacionRepo = embarcacionRepo;

        this.embarcacionRepo.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping
    public ResponseEntity<List<Embarcacion>> getAllEmbarcaciones() {
        List<Embarcacion> embarcaciones = embarcacionRepo.obtenerEmbarcaciones();
        return new ResponseEntity<>(embarcaciones, HttpStatus.OK);
    }

    
}
