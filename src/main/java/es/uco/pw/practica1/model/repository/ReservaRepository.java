package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.sql.Date;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.reserva.Reserva;

/**
 * Repositorio encargado de gestionar la persistencia de reservas.
 *
 * Proporciona operaciones CRUD sobre la tabla de reservas:
 * - Obtener todas las reservas.
 * - Insertar una nueva reserva.
 * - Actualizar una reserva existente.
 * - Eliminar una reserva por ID.
 */
@Repository
public class ReservaRepository extends AbstractRepository {

    /**
     * Constructor que inicializa la plantilla JDBC y el archivo de consultas SQL.
     *
     * @param jdbcTemplate JdbcTemplate para ejecutar consultas SQL.
     */
    public ReservaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene la lista completa de reservas.
     *
     * Cada reserva incluye:
     * - Fecha de reserva
     * - Número de plazas
     * - Propósito de la reserva
     * - DNI del patrón
     * - DNI del socio
     * - Precio calculado
     *
     * @return Lista de reservas o null si la consulta no existe.
     */
    public List<Reserva> obtenerReservas() {
        try {
            String query = sqlQueries.getProperty("listar-reservas");
            if (query != null) {
                // Mapear cada fila del resultado a un objeto Reserva
                return jdbcTemplate.query(query, new RowMapper<Reserva>() {
                    @Override
                    public Reserva mapRow(ResultSet rs, int rowNum) throws SQLException {
                        Reserva reserva = new Reserva();
                        reserva.setId(rs.getInt("id"));
                        reserva.setFechaReserva(
                            rs.getDate("fechaReserva") != null
                                ? rs.getDate("fechaReserva").toLocalDate()
                                : LocalDate.now()
                        );
                        reserva.setPlazas(rs.getInt("plazas"));
                        reserva.setProposito(rs.getString("proposito"));
                        reserva.setPatron(rs.getString("patron"));
                        reserva.setDniSocio(rs.getString("dniSocio")); // ✅ incluir socio
                        reserva.setPrecio(rs.getDouble("precio"));     // ✅ incluir precio
                        return reserva;
                    }
                });
            } else {
                System.err.println("❌ Query 'listar-reservas' no encontrada en sql.properties");
                return null;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al recuperar reservas: " + e.getMessage());
            throw new RuntimeException("Error al acceder a los datos de reservas", e);
        }
    }

    /**
     * Inserta una nueva reserva en la base de datos.
     *
     * Antes de guardar, calcula automáticamente el precio de la reserva.
     *
     * @param reserva Reserva a insertar.
     * @return true si la inserción fue exitosa.
     */
    public boolean addReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("insert-reserva");

            if (query != null) {
                // 💰 Calcular precio antes de persistir
                reserva.calcularPrecio();

                int result = jdbcTemplate.update(query,
                    java.sql.Date.valueOf(reserva.getFechaReserva()),
                    reserva.getPlazas(),
                    reserva.getProposito(),
                    reserva.getPatron(),
                    reserva.getDniSocio(),
                    reserva.getPrecio()
                );

                return result > 0;
            } else {
                System.err.println("❌ Query 'insert-reserva' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al insertar reserva: " + e.getMessage());
            throw new RuntimeException("Error al insertar reserva", e);
        }
    }

