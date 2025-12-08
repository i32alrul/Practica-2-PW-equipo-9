package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.patron.Patron;

@Repository
public class PatronRepository extends AbstractRepository {

    public PatronRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    public List<Patron> obtenerPatrones() {
        return jdbcTemplate.query(sqlQueries.getProperty("listar-patrones"),
                (rs, n) -> mapPatron(rs));
    }

    public Patron obtenerPatronPorDni(String dni) {
        try {
            return jdbcTemplate.queryForObject(sqlQueries.getProperty("get-patron-by-dni"),
                    new Object[]{dni}, (rs, n) -> mapPatron(rs));
        } catch (Exception e) {
            return null;
        }
    }

    public boolean addPatron(Patron p) {
        return jdbcTemplate.update(sqlQueries.getProperty("insert-patron"),
                p.getDni(), p.getNombre(), p.getApellidos(),
                Date.valueOf(p.getFechaNacimiento()),
                Date.valueOf(p.getExpiracionTituloPatron())) > 0;
    }

    public boolean eliminarPatron(String dni) {
        return jdbcTemplate.update(sqlQueries.getProperty("delete-patron"), dni) > 0;
    }

    public boolean existePatron(String dni) {
        Integer count = jdbcTemplate.queryForObject(
                sqlQueries.getProperty("existe-patron"),
                new Object[]{dni}, Integer.class);
        return count != null && count > 0;
    }

    private Patron mapPatron(ResultSet rs) throws SQLException {
        Patron p = new Patron();
        p.setDni(rs.getString("dni"));
        p.setNombre(rs.getString("nombre"));
        p.setApellidos(rs.getString("apellidos"));
        p.setFechaNacimiento(rs.getDate("fechaNacimiento").toLocalDate());
        p.setExpiracionTituloPatron(rs.getDate("expiracionTituloPatron").toLocalDate());
        return p;
    }

    public boolean actualizarPatron(Patron patron) {
        try {
            return jdbcTemplate.update(sqlQueries.getProperty("update-patron"),
                patron.getNombre(),
                patron.getApellidos(),
                java.sql.Date.valueOf(patron.getFechaNacimiento()),
                java.sql.Date.valueOf(patron.getExpiracionTituloPatron()),
                patron.getDni() // WHERE dni = ?
            ) > 0;
        } catch (DataAccessException e) { return false; }
    }
}
