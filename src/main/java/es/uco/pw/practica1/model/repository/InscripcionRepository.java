package es.uco.pw.practica1.model.repository;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;

@Repository
public class InscripcionRepository extends AbstractRepository {

    public InscripcionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    public List<Inscripcion> obtenerInscripciones() {
        try {
            String query = sqlQueries.getProperty("listar-inscripciones");
            return jdbcTemplate.query(query, (rs, n) -> mapInscripcion(rs));
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al obtener inscripciones: " + e.getMessage());
            return List.of();
        }
    }

    public boolean addInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("insert-inscripcion");
            int result = jdbcTemplate.update(query,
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

    public Inscripcion getInscripcionById(int id) {
        try {
            String query = sqlQueries.getProperty("listar-inscripcion-by-id");
            return jdbcTemplate.queryForObject(query, (rs, n) -> mapInscripcion(rs), id);
        } catch (DataAccessException e) {
            return null;
        }
    }

    public boolean updateInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("update-inscripcion");
            return jdbcTemplate.update(query,
                    inscripcion.getDni(),
                    inscripcion.getTipo().name(),
                    inscripcion.getCuota(),
                    inscripcion.getId()
            ) > 0;

        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al actualizar inscripción: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteInscripcion(int id) {
        try {
            String query = sqlQueries.getProperty("delete-inscripcion");
            return jdbcTemplate.update(query, id) > 0;
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al eliminar inscripción: " + e.getMessage());
            return false;
        }
    }

    private Inscripcion mapInscripcion(java.sql.ResultSet rs) throws java.sql.SQLException {
        Inscripcion i = new Inscripcion();
        i.setId(rs.getInt("id"));
        i.setDni(rs.getString("dni"));
        i.setTipo(TipoInscripcion.valueOf(rs.getString("tipo")));
        i.setCuota(rs.getDouble("cuota"));
        return i;
    }
}
