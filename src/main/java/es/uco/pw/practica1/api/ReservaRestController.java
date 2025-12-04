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

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.repository.ReservaRepository;

@RestController
@RequestMapping("/api/reservas")
public class ReservaRestController {

    @Autowired
    private ReservaRepository reservaRepository;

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
}