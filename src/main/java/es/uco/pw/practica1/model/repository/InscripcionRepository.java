package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;

/**
 * Repositorio encargado de gestionar la persistencia de Inscripciones.
 *
 * Proporciona operaciones CRUD sobre la tabla de inscripciones, incluyendo:
 * - Obtener todas las inscripciones.
 * - Insertar una inscripción.
 * - Consultar una inscripción por ID.
 * - Actualizar una inscripción existente.
 *
 * También integra la carga de familiares asociados a una inscripción.
 */
@Repository
public class InscripcionRepository extends AbstractRepository {

    /** Repositorio para recuperar familiares asociados a una inscripción. */
    private final SocioRepository socioRepository;

    /**
     * Constructor que inicializa la plantilla JDBC y el repositorio de socios.
     *
     * @param jdbcTemplate     JdbcTemplate para ejecutar consultas SQL.
     * @param socioRepository  Repositorio encargado de obtener familiares asociados.
     */
    public InscripcionRepository(JdbcTemplate jdbcTemplate, SocioRepository socioRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.socioRepository = socioRepository;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Recupera la lista completa de inscripciones almacenadas.
     *
     * @return Lista de inscripciones o null si la consulta no existe.
     */
    public List<Inscripcion> obtenerInscripciones() {
        try {
            String query = sqlQueries.getProperty("listar-inscripciones");

            if (query != null) {
                // Mapear cada fila del resultado a un objeto Inscripcion
                return jdbcTemplate.query(query, new RowMapper<Inscripcion>() {
                    @Override
                    public Inscripcion mapRow(ResultSet rs, int rowNum) throws SQLException {
                        return new Inscripcion(
                            TipoInscripcion.valueOf(rs.getString("tipo")),
                            rs.getString("dni"),
                            rs.getInt("id"),
                            rs.getDouble("cuota")
                        );
                    }
                });
            } else {
                System.err.println("❌ Query 'listar-inscripciones' no encontrada en sql.properties");
                return null;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al recuperar inscripciones: " + exception.getMessage());
            throw new RuntimeException("Error al acceder a los datos de inscripción", exception);
        }
    }

    /**
     * Inserta una nueva inscripción en la base de datos.
     *
     * Recupera automáticamente el ID generado mediante KeyHolder.
     *
     * @param inscripcion Inscripción a insertar.
     * @return true si la inserción fue exitosa.
     */
    public boolean addInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("insert-inscripcion");

            if (query != null) {
                KeyHolder keyHolder = new GeneratedKeyHolder();

                // Insertar usando PreparedStatement + recuperación de claves generadas
                int result = jdbcTemplate.update(connection -> {
                    PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, inscripcion.getDni());
                    ps.setString(2, inscripcion.getTipo().name());
                    ps.setDouble(3, inscripcion.getCuota());
                    return ps;
                }, keyHolder);

                if (result > 0) {
                    // Asignar ID generado a la inscripción
                    Number generatedId = keyHolder.getKey();
                    if (generatedId != null) {
                        inscripcion.setId(generatedId.intValue());
                    }
                    return true;
                }

                return false;

            } else {
                System.err.println("❌ Query 'insert-inscripcion' no encontrada en sql.properties");
                return false;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al insertar inscripción: " + exception.getMessage());
            throw new RuntimeException("Error al insertar inscripción", exception);
        }
    }

    /**
     * Obtiene una inscripción por su ID.
     *
     * Además:
     *  - Carga los familiares asociados desde socioRepository
     *  - Recalcula la cuota en función del número de familiares
     *
     * @param id ID de la inscripción.
     * @return Objeto Inscripcion o null si no existe.
     */
    public Inscripcion getInscripcionById(int id) {
        try {
            String query = sqlQueries.getProperty("listar-inscripcion-by-id");

            if (query != null) {
                // Mapear inscripción base
                Inscripcion inscripcion = jdbcTemplate.queryForObject(
                    query,
                    new Object[]{id},
                    (rs, rowNum) -> {
                        Inscripcion i = new Inscripcion();
                        i.setId(rs.getInt("id"));
                        i.setDni(rs.getString("dni"));
                        i.setTipo(TipoInscripcion.valueOf(rs.getString("tipo")));
                        i.setCuota(rs.getDouble("cuota"));
                        return i;
                    }
                );

                // Cargar familiares asociados a la inscripción
                inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));

                // Recalcular cuota según el tipo de inscripción y familiares
                inscripcion.recalcularCuota();

                return inscripcion;

            } else {
                System.err.println("❌ Query 'listar-inscripcion-by-id' no encontrada en sql.properties");
                return null;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al recuperar inscripción: " + exception.getMessage());
            throw new RuntimeException("Error al recuperar inscripción", exception);
        }
    }

    /**
     * Actualiza los datos de una inscripción existente.
     *
     * @param inscripcion Inscripción con los datos actualizados.
     * @return true si la actualización fue exitosa.
     */
    public boolean updateInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("update-inscripcion");

            if (query != null) {

                int result = jdbcTemplate.update(
                    query,
                    inscripcion.getDni(),
                    inscripcion.getTipo().name(),
                    inscripcion.getCuota(),  // cuota actualizada
                    inscripcion.getId()       // id para el WHERE
                );

                // Log informativo
                System.out.println("✅ Actualizando inscripción: ID=" + inscripcion.getId() +
                                   ", DNI=" + inscripcion.getDni() +
                                   ", Tipo=" + inscripcion.getTipo().name() +
                                   ", Cuota=" + inscripcion.getCuota());

                return result > 0;

            } else {
                System.err.println("❌ Query 'update-inscripcion' no encontrada en sql.properties");
                return false;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al actualizar inscripción: " + exception.getMessage());
            throw new RuntimeException("Error al actualizar inscripción", exception);
        }
    }
    public boolean deleteInscripcion(int id) {
    try {
        String query = sqlQueries.getProperty("delete-inscripcion");

        if (query != null) {
            int result = jdbcTemplate.update(query, id);
            return result > 0;
        } else {
            System.err.println("❌ Query 'delete-inscripcion' no encontrada en sql.properties");
            return false;
        }

    } catch (DataAccessException exception) {
        System.err.println("⚠️ Error al eliminar inscripción: " + exception.getMessage());
        throw new RuntimeException("Error al eliminar inscripción", exception);
    }
}
}