    /**
     * Actualiza una reserva existente en la base de datos.
     *
     * @param reserva Reserva con datos actualizados.
     * @return true si la actualización fue exitosa.
     */
    public boolean actualizarReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("update-reserva");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    java.sql.Date.valueOf(reserva.getFechaReserva()),
                    reserva.getPlazas(),
                    reserva.getProposito(),
                    reserva.getPatron(),
                    reserva.getDniSocio(),
                    reserva.getPrecio()
                );
                return result > 0;
            } else {
                System.err.println("❌ Query 'update-reserva' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al actualizar reserva: " + e.getMessage());
            throw new RuntimeException("Error al actualizar reserva", e);
        }
    }

    /**
     * Elimina una reserva existente por su ID.
     *
     * @param id ID de la reserva a eliminar.
     * @return true si la eliminación fue exitosa.
     */
    public boolean eliminarReserva(int id) {
        try {
            String query = sqlQueries.getProperty("delete-reserva");
            if (query != null) {
                int result = jdbcTemplate.update(query, id);
                return result > 0;
            } else {
                System.err.println("❌ Query 'delete-reserva' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al eliminar reserva: " + e.getMessage());
            throw new RuntimeException("Error al eliminar reserva", e);
        }
    }
    /**
     * Obtiene una reserva específica por su identificador.
     * Requisito: Obtener la información concreta de una reserva dado su identificador.
     *
     * @param id Identificador de la reserva.
     * @return Objeto Reserva o null si no se encuentra.
     */
    public Reserva obtenerReserva(int id) {
        try {
            String query = sqlQueries.getProperty("obtener-reserva-por-id");
            if (query == null) {
                // Query por defecto si no está en el properties
                query = "SELECT * FROM reserva WHERE id = ?";
            }
            // Usamos queryForObject para un solo resultado
            return jdbcTemplate.queryForObject(query, new RowMapper<Reserva>() {
                @Override
                public Reserva mapRow(ResultSet rs, int rowNum) throws SQLException {
                    Reserva reserva = new Reserva();
                    reserva.setId(rs.getInt("id"));
                    reserva.setFechaReserva(
                        rs.getDate("fechaReserva") != null 
                            ? rs.getDate("fechaReserva").toLocalDate() 
                            : LocalDate.now()
                    );
                    reserva.setPlazas(rs.getInt("plazas"));
                    reserva.setProposito(rs.getString("proposito"));
                    reserva.setPatron(rs.getString("patron"));
                    reserva.setDniSocio(rs.getString("dniSocio"));
                    reserva.setPrecio(rs.getDouble("precio"));
                    return reserva;
                }
            }, id);
        } catch (DataAccessException e) {
            // Si no encuentra nada, devuelve null en lugar de lanzar excepción
            return null;
        }
    }

    /**
     * Obtiene la lista de reservas futuras dada una fecha.
     * Requisito: Obtener la lista de reservas futuras dada una fecha.
     *
     * @param fecha Fecha a partir de la cual buscar.
     * @return Lista de reservas posteriores a la fecha dada.
     */
    public List<Reserva> obtenerReservasFuturas(LocalDate fecha) {
        try {
            String query = sqlQueries.getProperty("listar-reservas-futuras");
            if (query == null) {
                // Query por defecto: busca fechas estrictamente mayores a la dada
                query = "SELECT * FROM reserva WHERE fechaReserva > ?";
            }
            
            // Reutilizamos el RowMapper anónimo. 
            // NOTA: Para limpiar código, podrías extraer el RowMapper a una clase interna privada
            // como hiciste en EmbarcacionRepository, pero aquí lo repito por simplicidad.
            return jdbcTemplate.query(query, new RowMapper<Reserva>() {
                @Override
                public Reserva mapRow(ResultSet rs, int rowNum) throws SQLException {
                    Reserva reserva = new Reserva();
                    reserva.setId(rs.getInt("id"));
                    reserva.setFechaReserva(rs.getDate("fechaReserva").toLocalDate());
                    reserva.setPlazas(rs.getInt("plazas"));
                    reserva.setProposito(rs.getString("proposito"));
                    reserva.setPatron(rs.getString("patron"));
                    reserva.setDniSocio(rs.getString("dniSocio"));
                    reserva.setPrecio(rs.getDouble("precio"));
                    return reserva;
                }
            }, java.sql.Date.valueOf(fecha));

        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al buscar reservas futuras: " + e.getMessage());
            return List.of(); // Devuelve lista vacía en caso de error
        }
    }
    /**
     * Comprueba si una embarcación ya tiene una reserva para una fecha específica.
     * @param matricula Matrícula del barco.
     * @param fecha Fecha a comprobar.
     * @return true si el barco ESTÁ LIBRE (no tiene reservas), false si está ocupado.
     */
    public boolean esBarcoLibre(String matricula, LocalDate fecha) {
        try {
            String query = sqlQueries.getProperty("check-reserva-barco-fecha");
            if (query == null) {
                query = "SELECT COUNT(*) FROM reserva WHERE matriculaEmbarcacion = ? AND fechaReserva = ?";
            }
            // Cuenta cuántas reservas hay para ese barco y fecha
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula, java.sql.Date.valueOf(fecha));
            
            // Si count es 0, significa que no hay reservas -> Está libre
            return count != null && count == 0;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al comprobar disponibilidad: " + e.getMessage());
            return false; // Ante la duda, decimos que no está libre para evitar conflictos
        }
    }
}
