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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;


@RestController
@RequestMapping(path="/api/embarcaciones", produces="application/json")
public class EmbarcacionRestController {
    private final EmbarcacionRepository embarcacionRepo;
    private final PatronRepository patronRepo;
    public EmbarcacionRestController(EmbarcacionRepository embarcacionRepo, PatronRepository patronRepo){
        this.patronRepo = patronRepo;

        this.embarcacionRepo = embarcacionRepo;

        this.embarcacionRepo.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping
    public ResponseEntity<List<Embarcacion>> getEmbarcaciones(@RequestParam(required = false) String tipo) {
        List<Embarcacion> embarcaciones;

        if (tipo != null && !tipo.trim().isEmpty()) {
            // Este método busca todas las embarcaciones de un tipo, no solo las disponibles.
            embarcaciones = embarcacionRepo.buscarPorTipo(tipo.trim());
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

        // Añadimos la nueva embarcación a la base de datos
        boolean exito = embarcacionRepo.addEmbarcacion(nuevaEmbarcacion);

        if (exito) {
            return new ResponseEntity<>(nuevaEmbarcacion, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Error al crear la embarcación", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ============================
    // PATCH /api/embarcaciones/{matricula}
    // ============================
    @PatchMapping(path = "/{matricula}", consumes = "application/json")
    public ResponseEntity<?> actualizarEmbarcacionParcial(
            @PathVariable String matricula,
            @RequestBody Embarcacion cambios) {

        // 1. Comprobar si existe la embarcación
        Embarcacion actual = embarcacionRepo.obtenerEmbarcacionPorMatricula(matricula);
        if (actual == null) {
            return new ResponseEntity<>("La embarcación con matrícula " + matricula + " no existe", HttpStatus.NOT_FOUND);
        }

        // 2. Actualizar SOLO los campos no nulos del objeto 'cambios'
        if (cambios.getNombre() != null && !cambios.getNombre().trim().isEmpty()) {
            actual.setNombre(cambios.getNombre());
        }
        if (cambios.getTipo() != null && cambios.getTipo() != TipoBarco.NONE) {
            actual.setTipo(cambios.getTipo());
        }
        actual.setDimensiones(cambios.getDimensiones() > 0 ? cambios.getDimensiones() : actual.getDimensiones());
        actual.setNumPlazas(cambios.getNumPlazas() > 0 ? cambios.getNumPlazas() : actual.getNumPlazas());
        if (cambios.getPatron() != null) { // Puede ser una cadena vacía para desasignar
            actual.setPatron(cambios.getPatron());
        }

        // 3. Guardar los cambios en la base de datos
        boolean exito = embarcacionRepo.actualizarEmbarcacion(actual); // Asumiendo que este método existe en el repositorio

        if (exito) {
            return new ResponseEntity<>(actual, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Error al actualizar la embarcación", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ============================
    // PATCH /api/embarcaciones/{matricula}/patron/{dniPatron}
    // ============================
    @PatchMapping(path = "/{matricula}/patron/{dniPatron}")
    public ResponseEntity<?> vincularPatron(
            @PathVariable String matricula,
            @PathVariable String dniPatron) {

        // 1. Comprobar si existe la embarcación
        Embarcacion actual = embarcacionRepo.obtenerEmbarcacionPorMatricula(matricula);
        if (actual == null) {
            return new ResponseEntity<>("La embarcación con matrícula " + matricula + " no existe.", HttpStatus.NOT_FOUND);
        }

        // 2. Comprobar si existe el patrón
        if (!patronRepo.existePatron(dniPatron)) {
            return new ResponseEntity<>("El patrón con DNI " + dniPatron + " no existe.", HttpStatus.NOT_FOUND);
        }

        // 3. Asignar el patrón y guardar
        actual.setPatron(dniPatron);
        boolean exito = embarcacionRepo.actualizarEmbarcacion(actual);

        return exito ? new ResponseEntity<>(actual, HttpStatus.OK)
                     : new ResponseEntity<>("Error al vincular el patrón.", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // ============================
    // PATCH /api/embarcaciones/{matricula}/patron
    // ============================
    @PatchMapping(path = "/{matricula}/patron")
    public ResponseEntity<?> desvincularPatron(@PathVariable String matricula) {

        // 1. Comprobar si existe la embarcación
        Embarcacion actual = embarcacionRepo.obtenerEmbarcacionPorMatricula(matricula);
        if (actual == null) {
            return new ResponseEntity<>("La embarcación con matrícula " + matricula + " no existe.", HttpStatus.NOT_FOUND);
        }

        // 2. Desvincular el patrón (estableciéndolo a una cadena vacía o null)
        actual.setPatron(""); // O null, dependiendo de la lógica de tu dominio

        // 3. Guardar los cambios
        boolean exito = embarcacionRepo.actualizarEmbarcacion(actual);

        return exito ? new ResponseEntity<>(actual, HttpStatus.OK)
                     : new ResponseEntity<>("Error al desvincular el patrón.", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // ============================
    // DELETE /api/embarcaciones/{matricula}
    // ============================
    @DeleteMapping(path = "/{matricula}")
    public ResponseEntity<?> eliminarEmbarcacion(@PathVariable String matricula) {

        // 1. Comprobar si existe la embarcación
        Embarcacion embarcacion = embarcacionRepo.obtenerEmbarcacionPorMatricula(matricula);
        if (embarcacion == null) {
            return new ResponseEntity<>("La embarcación con matrícula " + matricula + " no existe.", HttpStatus.NOT_FOUND);
        }

        // 2. Comprobar si tiene alquileres o reservas activas/futuras
        if (embarcacionRepo.estaAlquilada(matricula)) {
            return new ResponseEntity<>("La embarcación con matrícula " + matricula + " está actualmente alquilada y no puede ser eliminada.", HttpStatus.CONFLICT);
        }
        if (embarcacionRepo.tieneReservas(matricula)) {
            return new ResponseEntity<>("La embarcación con matrícula " + matricula + " tiene reservas pendientes y no puede ser eliminada.", HttpStatus.CONFLICT);
        }

        // 3. Si no tiene alquileres ni reservas, proceder con la eliminación
        boolean exito = embarcacionRepo.eliminarEmbarcacion(matricula);

        if (exito) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content para eliminación exitosa
        } else {
            return new ResponseEntity<>("Error al eliminar la embarcación.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
