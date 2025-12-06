package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;

/**
 * Repositorio encargado de la gestión de embarcaciones.
 *
 * <p>Proporciona métodos para:
 * - Consultar, insertar y eliminar embarcaciones.
 * - Buscar embarcaciones disponibles o filtradas por tipo.
 * - Asignar patrones a embarcaciones.
 * - Comprobar estado de alquiler o reservas.</p>
 */
@Repository
public class EmbarcacionRepository extends AbstractRepository {

    /**
     * Constructor que inicializa la plantilla de acceso a la base de datos
     * y establece el archivo de consultas SQL.
     *
     * @param jdbcTemplate Plantilla de acceso a la base de datos.
     */
    public EmbarcacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene la lista completa de todas las embarcaciones registradas.
     *
     * @return Lista de objetos Embarcacion.
     */
    public List<Embarcacion> obtenerEmbarcaciones() {
        try {
            String query = sqlQueries.getProperty("listar-embarcaciones");
            if (query != null) {
                return jdbcTemplate.query(query, new EmbarcacionRowMapper());
            } else {
                System.err.println("❌ Query 'listar-embarcaciones' no encontrada en sql.properties");
                return List.of(); // Devolver lista vacía para evitar NullPointerException
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al recuperar embarcaciones: " + exception.getMessage());
            throw new RuntimeException("Error al acceder a los datos de la embarcación", exception);
        }
    }

    /**
     * Inserta una nueva embarcación en la base de datos.
     *
     * @param embarcacion Objeto Embarcacion a insertar.
     * @return true si la inserción fue exitosa, false en caso contrario.
     */
    public boolean addEmbarcacion(Embarcacion embarcacion) {
        try {
            String query = sqlQueries.getProperty("insert-embarcacion");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                        embarcacion.getMatricula(),
                        embarcacion.getNombre(),
                        embarcacion.getTipo().name(),
                        embarcacion.getDimensiones(),
                        embarcacion.getNumPlazas(),
                        embarcacion.getPatron()
                );
                return result > 0;
            } else {
                System.err.println("❌ Query 'insert-embarcacion' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al insertar embarcación: " + exception.getMessage());
            throw new RuntimeException("Error al insertar la embarcación", exception);
        }
    }

    /**
     * Obtiene embarcaciones disponibles (no alquiladas actualmente).
     *
     * @return Lista de embarcaciones disponibles.
     */
    public List<Embarcacion> buscarDisponibles() {
        try {
            String query = sqlQueries.getProperty("buscar-embarcaciones-disponibles");
            if (query == null) {
                query = "SELECT * FROM embarcacion WHERE matricula NOT IN (SELECT matriculaEmbarcacion FROM alquiler)";
            }
            return jdbcTemplate.query(query, new EmbarcacionRowMapper());
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al buscar embarcaciones disponibles: " + exception.getMessage());
            throw new RuntimeException("Error al buscar embarcaciones disponibles", exception);
        }
    }

    /**
     * Busca embarcaciones filtradas por tipo.
     *
     * @param tipo Tipo de embarcación.
     * @return Lista de embarcaciones del tipo especificado.
     */
    public List<Embarcacion> buscarPorTipo(String tipo) {
        try {
            String query = sqlQueries.getProperty("buscar-embarcaciones-por-tipo");
            if (query == null) {
                query = "SELECT * FROM embarcacion WHERE tipo = ?";
            }
            return jdbcTemplate.query(query, new EmbarcacionRowMapper(), tipo);
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al buscar embarcaciones por tipo: " + exception.getMessage());
            throw new RuntimeException("Error al buscar embarcaciones por tipo", exception);
        }
    }

    /**
     * Asigna un patrón a una embarcación.
     *
     * @param matricula Matrícula de la embarcación.
     * @param patronDni DNI del patrón a asignar.
     * @return true si la asignación fue exitosa, false en caso contrario.
     */
    public boolean asignarPatron(String matricula, String patronDni) {
        try {
            String query = sqlQueries.getProperty("asignar-patron-embarcacion");
            if (query == null) {
                query = "UPDATE embarcacion SET patron = ? WHERE matricula = ?";
            }
            int result = jdbcTemplate.update(query, patronDni, matricula);
            return result > 0;
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al asignar patrón a la embarcación: " + exception.getMessage());
            throw new RuntimeException("Error al asignar patrón a la embarcación", exception);
        }
    }

    /**
     * Elimina una embarcación.
     *
     * @param matricula Matrícula de la embarcación a eliminar.
     * @return true si se eliminó correctamente, false en caso contrario.
     */
    public boolean eliminarEmbarcacion(String matricula) {
        try {
            String query = sqlQueries.getProperty("delete-embarcacion");
            if (query == null) {
                query = "DELETE FROM embarcacion WHERE matricula = ?";
            }
            int result = jdbcTemplate.update(query, matricula);
            return result > 0;
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al eliminar la embarcación: " + exception.getMessage());
            throw new RuntimeException("Error al eliminar la embarcación", exception);
        }
    }

    /**
     * Verifica si una embarcación está actualmente alquilada.
     *
     * @param matricula Matrícula a verificar.
     * @return true si está alquilada, false en caso contrario.
     */
    public boolean estaAlquilada(String matricula) {
        try {
            String query = sqlQueries.getProperty("verificar-embarcacion-alquilada");
            if (query == null) {
                query = "SELECT COUNT(*) FROM alquiler WHERE matriculaEmbarcacion = ?";
            }
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula);
            return count != null && count > 0;
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al verificar si la embarcación está alquilada: " + exception.getMessage());
            throw new RuntimeException("Error al verificar el estado de alquiler", exception);
        }
    }

    /**
     * Verifica si una embarcación tiene reservas activas.
     *
     * @param matricula Matrícula a verificar.
     * @return true si tiene reservas activas, false en caso contrario.
     */
    public boolean tieneReservas(String matricula) {
        try {
            String query = sqlQueries.getProperty("verificar-embarcacion-reservas");
            if (query == null) {
                query = "SELECT COUNT(*) FROM reserva WHERE matriculaEmbarcacion = ?";
            }
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula);
            return count != null && count > 0;
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al verificar si la embarcación tiene reservas: " + exception.getMessage());
            return false;
        }
    }

    /**
     * RowMapper interno para mapear filas del ResultSet a objetos Embarcacion.
     */
    private static class EmbarcacionRowMapper implements RowMapper<Embarcacion> {
        @Override
        public Embarcacion mapRow(ResultSet rs, int rowNum) throws SQLException {
            Embarcacion embarcacion = new Embarcacion();
            embarcacion.setMatricula(rs.getString("matricula"));
            embarcacion.setNombre(rs.getString("nombre"));
            embarcacion.setTipo(TipoBarco.valueOf(rs.getString("tipo")));
            embarcacion.setDimensiones(rs.getInt("dimensiones"));
            embarcacion.setNumPlazas(rs.getInt("numPlazas"));
            embarcacion.setPatron(rs.getString("patron"));
            return embarcacion;
        }
    }
    public List<Embarcacion> buscarEmbarcacionesDisponibles(LocalDate inicio, LocalDate fin) {
    try {
        String query = sqlQueries.getProperty("buscar-embarcaciones-disponibles-por-fecha");
        return jdbcTemplate.query(query, new EmbarcacionRowMapper(), inicio, fin);
    } catch (DataAccessException e) {
        System.err.println("⚠ Error buscando embarcaciones disponibles: " + e.getMessage());
        return List.of();
    }
}

}
