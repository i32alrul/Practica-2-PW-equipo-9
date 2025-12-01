package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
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
     * Obtiene la lista completa de todos los patrones registrados.
     *
     * @return Lista de objetos Patron, o null si ocurre un error.
     * @throws RuntimeException Si hay un error de acceso a datos.
     */
    public List<Patron> obtenerPatrones() {
        try {
            String query = sqlQueries.getProperty("listar-patrones");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<Patron>() {
                    @Override
                    public Patron mapRow(ResultSet rs, int rowNum) throws SQLException {
                        // El constructor de Patron espera (nombre, apellidos, dni, fechanacimiento, expiracionTituloPatron)
                        return new Patron(
                            rs.getString("nombre"),
                            rs.getString("apellidos"),
                            rs.getString("dni"),
                            rs.getDate("fechanacimiento") != null ? rs.getDate("fechanacimiento").toLocalDate() : null,
                            rs.getDate("expiracionTituloPatron") != null ? rs.getDate("expiracionTituloPatron").toLocalDate() : null
                        );
                    }
                });
            } else {
                System.err.println("Query 'listar-patrones' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("❌ Unable to retrieve patrones: " + exception.getMessage());
            throw new RuntimeException("Error accessing patron data", exception);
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
            System.out.println(query);
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    patron.getDni(),
                    patron.getNombre(),
                    patron.getApellidos(),
                    patron.getFechanacimiento(),
                    patron.getExpiracionTituloPatron()
                );

                System.out.println("✅ Insertando patrón: " + patron.getDni());
                System.out.println("Query: " + query);
                System.out.println("Parámetros: " +
                    patron.getDni() + ", " +
                    patron.getNombre() + ", " +
                    patron.getApellidos() + ", " +
                    patron.getFechanacimiento() + ", " +
                    patron.getExpiracionTituloPatron()
                );

                return result > 0;
            } else {
                System.err.println("Query 'insert-patron' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("❌ Unable to insert patrón: " + exception.getMessage());
            throw new RuntimeException("Error inserting patron", exception);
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
                    patron.getFechanacimiento(),
                    patron.getExpiracionTituloPatron(),
                    patron.getDni() // El DNI va al final para la cláusula WHERE
                );

                return result > 0;
            } else {
                System.err.println("Query 'update-patron' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("❌ Unable to update patrón: " + exception.getMessage());
            throw new RuntimeException("Error updating patron", exception);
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
                System.err.println("Query 'delete-patron' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("❌ Unable to delete patrón: " + exception.getMessage());
            throw new RuntimeException("Error deleting patron", exception);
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

            return jdbcTemplate.queryForObject(query, new RowMapper<Patron>() {
                @Override
                    public Patron mapRow(ResultSet rs, int rowNum) throws SQLException {
                    return new Patron(
                        rs.getString("nombre"),
                        rs.getString("apellidos"),
                        rs.getString("dni"),
                        rs.getDate("fechanacimiento") != null ? rs.getDate("fechanacimiento").toLocalDate() : null,
                        rs.getDate("expiracionTituloPatron") != null ? rs.getDate("expiracionTituloPatron").toLocalDate() : null
                    );
                }
            }, dni);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException exception) {
            System.err.println("❌ Unable to retrieve patrón by DNI: " + exception.getMessage());
            throw new RuntimeException("Error accessing patron data", exception);
        }
    }
    
    public boolean existePatron(String dni) {
        try {
            String query = sqlQueries.getProperty("buscar-patron");
            if (query == null) {
                System.err.println("Query 'buscar-patron' not found. Using fallback.");
                query = "SELECT count(*) FROM patron WHERE dni = ?";
            }
            Integer count = jdbcTemplate.queryForObject(query, Integer.class, dni);
            return count != null && count > 0;
        } catch (DataAccessException e) {
            System.err.println("Error comprobando patrón: " + e.getMessage());
            return false;
        }
    }
}
