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

/**
 * Repositorio para acceder y manipular los datos de socios en la base de datos.
 * <p>
 * Proporciona métodos para obtener, insertar, actualizar y eliminar socios,
 * así como para consultar por DNI o por ID de inscripción.
 * </p>
 */
@Repository
public class SocioRepository extends AbstractRepository {

    /**
     * Crea una nueva instancia de {@code SocioRepository} utilizando el {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC para ejecutar consultas SQL
     */
    public SocioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Obtiene la lista de todos los socios registrados.
     *
     * @return lista de {@link Socio} con todos los socios, o {@code null} si no se encuentra la query
     * @throws RuntimeException si ocurre un error de acceso a datos
     */
    public List<Socio> obtenerSocios() {
    try {
        String query = sqlQueries.getProperty("listar-socios");
        if (query != null) {
            return jdbcTemplate.query(query, new RowMapper<Socio>() {
                @Override
                public Socio mapRow(ResultSet rs, int rowNum) throws SQLException {

                    String dni = rs.getString("dni");
                    String nombre = rs.getString("nombre");
                    String apellidos = rs.getString("apellidos");

                    String direccion = rs.getString("direccion");
                    if (direccion == null) direccion = "";

                    LocalDate fechaNacimiento = null;
                    if (rs.getDate("fechaNacimiento") != null) {
                        fechaNacimiento = rs.getDate("fechaNacimiento").toLocalDate();
                    }

                    LocalDate fechaInscripcion = null;
                    if (rs.getDate("fechaInscripcion") != null) {
                        fechaInscripcion = rs.getDate("fechaInscripcion").toLocalDate();
                    }

                    Integer idInscripcion = rs.getObject("idInscripcion") != null ?
                                            rs.getInt("idInscripcion") : 0;

                    return new Socio(
                        dni,
                        nombre,
                        apellidos,
                        direccion,
                        fechaNacimiento,
                        fechaInscripcion,
                        idInscripcion
                    );
                }
            });
        } else {
            System.err.println("Query 'listar-socios' not found.");
            return null;
        }
    } catch (DataAccessException exception) {
        System.err.println("Unable to retrieve socios: " + exception.getMessage());
        throw new RuntimeException("Error accessing socio data", exception);
    }
}

    /**
     * Inserta un nuevo socio en la base de datos.
     *
     * @param socio el {@link Socio} a insertar
     * @return {@code true} si la inserción fue exitosa; {@code false} si la query no se encuentra
     * @throws RuntimeException si ocurre un error de acceso a datos
     */
    public boolean addSocio(Socio socio) {
        try {
            String query = sqlQueries.getProperty("insert-socio");

            if (query != null) {
                int result = jdbcTemplate.update(query,
                    socio.getDni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getIdInscripcion()
                );
                return result > 0;
            } else {
                System.err.println("Query 'insert-socio' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to insert socio: " + exception.getMessage());
            throw new RuntimeException("Error inserting socio", exception);
        }
    }

    /**
     * Actualiza los datos de un socio existente.
     *
     * @param socio el {@link Socio} con los datos actualizados
     * @return {@code true} si la actualización fue exitosa; {@code false} si la query no se encuentra
     * @throws RuntimeException si ocurre un error de acceso a datos
     */
    public boolean actualizarSocio(Socio socio) {
        try {
            String query = sqlQueries.getProperty("update-socio");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getIdInscripcion(),
                    socio.getDni()
                );
                return result > 0;
            } else {
                System.err.println("Query 'update-socio' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to update socio: " + exception.getMessage());
            throw new RuntimeException("Error updating socio", exception);
        }
    }

    /**
     * Elimina un socio por su DNI.
     *
     * @param dni el DNI del socio a eliminar
     * @return {@code true} si la eliminación fue exitosa; {@code false} si la query no se encuentra
     * @throws RuntimeException si ocurre un error de acceso a datos
     */
    public boolean eliminarSocio(String dni) {
        try {
            String query = sqlQueries.getProperty("delete-socio");
            if (query != null) {
                int result = jdbcTemplate.update(query, dni);
                return result > 0;
            } else {
                System.err.println("Query 'delete-socio' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to delete socio: " + exception.getMessage());
            throw new RuntimeException("Error deleting socio", exception);
        }
    }

    /**
     * Obtiene un socio por su DNI.
     *
     * @param dni el DNI del socio a buscar
     * @return el {@link Socio} encontrado, o {@code null} si no existe
     * @throws RuntimeException si ocurre un error de acceso a datos
     */
    public Socio obtenerSocioPorDni(String dni) {
        try {
            String query = sqlQueries.getProperty("obtener-socio-por-dni");

            return jdbcTemplate.queryForObject(query, new RowMapper<Socio>() {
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
            }, dni);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return null;
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve socio by DNI: " + exception.getMessage());
            throw new RuntimeException("Error accessing socio data", exception);
        }
    }

    /**
     * Obtiene la lista de socios asociados a una inscripción específica.
     *
     * @param idInscripcion el identificador de la inscripción
     * @return lista de {@link Socio} que tienen ese idInscripcion; lista vacía si ocurre un error
     */
    public List<Socio> getSociosByInscripcionId(int idInscripcion) {
    try {
        String query =
            "SELECT dni, nombre, apellidos, direccion, fechaNacimiento, fechaInscripcion, idInscripcion " +
            "FROM socio " +
            "WHERE idInscripcion = ? " +
            "ORDER BY fechaInscripcion ASC";   // Titular SIEMPRE tendrá la inscripción más antigua

        return jdbcTemplate.query(query, new Object[]{idInscripcion}, (rs, rowNum) -> 
            new Socio(
                rs.getString("dni"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getString("direccion"),
                rs.getDate("fechaNacimiento").toLocalDate(),
                rs.getDate("fechaInscripcion").toLocalDate(),
                rs.getInt("idInscripcion")
            )
        );

        } catch (DataAccessException e) {
            System.err.println("❌ Error obteniendo socios por idInscripcion: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    /**
     * Actualiza la inscripción asociada a un socio existente (vincula al familiar a otra inscripción).
     *
     * @param dni el DNI del socio a actualizar
     * @param idInscripcion el nuevo ID de inscripción
     * @return {@code true} si la actualización fue exitosa; {@code false} si no se encuentra la query
     * @throws RuntimeException si ocurre un error de acceso a datos
     */
    public boolean actualizarIdInscripcionPorDni(String dni, int idInscripcion) {
        try {
            String sql = "UPDATE socio SET idInscripcion = ? WHERE dni = ?";
            int result = jdbcTemplate.update(sql, idInscripcion, dni);
            return result > 0;
        } catch (DataAccessException exception) {
            System.err.println("Unable to update idInscripcion for socio: " + exception.getMessage());
            throw new RuntimeException("Error updating socio idInscripcion", exception);
        }
    }

}
