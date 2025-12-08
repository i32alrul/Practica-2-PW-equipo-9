package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;

@Repository
public class EmbarcacionRepository extends AbstractRepository {

    public EmbarcacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /** Obtener todas las embarcaciones */
    public List<Embarcacion> obtenerEmbarcaciones() {
        try {
            String query = sqlQueries.getProperty("listar-embarcaciones");
            if (query == null) {
                System.err.println("❌ Query 'listar-embarcaciones' no encontrada.");
                return List.of();
            }
            return jdbcTemplate.query(query, new EmbarcacionRowMapper());

        } catch (DataAccessException e) {
            System.err.println("⚠ Error obteniendo embarcaciones: " + e.getMessage());
            throw new RuntimeException("Error al acceder a los datos de la embarcación", e);
        }
    }

    /** Añadir embarcación */
    public boolean addEmbarcacion(Embarcacion embarcacion) {
        try {
            String query = sqlQueries.getProperty("insert-embarcacion");
            if (query == null) {
                System.err.println("❌ Query 'insert-embarcacion' no encontrada.");
                return false;
            }

            return jdbcTemplate.update(query,
                    embarcacion.getMatricula(),
                    embarcacion.getNombre(),
                    embarcacion.getTipo().name(),
                    embarcacion.getDimensiones(),
                    embarcacion.getNumPlazas(),
                    embarcacion.getPatron()) > 0;

        } catch (DataAccessException e) {
            System.err.println("⚠ Error insertando embarcación: " + e.getMessage());
            throw new RuntimeException("Error al insertar la embarcación", e);
        }
    }

    /** Buscar embarcaciones NO alquiladas */
    public List<Embarcacion> buscarDisponibles() {
        try {
            String query = sqlQueries.getProperty("buscar-embarcaciones-disponibles");
            if (query == null) {
                query = "SELECT * FROM embarcacion WHERE matricula NOT IN (SELECT matriculaEmbarcacion FROM alquiler)";
            }
            return jdbcTemplate.query(query, new EmbarcacionRowMapper());

        } catch (DataAccessException e) {
            System.err.println("⚠ Error buscando embarcaciones disponibles: " + e.getMessage());
            throw new RuntimeException("Error al buscar embarcaciones", e);
        }
    }

    /** Buscar embarcaciones por tipo */
    public List<Embarcacion> buscarPorTipo(String tipo) {
        try {
            String query = sqlQueries.getProperty("buscar-embarcaciones-por-tipo");
            if (query == null) {
                query = "SELECT * FROM embarcacion WHERE tipo = ?";
            }
            return jdbcTemplate.query(query, new EmbarcacionRowMapper(), tipo.toUpperCase().trim());

        } catch (DataAccessException e) {
            System.err.println("⚠ Error buscando embarcaciones por tipo: " + e.getMessage());
            throw new RuntimeException("Error al buscar embarcaciones por tipo", e);
        }
    }

    /** Asignar patrón */
    public boolean asignarPatron(String matricula, String patronDni) {
        try {
            String query = sqlQueries.getProperty("asignar-patron-embarcacion");
            if (query == null) {
                query = "UPDATE embarcacion SET patron = ? WHERE matricula = ?";
            }
            return jdbcTemplate.update(query, patronDni, matricula) > 0;

        } catch (DataAccessException e) {
            System.err.println("⚠ Error asignando patrón: " + e.getMessage());
            throw new RuntimeException("Error al asignar patrón", e);
        }
    }

    /** Eliminar embarcación */
    public boolean eliminarEmbarcacion(String matricula) {
        try {
            String query = sqlQueries.getProperty("delete-embarcacion");
            if (query == null) {
                query = "DELETE FROM embarcacion WHERE matricula = ?";
            }
            return jdbcTemplate.update(query, matricula) > 0;

        } catch (DataAccessException e) {
            System.err.println("⚠ Error eliminando embarcación: " + e.getMessage());
            throw new RuntimeException("Error al eliminar embarcación", e);
        }
    }

    /** Verificar alquiler */
    public boolean estaAlquilada(String matricula) {
        try {
            String query = sqlQueries.getProperty("verificar-embarcacion-alquilada");
            if (query == null) {
                query = "SELECT COUNT(*) FROM alquiler WHERE matriculaEmbarcacion = ?";
            }
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula);
            return count != null && count > 0;

        } catch (DataAccessException e) {
            return false;
        }
    }

    /** Verificar reservas */
    public boolean tieneReservas(String matricula) {
        try {
            String query = sqlQueries.getProperty("verificar-embarcacion-reservas");
            if (query == null) {
                query = "SELECT COUNT(*) FROM reserva WHERE matriculaEmbarcacion = ?";
            }
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula);
            return count != null && count > 0;

        } catch (DataAccessException e) {
            return false;
        }
    }

    /** Buscar por fecha (usa java.sql.Date en los parámetros) */
    public List<Embarcacion> buscarEmbarcacionesDisponibles(LocalDate inicio, LocalDate fin) {
        try {
            String query = sqlQueries.getProperty("buscar-embarcaciones-disponibles-por-fecha");
            if (query == null) {
                System.err.println("❌ Query 'buscar-embarcaciones-disponibles-por-fecha' no encontrada.");
                return List.of();
            }

            // 🔑 IMPORTANTE: convertir LocalDate -> java.sql.Date
            return jdbcTemplate.query(
                    query,
                    new EmbarcacionRowMapper(),
                    Date.valueOf(inicio),
                    Date.valueOf(fin)
            );

        } catch (DataAccessException e) {
            System.err.println("⚠ Error buscando embarcaciones por fecha: " + e.getMessage());
            return List.of();
        }
    }

    /** RowMapper */
    private static class EmbarcacionRowMapper implements RowMapper<Embarcacion> {
        @Override
        public Embarcacion mapRow(ResultSet rs, int rowNum) throws SQLException {
            Embarcacion embarcacion = new Embarcacion();
            embarcacion.setMatricula(rs.getString("matricula"));
            embarcacion.setNombre(rs.getString("nombre"));
            embarcacion.setTipo(TipoBarco.valueOf(rs.getString("tipo").toUpperCase().trim()));
            embarcacion.setDimensiones(rs.getInt("dimensiones"));
            embarcacion.setNumPlazas(rs.getInt("num_plazas"));
            embarcacion.setPatron(rs.getString("patron"));
            return embarcacion;
        }
    }

    /**
     * Comprueba si un patrón tiene embarcaciones asignadas.
     */
    public boolean tieneEmbarcacionesAsignadas(String dniPatron) {
        try {
            String query = sqlQueries.getProperty("verificar-barcos-por-patron");
            if (query == null) query = "SELECT COUNT(*) FROM embarcacion WHERE patron = ?";
            
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, dniPatron);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            return false;
        }
    }
}
