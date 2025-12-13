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

@Repository
public class InscripcionRepository extends AbstractRepository {

    public InscripcionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    // =====================================================
    // GET TODAS LAS INSCRIPCIONES (COMPLETAS)
    // =====================================================
    public List<Inscripcion> obtenerInscripciones() {
        try {
            String query = sqlQueries.getProperty("listar-inscripciones");
            List<Inscripcion> lista = jdbcTemplate.query(query, (rs, n) -> mapInscripcion(rs));

            // 🔹 Cargar socios + recalcular cuota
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

    // =====================================================
    // GET INSCRIPCIÓN POR ID (COMPLETA)
    // =====================================================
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

    // =====================================================
    // INSERT INSCRIPCIÓN
    // =====================================================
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
                Integer id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
                inscripcion.setId(id);
                return true;
            }
            return false;

        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al insertar inscripción: " + e.getMessage());
            return false;
        }
    }

    // =====================================================
    // UPDATE INSCRIPCIÓN
    // =====================================================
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

    // =====================================================
    // DELETE INSCRIPCIÓN
    // =====================================================
    public boolean deleteInscripcion(int id) {
        try {
            String query = sqlQueries.getProperty("delete-inscripcion");
            return jdbcTemplate.update(query, id) > 0;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al eliminar inscripción: " + e.getMessage());
            return false;
        }
    }

    // =====================================================
    // =====================================================
    private List<Socio> obtenerSociosPorInscripcion(int idInscripcion) {
        try {
            String sql = sqlQueries.getProperty("listar-socios-por-inscripcion");
            return jdbcTemplate.query(sql, new SocioRowMapper(), idInscripcion);
        } catch (DataAccessException e) {
            return List.of();
        }
    }

    // =====================================================
    // ROW MAPPER SOCIO (PARA FAMILIARES)
    // =====================================================
    private static class SocioRowMapper implements RowMapper<Socio> {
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

    // =====================================================
    // MAP INSCRIPCIÓN BÁSICA
    // =====================================================
    private Inscripcion mapInscripcion(ResultSet rs) throws SQLException {
        Inscripcion i = new Inscripcion();
        i.setId(rs.getInt("id"));
        i.setDni(rs.getString("dni"));
        i.setTipo(TipoInscripcion.valueOf(rs.getString("tipo")));
        i.setCuota(rs.getDouble("cuota"));
        return i;
    }
}
