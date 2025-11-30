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
}