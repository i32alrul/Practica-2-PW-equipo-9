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

    /** Obtener todos los socios */
    public List<Socio> obtenerSocios() {
        return jdbcTemplate.query(
                sqlQueries.getProperty("listar-socios"), new SocioRowMapper());
    }

    /** Buscar socio por DNI */
    public Socio obtenerSocioPorDni(String dni) {
        try {
            String query = sqlQueries.getProperty("buscar-socio-por-dni");
            return jdbcTemplate.queryForObject(query, new SocioRowMapper(), dni);
        } catch (Exception e) {
            return null;
        }
    }

    /** Insertar nuevo socio */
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

    /** Actualizar datos */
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

    /** Eliminar socio */
    public boolean eliminarSocio(String dni) {
        return jdbcTemplate.update(sqlQueries.getProperty("delete-socio"), dni) > 0;
    }

    /** Obtener socios relacionados a una inscripción */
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

    /** Cambiar inscripción de un socio */
    public boolean actualizarIdInscripcionPorDni(String dni, Integer idInscripcion) {
        Object valor = (idInscripcion == null || idInscripcion == 0) ? null : idInscripcion;
        return jdbcTemplate.update(
                sqlQueries.getProperty("update-id-inscripcion-socio"),
                valor,
                dni
        ) > 0;
    }
}
