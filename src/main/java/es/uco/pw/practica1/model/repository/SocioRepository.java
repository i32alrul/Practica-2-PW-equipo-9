package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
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

    public List<Socio> obtenerSocios() {
        try {
            return jdbcTemplate.query(sqlQueries.getProperty("listar-socios"), new SocioRowMapper());
        } catch (DataAccessException e) { return List.of(); }
    }

    public Socio obtenerSocioPorDni(String dni) {
        try {
            String query = sqlQueries.getProperty("obtener-socio-por-dni");
            return jdbcTemplate.queryForObject(query, new SocioRowMapper(), dni);
        } catch (DataAccessException e) { return null; }
    }

    public boolean addSocio(Socio socio) {
        try {
            return jdbcTemplate.update(sqlQueries.getProperty("insert-socio"),
                    socio.getDni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getIdInscripcion()
            ) > 0;
        } catch (DataAccessException e) { return false; }
    }

    // --- MÉTODOS NUEVOS PARA COMPLETAR EL REST CONTROLLER ---

    public boolean actualizarSocio(Socio socio) {
        try {
            return jdbcTemplate.update(sqlQueries.getProperty("update-socio"),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getIdInscripcion(),
                    socio.getDni() // WHERE dni = ?
            ) > 0;
        } catch (DataAccessException e) { return false; }
    }

    public boolean eliminarSocio(String dni) {
        try {
            return jdbcTemplate.update(sqlQueries.getProperty("delete-socio"), dni) > 0;
        } catch (DataAccessException e) { return false; }
    }
    /**
     * Obtiene todos los socios vinculados a una inscripción.
     */
    public List<Socio> getSociosByInscripcionId(int idInscripcion) {
        try {
            return jdbcTemplate.query(
                sqlQueries.getProperty("listar-socios-por-inscripcion"), 
                new SocioRowMapper(), 
                idInscripcion
            );
        } catch (DataAccessException e) { return List.of(); }
    }

    /**
     * Actualiza el ID de inscripción de un socio (para vincular o desvincular).
     * Si idInscripcion es 0 o null, lo desvincula (set null).
     */
    public boolean actualizarIdInscripcionPorDni(String dni, Integer idInscripcion) {
        try {
            // Si el ID es 0, lo tratamos como NULL en la base de datos
            Object valorId = (idInscripcion == null || idInscripcion == 0) ? null : idInscripcion;
            
            return jdbcTemplate.update(
                sqlQueries.getProperty("update-id-inscripcion-socio"), 
                valorId, 
                dni
            ) > 0;
        } catch (DataAccessException e) { return false; }
    }
}