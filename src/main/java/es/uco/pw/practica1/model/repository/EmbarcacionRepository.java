package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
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
                System.err.println("Query 'listar-embarcaciones' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve embarcaciones: " + exception.getMessage());
            throw new RuntimeException("Error accessing embarcacion data", exception);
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
                System.err.println("Query 'insert-embarcacion' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to insert embarcacion: " + exception.getMessage());
            throw new RuntimeException("Error inserting embarcacion", exception);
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
            System.err.println("Unable to search available embarcaciones: " + exception.getMessage());
            throw new RuntimeException("Error searching available embarcaciones", exception);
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
            System.err.println("Unable to search embarcaciones by type: " + exception.getMessage());
            throw new RuntimeException("Error searching embarcaciones by type", exception);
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
            System.err.println("Unable to assign patron to embarcacion: " + exception.getMessage());
            throw new RuntimeException("Error assigning patron to embarcacion", exception);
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
            System.err.println("Unable to delete embarcacion: " + exception.getMessage());
            throw new RuntimeException("Error deleting embarcacion", exception);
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
            System.err.println("Unable to check if embarcacion is rented: " + exception.getMessage());
            throw new RuntimeException("Error checking rental status", exception);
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
                query = "SELECT COUNT(*) FROM reserva WHERE embarcacion_matricula = ?";
            }
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula);
            return count != null && count > 0;
        } catch (DataAccessException exception) {
            System.err.println("Unable to check if embarcacion has reservations: " + exception.getMessage());
            return false;
        }
    }

    /**
     * Actualiza los datos de una embarcación existente en la base de datos.
     *
     * @param embarcacion El objeto Embarcacion con los datos actualizados.
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean actualizarEmbarcacion(Embarcacion actual) {
        try {
            String query = sqlQueries.getProperty("update-embarcacion");
            if (query == null) {
                System.err.println("Query 'update-embarcacion' not found in sql.properties. Using fallback.");
                query = "UPDATE embarcacion SET nombre = ?, tipo = ?, dimensiones = ?, num_plazas = ?, patron = ? WHERE matricula = ?";
            }

            int result = jdbcTemplate.update(query,
                    actual.getNombre(),
                    actual.getTipo().name(),
                    actual.getDimensiones(),
                    actual.getNumPlazas(),
                    actual.getPatron(),
                    actual.getMatricula()
            );

            return result > 0;
        } catch (DataAccessException exception) {
            System.err.println("Unable to update embarcacion: " + exception.getMessage());
            throw new RuntimeException("Error updating embarcacion", exception);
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
            embarcacion.setDimensiones(rs.getDouble("dimensiones"));
            embarcacion.setNumPlazas(rs.getInt("num_plazas"));
            embarcacion.setPatron(rs.getString("patron"));
            return embarcacion;
        }
    }

    public Embarcacion obtenerEmbarcacionPorMatricula(String matricula) {
        try {
            String query = sqlQueries.getProperty("buscar-embarcacion-por-matricula");
            if (query == null) {
                System.err.println("Query 'buscar-embarcacion-por-matricula' not found in sql.properties. Using fallback.");
                query = "SELECT * FROM embarcacion WHERE matricula = ?";
            }
            return jdbcTemplate.queryForObject(query, new EmbarcacionRowMapper(), matricula);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            // Esto es normal si no se encuentra la embarcación, devolvemos null.
            return null;
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve embarcacion by matricula: " + exception.getMessage());
            throw new RuntimeException("Error accessing embarcacion data by matricula", exception);
        }
    }

    /**
     * Verifica si un patrón está asignado a alguna embarcación.
     *
     * @param dniPatron DNI del patrón a verificar.
     * @return true si está asignado al menos a una embarcación, false en caso contrario.
     */
    public boolean tieneEmbarcacionesAsignadas(String dniPatron) {
        try {
            String query = sqlQueries.getProperty("verificar-patron-en-embarcacion");
            if (query == null) {
                System.err.println("Query 'verificar-patron-en-embarcacion' not found. Using fallback.");
                query = "SELECT COUNT(*) FROM embarcacion WHERE patron = ?";
            }
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, dniPatron);
            return count != null && count > 0;
        } catch (DataAccessException exception) {
            System.err.println("Unable to check if patron is assigned to embarcacion: " + exception.getMessage());
            return false; // Si hay error, asumimos que no tiene para evitar bloqueos.
        }
    }

}
