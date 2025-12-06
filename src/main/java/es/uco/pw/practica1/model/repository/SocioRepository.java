package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import es.uco.pw.practica1.model.domain.socio.Socio;

@Repository
public class SocioRepository extends AbstractRepository {

    public SocioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    public List<Socio> obtenerSocios() {
        try {
            String query = sqlQueries.getProperty("listar-socios");
            return jdbcTemplate.query(query, new SocioRowMapper());
        } catch (DataAccessException e) {
            throw new RuntimeException("Error retrieving socios", e);
        }
    }

    public boolean addSocio(Socio socio) {
        try {
            String query = sqlQueries.getProperty("insert-socio");
            return jdbcTemplate.update(
                    query,
                    socio.getDni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getIdInscripcion()
            ) > 0;
        } catch (DataAccessException e) {
            throw new RuntimeException("Error inserting socio", e);
        }
    }

    private static class SocioRowMapper implements RowMapper<Socio> {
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
}
