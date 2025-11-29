package es.uco.pw.practica1.api;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.AlquilerRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path="/api/alquileres", produces="application/json")
public class AlquilerRestController {

    private final AlquilerRepository alquilerRepo;

    public AlquilerRestController(AlquilerRepository alquilerRepo) {
        this.alquilerRepo = alquilerRepo;
        this.alquilerRepo.setSQLQueriesFileName("db/sql.properties");
    }

    // ============================
    // GET /api/alquileres
    // ============================
    @GetMapping
    public ResponseEntity<List<Alquiler>> getAllAlquileres() {
        List<Alquiler> alquileres = alquilerRepo.obtenerAlquileres();
        return new ResponseEntity<>(alquileres, HttpStatus.OK);
    }

    // ============================
    // GET /api/alquileres/fin/{fechaFin}
    // ============================
    @GetMapping("/fin/{fechaFin}")
    public ResponseEntity<List<Alquiler>> getAlquileresByFechaFin(@PathVariable String fechaFin) {
        List<Alquiler> alquileres = alquilerRepo.obtenerAlquileresPorFechaFin(fechaFin);
        return new ResponseEntity<>(alquileres, HttpStatus.OK);
    }

    // ============================
    // GET /api/alquileres/{id}
    // ============================
    @GetMapping("/{id}")
    public ResponseEntity<Alquiler> getAlquilerById(@PathVariable int id) {
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler != null) {
            return new ResponseEntity<>(alquiler, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // ============================
    // GET embarcaciones disponibles
    // ============================
    @GetMapping("/disponibles/{fechaInicio}/{fechaFin}")
    public ResponseEntity<List<Embarcacion>> getAlquileresDisponibles(@PathVariable String fechaInicio,@PathVariable String fechaFin) {
        List<Embarcacion> embarcaciones = alquilerRepo.buscarDisponibles(fechaInicio, fechaFin);
        return new ResponseEntity<>(embarcaciones, HttpStatus.OK);
    }

    // ============================
    // POST crear alquiler
    // ============================
    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> createAlquiler(@RequestBody Alquiler nuevoAlquiler) {
        boolean exito = alquilerRepo.addAlquiler(nuevoAlquiler);
        if (!exito) {
            return new ResponseEntity<>("Error al crear el alquiler", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(nuevoAlquiler, HttpStatus.CREATED);
    }

    // =======================================================
    // PATCH 1: VINCULAR (Añadir socio, subir precio y plazas)
    // =======================================================
    @PatchMapping(path = "/{id}/vincular/{dni}", consumes = "application/json")
    public ResponseEntity<?> vincularSocio(@PathVariable int id, @PathVariable String dni) {

        // 1. Comprobar si existe el alquiler
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null) {
            return new ResponseEntity<>("El alquiler no existe", HttpStatus.NOT_FOUND);
        }

        // 2. Comprobar fecha (Solo alquileres futuros)
        if (alquiler.getFechaFin().isBefore(LocalDate.now())) {
            return new ResponseEntity<>("No se puede modificar un alquiler finalizado", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        // 3. Lógica de negocio: Actualizar valores
        // (+1 Persona, +20€ Precio)
        int nuevasPersonas = alquiler.getNumPersonas() + 1;
        double nuevoPrecio = alquiler.getPrecio() + 20.0;

        // 4. Guardar cambios en BD
        int filas = alquilerRepo.actualizarCosteYPlazas(id, nuevasPersonas, nuevoPrecio);

        if (filas == 0) {
            return new ResponseEntity<>("Error actualizando el alquiler en BD", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // 5. Actualizar objeto en memoria y devolverlo
        alquiler.setNumPersonas(nuevasPersonas);
        alquiler.setPrecio(nuevoPrecio);

        return new ResponseEntity<>(alquiler, HttpStatus.OK);
    }

    // =======================================================
    // PATCH 2: DESVINCULAR (Quitar socio, bajar precio y plazas)
    // =======================================================
    @PatchMapping(path = "/{id}/desvincular/{dni}", consumes = "application/json")
    public ResponseEntity<?> desvincularSocio(
            @PathVariable int id, 
            @PathVariable String dni) {

        // 1. Comprobar si existe
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);
        if (alquiler == null) {
            return new ResponseEntity<>("El alquiler no existe", HttpStatus.NOT_FOUND);
        }

        // 2. Comprobar fecha
        if (alquiler.getFechaFin().isBefore(LocalDate.now())) {
            return new ResponseEntity<>("El alquiler ya ha finalizado", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        // 3. Validar que NO sea el titular (dniSocio en la tabla Alquiler es el titular)
        if (dni.equals(alquiler.getDniSocio())) {
            return new ResponseEntity<>("No se puede desvincular al socio titular", HttpStatus.CONFLICT);
        }

        // 4. Validar que queden invitados para quitar
        if (alquiler.getNumPersonas() <= 1) {
            return new ResponseEntity<>("No hay socios adicionales para desvincular", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        // 5. Lógica de negocio: Restar valores
        int nuevasPersonas = alquiler.getNumPersonas() - 1;
        double nuevoPrecio = alquiler.getPrecio() - 20.0;
        
        // Evitar negativos por seguridad
        if (nuevoPrecio < 0) nuevoPrecio = 0;

        // 6. Guardar cambios en BD
        int filas = alquilerRepo.actualizarCosteYPlazas(id, nuevasPersonas, nuevoPrecio);

        if (filas == 0) {
            return new ResponseEntity<>("Error actualizando el alquiler en BD", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // 7. Devolver resultado
        alquiler.setNumPersonas(nuevasPersonas);
        alquiler.setPrecio(nuevoPrecio);

        return new ResponseEntity<>(alquiler, HttpStatus.OK);
    }

    // ============================
    // DELETE Cancelar alquiler
    // URL: /api/alquileres/{id}
    // ============================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelarAlquiler(@PathVariable int id) {

        // 1. Obtener el alquiler para verificar fechas
        Alquiler alquiler = alquilerRepo.obtenerAlquilerPorId(id);

        if (alquiler == null) {
            return new ResponseEntity<>("El alquiler no existe", HttpStatus.NOT_FOUND);
        }

        // 2. REGLA DE NEGOCIO: Solo se pueden cancelar alquileres que NO han empezado.
        // Si la fecha de inicio es Hoy o Anterior, ya se considera realizado/en curso.
        if (!alquiler.getFechaInicio().isAfter(java.time.LocalDate.now())) {
            return new ResponseEntity<>("No se puede cancelar un alquiler ya iniciado o finalizado", HttpStatus.CONFLICT);
        }

        // 3. Ejecutar borrado
        boolean eliminado = alquilerRepo.eliminarAlquiler(id);

        if (eliminado) {
            // Devolvemos 204 No Content (estándar para deletes exitosos) o un mensaje 200 OK
            return new ResponseEntity<>("Alquiler cancelado correctamente", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Error al eliminar el alquiler", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
