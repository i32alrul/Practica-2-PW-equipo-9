package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.patron.Patron;

/**
 * Repositorio encargado de la gestión de acceso a datos de la entidad {@link Patron}.
 * <p>
 * Proporciona métodos para realizar operaciones CRUD sobre los patrones
 * utilizando {@link JdbcTemplate}.
 * </p>
 */
@Repository
public class PatronRepository extends AbstractRepository {

    /**
     * Constructor del repositorio de patrones.
     *
     * @param jdbcTemplate plantilla JDBC utilizada para interactuar con la base de datos
     */
    public PatronRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene el listado completo de patrones registrados en el sistema.
     *
     * @return lista de {@link Patron}
     */
    public List<Patron> obtenerPatrones() {
        return jdbcTemplate.query(
                sqlQueries.getProperty("listar-patrones"),
                (rs, n) -> mapPatron(rs)
        );
    }

    /**
     * Busca un patrón a partir de su DNI.
     *
     * @param dni DNI del patrón a buscar
     * @return objeto {@link Patron} si existe, {@code null} en caso contrario
     */
    public Patron obtenerPatronPorDni(String dni) {
        try {
            return jdbcTemplate.queryForObject(
                    sqlQueries.getProperty("get-patron-by-dni"),
                    (rs, n) -> mapPatron(rs),
                    dni
            );
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Inserta un nuevo patrón en la base de datos.
     *
     * @param p objeto {@link Patron} a insertar
     * @return {@code true} si la inserción se realiza correctamente, {@code false} en caso contrario
     */
    public boolean addPatron(Patron p) {
        return jdbcTemplate.update(
                sqlQueries.getProperty("insert-patron"),
                p.getDni(),
                p.getNombre(),
                p.getApellidos(),
                Date.valueOf(p.getFechaNacimiento()),
                Date.valueOf(p.getExpiracionTituloPatron())
        ) > 0;
    }

    /**
     * Elimina un patrón del sistema a partir de su DNI.
     *
     * @param dni DNI del patrón a eliminar
     * @return {@code true} si se elimina correctamente, {@code false} en caso contrario
     */
    public boolean eliminarPatron(String dni) {
        return jdbcTemplate.update(
                sqlQueries.getProperty("delete-patron"),
                dni
        ) > 0;
    }

    /**
     * Comprueba si existe un patrón en el sistema a partir de su DNI.
     *
     * @param dni DNI del patrón
     * @return {@code true} si el patrón existe, {@code false} en caso contrario
     */
    public boolean existePatron(String dni) {
        Integer count = jdbcTemplate.queryForObject(
                sqlQueries.getProperty("existe-patron"),
                Integer.class,
                dni
        );
        return count != null && count > 0;
    }

    /**
     * Mapea una fila del {@link ResultSet} a un objeto {@link Patron}.
     *
     * @param rs resultado de la consulta SQL
     * @return objeto {@link Patron} con los datos mapeados
     * @throws SQLException si ocurre un error al acceder a los datos
     */
    private Patron mapPatron(ResultSet rs) throws SQLException {
        Patron p = new Patron();
        p.setDni(rs.getString("dni"));
        p.setNombre(rs.getString("nombre"));
        p.setApellidos(rs.getString("apellidos"));
        p.setFechaNacimiento(rs.getDate("fechaNacimiento").toLocalDate());
        p.setExpiracionTituloPatron(
                rs.getDate("expiracionTituloPatron").toLocalDate()
        );
        return p;
    }

    /**
     * Actualiza los datos de un patrón existente.
     *
     * @param patron objeto {@link Patron} con los datos actualizados
     * @return {@code true} si la actualización se realiza correctamente, {@code false} en caso contrario
     */
    public boolean actualizarPatron(Patron patron) {
        try {
            return jdbcTemplate.update(
                    sqlQueries.getProperty("update-patron"),
                    patron.getNombre(),
                    patron.getApellidos(),
                    Date.valueOf(patron.getFechaNacimiento()),
                    Date.valueOf(patron.getExpiracionTituloPatron()),
                    patron.getDni() // WHERE dni = ?
            ) > 0;
        } catch (DataAccessException e) {
            return false;
        }
    }
}
