package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.reserva.Reserva;

/**
 * Repositorio encargado de gestionar la persistencia de reservas.
 * ACTUALIZADO: Gestión directa de 'matriculaEmbarcacion' (sin patrón).
 */
@Repository
public class ReservaRepository extends AbstractRepository {

    /**
     * Constructor que inicializa el repositorio con la plantilla JDBC
     * y carga las consultas SQL desde el archivo de propiedades.
     *
     * @param jdbcTemplate La plantilla JDBC para la interacción con la base de datos.
     */
    public ReservaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * RowMapper reutilizable.
     * Convierte la fila de la BD al objeto Reserva usando la nueva columna 'matriculaEmbarcacion'.
     */
    private static class ReservaRowMapper implements RowMapper<Reserva> {
        @Override
        public Reserva mapRow(ResultSet rs, int rowNum) throws SQLException {
            Reserva reserva = new Reserva();
            reserva.setId(rs.getInt("id"));
            reserva.setFechaReserva(
                rs.getDate("fechaReserva") != null 
                    ? rs.getDate("fechaReserva").toLocalDate()
                    : null
            );
            reserva.setPlazas(rs.getInt("plazas"));
            reserva.setProposito(rs.getString("proposito"));
            reserva.setDniSocio(rs.getString("dniSocio"));
            
            // CAMBIO IMPORTANTE: Mapeamos la matrícula, no el patrón
            reserva.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
            
            reserva.setPrecio(rs.getDouble("precio"));
            return reserva;
        }
    }

    /**
     * Obtiene la lista completa de reservas.
     */
    public List<Reserva> obtenerReservas() {
        try {
            String query = sqlQueries.getProperty("listar-reservas");
            if (query == null) {
                System.err.println("❌ Query 'listar-reservas' no encontrada en sql.properties");
                return List.of();
            }
            return jdbcTemplate.query(query, new ReservaRowMapper());
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al recuperar reservas: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Obtiene una reserva por ID.
     */
    public Reserva obtenerReserva(int id) {
        try {
            String query = sqlQueries.getProperty("obtener-reserva-por-id");
            if (query == null) {
                System.err.println("❌ Query 'obtener-reserva-por-id' no encontrada en sql.properties");
                return null;
            }
            return jdbcTemplate.queryForObject(query, new ReservaRowMapper(), id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al obtener reserva por ID: " + e.getMessage());
            throw new RuntimeException("Error al acceder a los datos de la reserva", e);
        }
    }

    /**
     * Obtiene reservas futuras.
     */
    public List<Reserva> obtenerReservasFuturas(LocalDate fecha) {
        try {
            String query = sqlQueries.getProperty("listar-reservas-futuras");
            if (query == null) {
                System.err.println("❌ Query 'listar-reservas-futuras' no encontrada en sql.properties");
                return List.of();
            }
            return jdbcTemplate.query(query,
                new ReservaRowMapper(), java.sql.Date.valueOf(fecha));
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al buscar reservas futuras: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Inserta una nueva reserva.
     * Se guarda la MATRÍCULA del barco directamente.
     */
    public boolean addReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("insert-reserva");
            if (query == null) {
                System.err.println("❌ Query 'insert-reserva' no encontrada en sql.properties");
                return false;
            }
            // La llamada a calcularPrecio() se elimina, es responsabilidad de la capa de servicio.
            // El orden de los interrogantes (?) coincide con sql.properties:
            // fecha, plazas, proposito, MATRICULA, socio, precio
            return jdbcTemplate.update(query,
                java.sql.Date.valueOf(reserva.getFechaReserva()),
                reserva.getPlazas(),
                reserva.getProposito(),
                reserva.getMatriculaEmbarcacion(), // <--- Guardamos matrícula
                reserva.getDniSocio(),
                reserva.getPrecio()
            ) > 0;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al insertar reserva: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza una reserva existente.
     */
    public boolean actualizarReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("update-reserva");
            if (query == null) {
                System.err.println("❌ Query 'update-reserva' no encontrada en sql.properties");
                return false;
            }
            // La llamada a calcularPrecio() se elimina, es responsabilidad de la capa de servicio.
            return jdbcTemplate.update(query,
                java.sql.Date.valueOf(reserva.getFechaReserva()),
                reserva.getPlazas(),
                reserva.getProposito(),
                reserva.getMatriculaEmbarcacion(), // <--- Actualizamos matrícula
                reserva.getDniSocio(),
                reserva.getPrecio(),
                reserva.getId()
            ) > 0;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al actualizar reserva: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina una reserva.
     */
    public boolean eliminarReserva(int id) {
        try {
            String query = sqlQueries.getProperty("delete-reserva");
            if (query == null) {
                System.err.println("❌ Query 'delete-reserva' no encontrada en sql.properties");
                return false;
            }
            return jdbcTemplate.update(query, id) > 0;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al eliminar reserva: " + e.getMessage());
            return false;
        }
    }

    /**
     * Comprueba si un BARCO está libre en una fecha específica.
     * Busca coincidencias por matrícula y fecha.
     */
    public boolean esBarcoLibre(String matricula, LocalDate fecha) {
        try {
            String query = sqlQueries.getProperty("check-disponibilidad-barco");
            // Fallback de seguridad
            if (query == null) query = "SELECT COUNT(*) FROM reserva WHERE matriculaEmbarcacion = ? AND fechaReserva = ?";
            
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula, java.sql.Date.valueOf(fecha));
            return count != null && count == 0;
        } catch (DataAccessException e) {
            return false; 
        }
    }
}