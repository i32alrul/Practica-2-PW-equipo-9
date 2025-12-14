package es.uco.pw.practica1.model.repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.socio.Socio;

/**
 * Repositorio encargado de la gestión de acceso a datos de la entidad {@link Socio}.
 * <p>
 * Proporciona métodos para realizar operaciones CRUD sobre la tabla de socios
 * utilizando {@link JdbcTemplate}.
 * </p>
 */
@Repository
public class SocioRepository extends AbstractRepository {

    /**
     * Constructor del repositorio de socios.
     *
     * @param jdbcTemplate plantilla JDBC utilizada para interactuar con la base de datos
     */
    public SocioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * {@link RowMapper} encargado de mapear una fila del {@link ResultSet}
     * a un objeto {@link Socio}.
     */
    private static class SocioRowMapper implements RowMapper<Socio> {

        /**
         * Convierte una fila del resultado de la consulta en un objeto {@link Socio}.
         *
         * @param rs     resultado de la consulta SQL
         * @param rowNum número de fila actual
         * @return objeto {@link Socio} con los datos mapeados
         * @throws SQLException si ocurre un error al acceder a los datos
         */
        @Override
        public Socio mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Socio(
                    rs.getString("dni"),
                    rs.getString("nombre"),
                    rs.getString("apellidos"),
                    rs.getString("direccion"),
                    rs.getDate("fechaNacimiento").toLocalDate(),
                    rs.getDate("fechaInscripcion").toLocalDate(),
                    rs.getInt("idInscripcion")
            );
        }
    }

    /**
     * Obtiene el listado completo de socios registrados en el sistema.
     *
     * @return lista de {@link Socio}
     */
    public List<Socio> obtenerSocios() {
        return jdbcTemplate.query(
                sqlQueries.getProperty("listar-socios"),
                new SocioRowMapper()
        );
    }

    /**
     * Busca un socio a partir de su DNI.
     *
     * @param dni DNI del socio a buscar
     * @return objeto {@link Socio} si existe, {@code null} en caso contrario
     */
    public Socio obtenerSocioPorDni(String dni) {
        try {
            String query = sqlQueries.getProperty("buscar-socio-por-dni");
            return jdbcTemplate.queryForObject(query, new SocioRowMapper(), dni);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Inserta un nuevo socio en la base de datos.
     * <p>
     * La fecha de inscripción se establece automáticamente con la fecha actual.
     * </p>
     *
     * @param socio objeto {@link Socio} a insertar
     * @return {@code true} si la inserción se realiza correctamente, {@code false} en caso contrario
     */
    public boolean addSocio(Socio socio) {
        try {
            return jdbcTemplate.update(
                    sqlQueries.getProperty("insert-socio"),
                    socio.getDni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    Date.valueOf(socio.getFechaNacimiento()),
                    Date.valueOf(LocalDate.now()),
                    socio.getIdInscripcion()
            ) > 0;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Actualiza los datos de un socio existente.
     *
     * @param socio objeto {@link Socio} con los datos actualizados
     * @return {@code true} si la actualización se realiza correctamente, {@code false} en caso contrario
     */
    public boolean actualizarSocio(Socio socio) {
        return jdbcTemplate.update(
                sqlQueries.getProperty("update-socio"),
                socio.getNombre(),
                socio.getApellidos(),
                socio.getDireccion(),
                Date.valueOf(socio.getFechaNacimiento()),
                Date.valueOf(socio.getFechaInscripcion()),
                socio.getIdInscripcion(),
                socio.getDni()
        ) > 0;
    }

    /**
     * Elimina un socio del sistema a partir de su DNI.
     *
     * @param dni DNI del socio a eliminar
     * @return {@code true} si se elimina correctamente, {@code false} en caso contrario
     */
    public boolean eliminarSocio(String dni) {
        return jdbcTemplate.update(
                sqlQueries.getProperty("delete-socio"),
                dni
        ) > 0;
    }

    /**
     * Obtiene todos los socios asociados a una inscripción concreta.
     *
     * @param id identificador de la inscripción
     * @return lista de {@link Socio} asociados a la inscripción;
     *         lista vacía si no existen resultados o ocurre un error
     */
    public List<Socio> getSociosByInscripcionId(int id) {
        try {
            return jdbcTemplate.query(
                    sqlQueries.getProperty("listar-socios-por-inscripcion"),
                    new SocioRowMapper(),
                    id
            );
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Actualiza la inscripción asociada a un socio a partir de su DNI.
     * <p>
     * Si el identificador de inscripción es {@code null} o {@code 0},
     * se elimina la asociación con cualquier inscripción.
     * </p>
     *
     * @param dni            DNI del socio
     * @param idInscripcion  nuevo identificador de inscripción
     * @return {@code true} si la actualización se realiza correctamente, {@code false} en caso contrario
     */
    public boolean actualizarIdInscripcionPorDni(String dni, Integer idInscripcion) {
        Object valor = (idInscripcion == null || idInscripcion == 0)
                ? null
                : idInscripcion;

        return jdbcTemplate.update(
                sqlQueries.getProperty("update-id-inscripcion-socio"),
                valor,
                dni
        ) > 0;
    }
}
