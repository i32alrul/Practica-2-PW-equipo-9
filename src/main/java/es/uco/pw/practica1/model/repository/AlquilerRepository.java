package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;

@Repository
public class AlquilerRepository extends AbstractRepository {

    public AlquilerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * RowMapper reutilizable para convertir filas de la base de datos en objetos Alquiler.
     */
    private static class AlquilerRowMapper implements RowMapper<Alquiler> {
        @Override
        public Alquiler mapRow(ResultSet rs, int rowNum) throws SQLException {
            Alquiler alquiler = new Alquiler();
            alquiler.setId(rs.getInt("id"));
            alquiler.setDniSocio(rs.getString("dniSocio"));
            alquiler.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
            // Manejo seguro de fechas que podrían ser nulas
            alquiler.setFechaInicio(rs.getDate("fechaInicio") != null ? rs.getDate("fechaInicio").toLocalDate() : null);
            alquiler.setFechaFin(rs.getDate("fechaFin") != null ? rs.getDate("fechaFin").toLocalDate() : null);
            alquiler.setPrecio(rs.getDouble("precio"));
            return alquiler;
        }
    }

    public List<Alquiler> obtenerAlquileres() {
        try {
            String query = sqlQueries.getProperty("listar-alquileres");
            if (query == null) {
                System.err.println("❌ Query 'listar-alquileres' no encontrada en sql.properties");
                return List.of();
            }
            return jdbcTemplate.query(query, new AlquilerRowMapper());
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al obtener alquileres: " + exception.getMessage());
            throw new RuntimeException("Error al acceder a los datos de alquileres", exception);
        }
    }

    public boolean addAlquiler(Alquiler alquiler) {
        try {
            String query = sqlQueries.getProperty("insert-alquiler");
            if (query == null) {
                System.err.println("❌ Query 'insert-alquiler' no encontrada en sql.properties");
                return false;
            }
            
            int result = jdbcTemplate.update(
                query,
                alquiler.getDniSocio(),
                alquiler.getMatriculaEmbarcacion(),
                // Convertir LocalDate a java.sql.Date de forma segura
                alquiler.getFechaInicio() != null ? Date.valueOf(alquiler.getFechaInicio()) : null,
                alquiler.getFechaFin() != null ? Date.valueOf(alquiler.getFechaFin()) : null,
                alquiler.getPrecio()
            );

            return result > 0;

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al insertar alquiler: " + exception.getMessage());
            // Devolver false en lugar de lanzar una excepción es más limpio para un método booleano.
            return false;
        }
    }
}
