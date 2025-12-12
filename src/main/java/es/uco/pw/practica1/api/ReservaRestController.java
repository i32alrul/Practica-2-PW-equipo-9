package es.uco.pw.practica1.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.repository.ReservaRepository;
//import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;

@RestController
@RequestMapping("/api/reservas")
public class ReservaRestController {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private es.uco.pw.practica1.model.repository.EmbarcacionRepository embarcacionRepository;

    /**
     * 1. Obtener la lista completa de reservas
     * Petición: GET /api/reservas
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
     * 2. Obtener la información concreta de una reserva dado su identificador
     * Petición: GET /api/reservas/{id}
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
     * 3. Obtener la lista de reservas futuras dada una fecha
     * Petición: GET /api/reservas/futuras?fecha=2025-10-01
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
     * SEMANA 2 - Cancelar reserva.
     * Requisito: Cancelar una reserva de actividad que aún no se haya realizado.
     * Endpoint: DELETE /api/reservas/{id}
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
     * 4. Crear una reserva (SEMANA 1 - POST).
     * Requisito: Crear una reserva indicando propósito, socio, fecha y plazas.
     * Validaciones: La reserva solo se guarda si hay patrón asociado, fecha disponible y capacidad suficiente.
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
     * 5. Modificar Reserva (SEMANA 2 - PATCH).
     * Requisitos: 
     * - Fecha: Solo posterior y si hay disponibilidad.
     * - Plazas: Solo si no excede capacidad.
     * - Descripción: Libre modificación.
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