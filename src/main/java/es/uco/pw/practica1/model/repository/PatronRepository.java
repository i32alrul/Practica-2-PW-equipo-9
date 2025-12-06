package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
//import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.patron.Patron;

/**
 * Repositorio para la gestión de patrones.
 * Proporciona métodos para consultar, insertar, actualizar y eliminar
 * patrones en la base de datos, así como operaciones de búsqueda.
 */
@Repository
public class PatronRepository extends AbstractRepository {

    /**
     * Construye el repositorio con la instancia de JdbcTemplate.
     *
     * @param jdbcTemplate Plantilla de acceso a la base de datos.
     */
    public PatronRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * RowMapper reutilizable para convertir filas de la base de datos en objetos Patron.
     */
    private static class PatronRowMapper implements RowMapper<Patron> {
        @Override
        public Patron mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Patron(
                rs.getString("dni"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getDate("fechaNacimiento") != null ? rs.getDate("fechaNacimiento").toLocalDate() : null,
                rs.getDate("expiracionTituloPatron") != null ? rs.getDate("expiracionTituloPatron").toLocalDate() : null
            );
        }
    }

    /**
     * Obtiene la lista completa de todos los patrones registrados.
     *
     * @return Lista de objetos Patron. Devuelve una lista vacía si no hay resultados.
     * @throws RuntimeException Si hay un error de acceso a datos.
     */
    public List<Patron> obtenerPatrones() {
        try {
            String query = sqlQueries.getProperty("listar-patrones");
            if (query != null) {
                return jdbcTemplate.query(query, new PatronRowMapper());
            } else {
                System.err.println("❌ Query 'listar-patrones' no encontrada en sql.properties");
                return List.of();
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al recuperar patrones: " + exception.getMessage());
            throw new RuntimeException("Error al acceder a los datos de patrones", exception);
        }
    }

    /**
     * Inserta un nuevo patrón en la base de datos.
     *
     * @param patron Objeto Patron a registrar.
     * @return true si la inserción fue exitosa, false en caso contrario.
     * @throws RuntimeException Si hay un error de acceso a datos.
     */
    public boolean addPatron(Patron patron) {
        try {
            String query = sqlQueries.getProperty("insert-patron");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    patron.getDni(),
                    patron.getNombre(),
                    patron.getApellidos(),
                    patron.getFechaNacimiento(),
                    patron.getExpiracionTituloPatron()
                );
                return result > 0;
            } else {
                System.err.println("❌ Query 'insert-patron' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al insertar patrón: " + exception.getMessage());
            throw new RuntimeException("Error al insertar el patrón", exception);
        }
    }

    /**
     * Actualiza los datos de un patrón existente.
     *
     * @param patron Objeto Patron con los datos actualizados.
     * @return true si la actualización fue exitosa, false en caso contrario.
     * @throws RuntimeException Si hay un error de acceso a datos.
     */
    public boolean actualizarPatron(Patron patron) {
        try {
            String query = sqlQueries.getProperty("update-patron");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    patron.getNombre(),
                    patron.getApellidos(),
                    patron.getFechaNacimiento(),
                    patron.getExpiracionTituloPatron(),
                    patron.getDni() // DNI para la cláusula WHERE
                );
                return result > 0;
            } else {
                System.err.println("❌ Query 'update-patron' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al actualizar patrón: " + exception.getMessage());
            throw new RuntimeException("Error al actualizar el patrón", exception);
        }
    }

    /**
     * Elimina un patrón de la base de datos.
     *
     * @param dni DNI del patrón a eliminar.
     * @return true si se eliminó correctamente, false en caso contrario.
     * @throws RuntimeException Si hay un error de acceso a datos.
     */
    public boolean eliminarPatron(String dni) {
        try {
            String query = sqlQueries.getProperty("delete-patron");
            if (query != null) {
                int result = jdbcTemplate.update(query, dni);
                return result > 0;
            } else {
                System.err.println("❌ Query 'delete-patron' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al eliminar patrón: " + exception.getMessage());
            throw new RuntimeException("Error al eliminar el patrón", exception);
        }
    }

    /**
     * Obtiene un patrón por su DNI.
     *
     * @param dni DNI del patrón a buscar.
     * @return El patrón correspondiente o null si no existe.
     * @throws RuntimeException Si hay un error de acceso a datos (excepto si no se encuentra).
     */
    public Patron obtenerPatronPorDni(String dni) {
        try {
            String query = sqlQueries.getProperty("obtener-patron-por-dni");
            if (query == null) {
                System.err.println("❌ Query 'obtener-patron-por-dni' no encontrada en sql.properties");
                return null;
            }
            return jdbcTemplate.queryForObject(query, new PatronRowMapper(), dni);
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al recuperar patrón por DNI: " + exception.getMessage());
            throw new RuntimeException("Error al acceder a los datos del patrón", exception);
        }
    }
        public boolean existePatron(String dni) {
        try {
            String query = sqlQueries.getProperty("buscar-patron");
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, dni);
            return count != null && count > 0;
        } catch (DataAccessException e) { // Incluye EmptyResultDataAccessException
            System.err.println("Error comprobando patrón: " + e.getMessage());
            return false;
        }
    }
}
