package es.uco.pw.practica1.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;


@RestController
@RequestMapping(path="/api/patrones", produces="application/json")
public class PatronRestController {
    private final PatronRepository patronRepo;
    private final EmbarcacionRepository embarcacionRepo;

    public PatronRestController(PatronRepository patronRepo, EmbarcacionRepository embarcacionRepo) {
        this.embarcacionRepo = embarcacionRepo;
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
        // 1. Validar que el DNI es real
        if (!esDniValido(nuevoPatron.getDni())) {
            return new ResponseEntity<>("El formato del DNI no es válido.", HttpStatus.BAD_REQUEST);
        }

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

    // ============================
    // PATCH /api/patrones/{dni}
    // ============================
    @PatchMapping(path = "/{dni}", consumes = "application/json")
    public ResponseEntity<?> actualizarPatronParcial(
            @PathVariable String dni,
            @RequestBody Patron cambios) {

        // 1. Comprobar si existe el patrón
        Patron actual = patronRepo.obtenerPatronPorDni(dni);
        if (actual == null) {
            return new ResponseEntity<>("El patrón con DNI " + dni + " no existe.", HttpStatus.NOT_FOUND);
        }

        // 2. Actualizar SOLO los campos no nulos del objeto 'cambios'
        if (cambios.getNombre() != null) {
            actual.setNombre(cambios.getNombre());
        }
        if (cambios.getApellidos() != null) {
            actual.setApellidos(cambios.getApellidos());
        }
        if (cambios.getFechanacimiento() != null) {
            actual.setFechanacimiento(cambios.getFechanacimiento());
        }
        if (cambios.getExpiracionTituloPatron() != null) {
            actual.setExpiracionTituloPatron(cambios.getExpiracionTituloPatron());
        }

        // 3. Guardar los cambios en la base de datos
        boolean exito = patronRepo.actualizarPatron(actual);

        return exito ? new ResponseEntity<>(actual, HttpStatus.OK)
                     : new ResponseEntity<>("Error al actualizar el patrón.", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // ============================
    // DELETE /api/patrones/{dni}
    // ============================
    @DeleteMapping(path = "/{dni}")
    public ResponseEntity<?> eliminarPatron(@PathVariable String dni) {

        // 1. Comprobar si el patrón existe
        Patron patron = patronRepo.obtenerPatronPorDni(dni);
        if (patron == null) {
            return new ResponseEntity<>("El patrón con DNI " + dni + " no existe.", HttpStatus.NOT_FOUND);
        }

        // 2. Comprobar si está vinculado a alguna embarcación
        if (embarcacionRepo.tieneEmbarcacionesAsignadas(dni)) {
            return new ResponseEntity<>("El patrón con DNI " + dni + " está asignado a una o más embarcaciones y no puede ser eliminado.", HttpStatus.CONFLICT);
        }

        // 3. Si no está vinculado, proceder con la eliminación
        boolean exito = patronRepo.eliminarPatron(dni);

        if (exito) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content para eliminación exitosa
        } else {
            return new ResponseEntity<>("Error al eliminar el patrón.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean esDniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-HJ-NP-TV-Z]")) {
            return false;
        }

        String numeroStr = dni.substring(0, 8);
        char letra = Character.toUpperCase(dni.charAt(8));

        int numero;
        try {
            numero = Integer.parseInt(numeroStr);
        } catch (NumberFormatException e) {
            return false; // No debería ocurrir por el regex, pero es una salvaguarda.
        }

        char[] letrasControl = {'T', 'R', 'W', 'A', 'G', 'M', 'Y', 'F', 'P', 'D', 'X', 'B', 'N', 'J', 'Z', 'S', 'Q', 'V', 'H', 'L', 'C', 'K', 'E'};
        int resto = numero % 23;

        return letra == letrasControl[resto];
    }
}
