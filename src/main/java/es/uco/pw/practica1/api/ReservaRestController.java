package es.uco.pw.practica1.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.repository.ReservaRepository;
//import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;

/**
 * Controlador REST para gestionar las operaciones de las reservas.
 * Proporciona endpoints para obtener, crear, modificar y cancelar reservas,
 * aplicando las reglas de negocio correspondientes.
 */
@RestController
@RequestMapping("/api/reservas")
public class ReservaRestController {

    /** Repositorio para la gestión de datos de reservas. */
    @Autowired
    private ReservaRepository reservaRepository;

    /** Repositorio para la gestión de datos de embarcaciones. */
    @Autowired
    private es.uco.pw.practica1.model.repository.EmbarcacionRepository embarcacionRepository;

    /**
     * Obtiene la lista completa de todas las reservas.
     *
     * @return Una ResponseEntity con la lista de reservas, o 204 (No Content) si está vacía.
     */
    @GetMapping
    public ResponseEntity<List<Reserva>> listarReservas() {
        List<Reserva> reservas = reservaRepository.obtenerReservas();
        if (reservas == null || reservas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(reservas);
    }

    /**
     * Obtiene una reserva específica por su ID.
     *
     * @param id El ID de la reserva a buscar.
     * @return Una ResponseEntity con la reserva encontrada y estado 200 (OK), o 404 (Not Found) si no existe.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Reserva> obtenerReservaPorId(@PathVariable int id) {
        Reserva reserva = reservaRepository.obtenerReserva(id);
        if (reserva != null) {
            return ResponseEntity.ok(reserva);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

/**
     * Obtiene la lista de reservas futuras a partir de una fecha dada.
     *
     * @param fecha La fecha de referencia en formato "YYYY-MM-DD".
     * @return Una ResponseEntity con la lista de reservas futuras, o 204 (No Content) si no hay.
     */
    @GetMapping("/futuras")
    public ResponseEntity<List<Reserva>> listarReservasFuturas(
            // CORRECCIÓN AQUÍ: Cambiamos "fechaReserva" por "fecha"
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        
        List<Reserva> reservas = reservaRepository.obtenerReservasFuturas(fecha);
        
        if (reservas == null || reservas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(reservas);
    }
    /**
     * Cancela (elimina) una reserva.
     * <p>
     * Solo se pueden cancelar reservas cuya fecha sea posterior al día siguiente de hoy.
     * </p>
     * @param id El ID de la reserva a cancelar.
     * @return Una ResponseEntity con estado 204 (No Content) si se cancela, o un error si no se encuentra o no cumple la condición.
     */
    @org.springframework.web.bind.annotation.DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarReserva(@org.springframework.web.bind.annotation.PathVariable int id) {
        
        // 1. Buscamos la reserva para comprobar su fecha
        Reserva reserva = reservaRepository.obtenerReserva(id);
        
        if (reserva == null) {
            return ResponseEntity.notFound().build();
        }

        // 2. Comprobamos si la actividad ya se ha realizado (es pasada o es hoy)
        // Si la fecha es anterior a mañana (es decir, es hoy o antes), no se puede cancelar.
        if (reserva.getFechaReserva().isBefore(java.time.LocalDate.now().plusDays(1))) {
            // Devolvemos 409 Conflict indicando que no se puede borrar algo ya pasado
            return ResponseEntity.status(org.springframework.http.HttpStatus.CONFLICT).build();
        }

        // 3. Eliminamos la reserva
        boolean eliminado = reservaRepository.eliminarReserva(id);

        if (eliminado) {
            return ResponseEntity.noContent().build(); // 204 No Content (Éxito)
        } else {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Crea una nueva reserva.
     * <p>
     * Valida que la embarcación exista, tenga patrón, capacidad suficiente y esté
     * disponible en la fecha solicitada.
     * </p>
     * @param nuevaReserva El objeto Reserva a crear.
     * @return Una ResponseEntity con la reserva creada y estado 201 (Created), o un error si falla alguna validación.
     */
    @PostMapping
    public ResponseEntity<?> crearReserva(@RequestBody Reserva nuevaReserva) {
        
        // 1. Validar datos obligatorios de entrada
        if (nuevaReserva.getMatriculaEmbarcacion() == null || nuevaReserva.getFechaReserva() == null) {
            return ResponseEntity.badRequest().body("Faltan datos obligatorios: matrícula o fecha.");
        }

        // 2. Buscar la embarcación para comprobar sus datos (capacidad y patrón)
        es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion barco = embarcacionRepository.obtenerEmbarcaciones().stream()
                .filter(e -> e.getMatricula().equals(nuevaReserva.getMatriculaEmbarcacion()))
                .findFirst()
                .orElse(null);

        if (barco == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("La embarcación no existe.");
        }

        // 3. Validación: ¿Tiene patrón asociado? (Requisito del enunciado)
        if (barco.getPatron() == null || barco.getPatron().isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("La embarcación no tiene patrón asociado (requisito indispensable).");
        }

        // 4. Validación: ¿Tiene capacidad suficiente? (Requisito del enunciado)
        if (barco.getNumPlazas() < nuevaReserva.getPlazas()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Plazas insuficientes. Máximo: " + barco.getNumPlazas());
        }

        // 5. Validación: ¿Está disponible en esa fecha? (Requisito del enunciado)
        boolean estaLibre = reservaRepository.esBarcoLibre(nuevaReserva.getMatriculaEmbarcacion(), nuevaReserva.getFechaReserva());
        if (!estaLibre) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("La embarcación ya está reservada para esa fecha.");
        }

        // 6. Guardar (el cálculo de precio se elimina de aquí)
        
        boolean guardado = reservaRepository.addReserva(nuevaReserva);

        if (guardado) {
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al guardar la reserva en base de datos.");
        }
    }

    /**
     * Modifica parcialmente una reserva existente.
     * <p>
     * Permite cambiar la fecha, las plazas o el propósito, aplicando las
     * reglas de negocio correspondientes a cada campo.
     * </p>
     * @param id El ID de la reserva a modificar.
     * @param cambios Un objeto Reserva con los campos a modificar.
     * @return Una ResponseEntity con la reserva actualizada y estado 200 (OK), o un error si falla alguna validación.
     */
    @org.springframework.web.bind.annotation.PatchMapping("/{id}")
    public ResponseEntity<?> modificarReserva(@PathVariable int id, @RequestBody Reserva cambios) {
        
        // 1. Obtener la reserva actual de la BD
        Reserva reservaActual = reservaRepository.obtenerReserva(id);
        if (reservaActual == null) {
            return ResponseEntity.notFound().build();
        }

        // 2. Buscar el barco asociado (por matrícula) para verificar capacidad
        es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion barco = embarcacionRepository.obtenerEmbarcaciones().stream()
                .filter(e -> e.getMatricula().equals(reservaActual.getMatriculaEmbarcacion()))
                .findFirst()
                .orElse(null);

        if (barco == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error de integridad: El barco de esta reserva no existe.");
        }

        // --- VALIDAR CAMBIO DE FECHA ---
        if (cambios.getFechaReserva() != null) {
            // Regla: La nueva fecha debe ser POSTERIOR a la fecha que ya tenía
            if (!cambios.getFechaReserva().isAfter(reservaActual.getFechaReserva())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("La nueva fecha debe ser posterior a la actual.");
            }
            // Regla: Disponibilidad (El barco debe estar libre en la nueva fecha)
            boolean estaLibre = reservaRepository.esBarcoLibre(reservaActual.getMatriculaEmbarcacion(), cambios.getFechaReserva());
            if (!estaLibre) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("La embarcación no está disponible en la fecha " + cambios.getFechaReserva());
            }
            // Aplicar cambio
            reservaActual.setFechaReserva(cambios.getFechaReserva());
        }

        // --- VALIDAR CAMBIO DE PLAZAS ---
        if (cambios.getPlazas() > 0) {
            // Regla: No superar capacidad máxima
            if (cambios.getPlazas() > barco.getNumPlazas()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("El número de plazas excede la capacidad del barco (" + barco.getNumPlazas() + ").");
            }
            // Aplicar cambio y recalcular precio
            reservaActual.setPlazas(cambios.getPlazas());
        }

        // --- CAMBIO DE PROPÓSITO ---
        if (cambios.getProposito() != null && !cambios.getProposito().isEmpty()) {
            reservaActual.setProposito(cambios.getProposito());
        }

        // 3. Guardar los cambios
        boolean actualizado = reservaRepository.actualizarReserva(reservaActual);

        if (actualizado) {
            return ResponseEntity.ok(reservaActual);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}