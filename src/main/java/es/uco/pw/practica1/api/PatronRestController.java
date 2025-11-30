package es.uco.pw.practica1.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.PatronRepository;

import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping(path="/api/patrones", produces="application/json")
public class PatronRestController {
    private final PatronRepository patronRepo;

    public PatronRestController(PatronRepository patronRepo) {
        this.patronRepo = patronRepo;
        this.patronRepo.setSQLQueriesFileName("db/sql.properties");
    }

    // 1 GET /api/patron

    @GetMapping
    public ResponseEntity<List<Patron>> getAllPatrones() 
    {
        List<Patron> lista = patronRepo.obtenerPatrones();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }
    
    // POST /api/patron
    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> crearPatron(@RequestBody Patron nuevoPatron) {
        Patron existente = patronRepo.obtenerPatronPorDni(nuevoPatron.getDni());
        if (existente != null) {
            return new ResponseEntity<>("Ya existe un patrón con el DNI " + nuevoPatron.getDni(), HttpStatus.CONFLICT);
        }

        // Añadimos el nuevo patrón a la base de datos
        boolean exito = patronRepo.addPatron(nuevoPatron);
        if (exito) {
            return new ResponseEntity<>(nuevoPatron, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Error al crear el patrón", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
