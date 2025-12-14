package es.uco.pw.practica1.model.repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Repositorio para gestionar la persistencia de los pasajeros de un alquiler.
 */
@Repository
public class PasajeroRepository extends AbstractRepository {
    /**
     * Constructor que inicializa el repositorio con la plantilla JDBC
     * y carga las consultas SQL desde el archivo de propiedades.
     *
     * @param jdbcTemplate La plantilla JDBC para la interacción con la base de datos.
     */
    public PasajeroRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Busca los DNIs de todos los pasajeros de un alquiler específico.
     *
     * @param idAlquiler El ID del alquiler.
     * @return Una lista de DNIs de los pasajeros.
     */
    public List<String> findDnisByAlquilerId(int idAlquiler) {
        try {
            String query = sqlQueries.getProperty("listar-pasajeros");
            return jdbcTemplate.queryForList(query, String.class, idAlquiler);
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al buscar pasajeros por ID de alquiler: " + e.getMessage());
            // Devolvemos una lista vacía en caso de error para evitar NullPointerExceptions
            return List.of();
        }
    }

    /**
     * Guarda la lista de pasajeros para un alquiler.
     *
     * @param idAlquiler El ID del alquiler al que pertenecen los pasajeros.
     * @param dnisPasajeros La lista de DNIs a guardar.
     */
    public void savePasajeros(int idAlquiler, List<String> dnisPasajeros) {
        // Si no hay pasajeros, no hacemos nada.
        if (dnisPasajeros == null || dnisPasajeros.isEmpty()) {
            return;
        }

        try {
            String query = sqlQueries.getProperty("insert-pasajero-alquiler");
            
            // MEJORA: Usamos batchUpdate para insertar todos los pasajeros en una sola operación.
            // Es mucho más eficiente que un bucle con múltiples llamadas a la BD.
            jdbcTemplate.batchUpdate(query, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps, int i) throws SQLException {
                    ps.setInt(1, idAlquiler);
                    ps.setString(2, dnisPasajeros.get(i));
                }

                @Override
                public int getBatchSize() {
                    return dnisPasajeros.size();
                }
            });
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al guardar pasajeros en lote: " + e.getMessage());
            // Podrías lanzar una excepción personalizada aquí si necesitas que la transacción falle.
        }
    }

    /**
     * Elimina todos los pasajeros asociados a un alquiler.
     * Esto es útil para actualizar la lista de pasajeros o al eliminar un alquiler.
     *
     * @param idAlquiler El ID del alquiler cuyos pasajeros se eliminarán.
     */
    public void deletePasajerosByAlquilerId(int idAlquiler) {
        try {
            String query = sqlQueries.getProperty("delete-pasajeros-by-alquiler-id");
            jdbcTemplate.update(query, idAlquiler);
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al eliminar pasajeros por ID de alquiler: " + e.getMessage());
        }
    }
}