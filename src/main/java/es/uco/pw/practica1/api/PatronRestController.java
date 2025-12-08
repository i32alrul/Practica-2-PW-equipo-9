package es.uco.pw.practica1.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;
import es.uco.pw.practica1.model.repository.SocioRepository; // <--- Necesario ahora

@RestController
@RequestMapping(path="/api/patrones", produces="application/json")
public class PatronRestController {

    private final PatronRepository patronRepo;
    private final EmbarcacionRepository embarcacionRepo;
    private final SocioRepository socioRepo; // <--- Nuevo requisito

    public PatronRestController(PatronRepository patronRepo, 
                                EmbarcacionRepository embarcacionRepo,
                                SocioRepository socioRepo) {
        this.patronRepo = patronRepo;
        this.embarcacionRepo = embarcacionRepo;
        this.socioRepo = socioRepo;
        
        this.patronRepo.setSQLQueriesFileName("db/sql.properties");
    }

    // 1 GET /api/patrones
    @GetMapping
    public ResponseEntity<List<Patron>> getAllPatrones() {
        List<Patron> lista = patronRepo.obtenerPatrones();
        return new ResponseEntity<>(lista, HttpStatus.OK);
    }
    
    // 2 POST /api/patrones
    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> crearPatron(@RequestBody Patron nuevoPatron) {
        
        // 1. Validar formato DNI
        if (!esDniValido(nuevoPatron.getDni())) {
            return new ResponseEntity<>("El formato del DNI no es válido.", HttpStatus.BAD_REQUEST);
        }

        // 2. IMPORTANTE: Validar que el DNI ya existe como SOCIO (Restricción FK)
        Socio socio = socioRepo.obtenerSocioPorDni(nuevoPatron.getDni());
        if (socio == null) {
            return new ResponseEntity<>("Error: Para ser Patrón, primero debe estar registrado como Socio.", HttpStatus.CONFLICT);
        }

        // 3. Validar que no sea ya patrón
        Patron existente = patronRepo.obtenerPatronPorDni(nuevoPatron.getDni());
        if (existente != null) {
            return new ResponseEntity<>("Ya existe un patrón con el DNI " + nuevoPatron.getDni(), HttpStatus.CONFLICT);
        }

        // 4. Crear
        boolean exito = patronRepo.addPatron(nuevoPatron);
        
        if (exito) {
            return new ResponseEntity<>(nuevoPatron, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Error al crear el patrón en la base de datos.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 3 PATCH /api/patrones/{dni}
    @PatchMapping(path = "/{dni}", consumes = "application/json")
    public ResponseEntity<?> actualizarPatronParcial(@PathVariable String dni, @RequestBody Patron cambios) {

        Patron actual = patronRepo.obtenerPatronPorDni(dni);
        if (actual == null) {
            return new ResponseEntity<>("El patrón con DNI " + dni + " no existe.", HttpStatus.NOT_FOUND);
        }

        if (cambios.getNombre() != null) actual.setNombre(cambios.getNombre());
        if (cambios.getApellidos() != null) actual.setApellidos(cambios.getApellidos());
        if (cambios.getFechaNacimiento() != null) actual.setFechaNacimiento(cambios.getFechaNacimiento());
        if (cambios.getExpiracionTituloPatron() != null) actual.setExpiracionTituloPatron(cambios.getExpiracionTituloPatron());

        // Nota: Asegúrate de que 'actualizarPatron' existe en tu PatronRepository
        // Si no existe, avísame, pero asumiré que lo tienes.
        boolean exito = patronRepo.actualizarPatron(actual);

        return exito ? new ResponseEntity<>(actual, HttpStatus.OK)
                     : new ResponseEntity<>("Error al actualizar el patrón.", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // 4 DELETE /api/patrones/{dni}
    @DeleteMapping(path = "/{dni}")
    public ResponseEntity<?> eliminarPatron(@PathVariable String dni) {

        Patron patron = patronRepo.obtenerPatronPorDni(dni);
        if (patron == null) {
            return new ResponseEntity<>("El patrón no existe.", HttpStatus.NOT_FOUND);
        }

        // Verificar si tiene barcos asignados (Método añadido al repo en el paso 2)
        if (embarcacionRepo.tieneEmbarcacionesAsignadas(dni)) {
            return new ResponseEntity<>("No se puede eliminar: El patrón tiene embarcaciones asignadas.", HttpStatus.CONFLICT);
        }

        // Nota: Asegúrate de que 'eliminarPatron' existe en tu PatronRepository
        boolean exito = patronRepo.eliminarPatron(dni);

        if (exito) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>("Error al eliminar el patrón.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean esDniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-HJ-NP-TV-Z]")) return false;
        try {
            String numeroStr = dni.substring(0, 8);
            char letra = Character.toUpperCase(dni.charAt(8));
            int numero = Integer.parseInt(numeroStr);
            char[] letrasControl = {'T', 'R', 'W', 'A', 'G', 'M', 'Y', 'F', 'P', 'D', 'X', 'B', 'N', 'J', 'Z', 'S', 'Q', 'V', 'H', 'L', 'C', 'K', 'E'};
            return letra == letrasControl[numero % 23];
        } catch (Exception e) { return false; }
    }
}