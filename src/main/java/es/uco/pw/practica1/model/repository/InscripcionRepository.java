package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;

/**
 * Repositorio encargado de la gestión de acceso a datos de la entidad {@link Inscripcion}.
 * <p>
 * Proporciona métodos para realizar operaciones CRUD sobre las inscripciones,
 * así como la carga de socios asociados y el recálculo automático de la cuota.
 * </p>
 */
@Repository
public class InscripcionRepository extends AbstractRepository {

    /**
     * Constructor del repositorio de inscripciones.
     *
     * @param jdbcTemplate plantilla JDBC utilizada para interactuar con la base de datos
     */
    public InscripcionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene el listado completo de inscripciones registradas en el sistema.
     * <p>
     * Para cada inscripción se cargan los socios asociados y se recalcula
     * automáticamente la cuota correspondiente.
     * </p>
     *
     * @return lista de {@link Inscripcion}; lista vacía si ocurre un error
     */
    public List<Inscripcion> obtenerInscripciones() {
        try {
            String query = sqlQueries.getProperty("listar-inscripciones");
            List<Inscripcion> lista = jdbcTemplate.query(
                    query,
                    (rs, n) -> mapInscripcion(rs)
            );

            // Cargar socios asociados y recalcular cuota
            for (Inscripcion insc : lista) {
                List<Socio> socios = obtenerSociosPorInscripcion(insc.getId());
                insc.setFamiliares(socios);
                insc.recalcularCuota();
            }

            return lista;

        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al obtener inscripciones: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Obtiene una inscripción completa a partir de su identificador.
     * <p>
     * Incluye la carga de los socios asociados y el recálculo de la cuota.
     * </p>
     *
     * @param id identificador de la inscripción
     * @return objeto {@link Inscripcion} si existe, {@code null} en caso contrario
     */
    public Inscripcion getInscripcionById(int id) {
        try {
            String query = sqlQueries.getProperty("get-inscripcion-by-id");

            Inscripcion inscripcion = jdbcTemplate.queryForObject(
                    query,
                    (rs, n) -> mapInscripcion(rs),
                    id
            );

            if (inscripcion != null) {
                List<Socio> socios = obtenerSociosPorInscripcion(id);
                inscripcion.setFamiliares(socios);
                inscripcion.recalcularCuota();
            }

            return inscripcion;

        } catch (DataAccessException e) {
            return null;
        }
    }

    /**
     * Inserta una nueva inscripción en la base de datos.
     *
     * @param inscripcion objeto {@link Inscripcion} a insertar
     * @return {@code true} si la inserción se realiza correctamente, {@code false} en caso contrario
     */
    public boolean addInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("insert-inscripcion");
            int result = jdbcTemplate.update(
                    query,
                    inscripcion.getDni(),
                    inscripcion.getTipo().name(),
                    inscripcion.getCuota()
            );

            if (result > 0) {
                Integer id = jdbcTemplate.queryForObject(
                        "SELECT LAST_INSERT_ID()",
                        Integer.class
                );
                inscripcion.setId(id);
                return true;
            }
            return false;

        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al insertar inscripción: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza los datos de una inscripción existente.
     *
     * @param inscripcion objeto {@link Inscripcion} con los datos actualizados
     * @return {@code true} si la actualización se realiza correctamente, {@code false} en caso contrario
     */
    public boolean updateInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("update-inscripcion");
            return jdbcTemplate.update(
                    query,
                    inscripcion.getTipo().name(),
                    inscripcion.getCuota(),
                    inscripcion.getId()
            ) > 0;

        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al actualizar inscripción: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina una inscripción del sistema a partir de su identificador.
     *
     * @param id identificador de la inscripción a eliminar
     * @return {@code true} si se elimina correctamente, {@code false} en caso contrario
     */
    public boolean deleteInscripcion(int id) {
        try {
            String query = sqlQueries.getProperty("delete-inscripcion");
            return jdbcTemplate.update(query, id) > 0;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al eliminar inscripción: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene los socios asociados a una inscripción concreta.
     *
     * @param idInscripcion identificador de la inscripción
     * @return lista de {@link Socio} asociados; lista vacía si no existen o ocurre un error
     */
    private List<Socio> obtenerSociosPorInscripcion(int idInscripcion) {
        try {
            String sql = sqlQueries.getProperty("listar-socios-por-inscripcion");
            return jdbcTemplate.query(
                    sql,
                    new SocioRowMapper(),
                    idInscripcion
            );
        } catch (DataAccessException e) {
            return List.of();
        }
    }

    /**
     * {@link RowMapper} encargado de mapear los socios familiares
     * asociados a una inscripción.
     */
    private static class SocioRowMapper implements RowMapper<Socio> {

        /**
         * Convierte una fila del {@link ResultSet} en un objeto {@link Socio}.
         *
         * @param rs     resultado de la consulta SQL
         * @param rowNum número de fila actual
         * @return objeto {@link Socio} con los datos mapeados
         * @throws SQLException si ocurre un error al acceder a los datos
         */
        @Override
        public Socio mapRow(ResultSet rs, int rowNum) throws SQLException {
            Socio s = new Socio();
            s.setDni(rs.getString("dni"));
            s.setNombre(rs.getString("nombre"));
            s.setApellidos(rs.getString("apellidos"));
            s.setDireccion(rs.getString("direccion"));
            s.setFechaNacimiento(
                    rs.getDate("fechaNacimiento") != null
                            ? rs.getDate("fechaNacimiento").toLocalDate()
                            : null
            );
            s.setFechaInscripcion(
                    rs.getDate("fechaInscripcion") != null
                            ? rs.getDate("fechaInscripcion").toLocalDate()
                            : null
            );
            s.setIdInscripcion(rs.getInt("idInscripcion"));
            return s;
        }
    }

    /**
     * Mapea los datos básicos de una inscripción a partir del {@link ResultSet}.
     *
     * @param rs resultado de la consulta SQL
     * @return objeto {@link Inscripcion} con los datos básicos
     * @throws SQLException si ocurre un error al acceder a los datos
     */
    private Inscripcion mapInscripcion(ResultSet rs) throws SQLException {
        Inscripcion i = new Inscripcion();
        i.setId(rs.getInt("id"));
        i.setDni(rs.getString("dni"));
        i.setTipo(TipoInscripcion.valueOf(rs.getString("tipo")));
        i.setCuota(rs.getDouble("cuota"));
        return i;
    }
}
