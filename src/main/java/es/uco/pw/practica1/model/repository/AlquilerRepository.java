package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;


/**
 * Repositorio encargado de gestionar las operaciones de acceso a datos relacionadas
 * con la entidad {@link Alquiler}. 
 *
 * <p>Proporciona métodos para recuperar todos los alquileres y para insertar nuevos
 * registros en la base de datos. Utiliza {@link JdbcTemplate} para la comunicación
 * con la base de datos y las consultas se cargan desde un archivo de propiedades.</p>
 *
 * <p>Extiende {@link AbstractRepository} para heredar la gestión común de consultas SQL
 * y la lógica de carga del fichero <code>sql.properties</code>.</p>
 */
@Repository
public class AlquilerRepository extends AbstractRepository {

    /**
     * Constructor que inicializa el repositorio con un {@link JdbcTemplate}.
     * Además, establece el archivo donde se encuentran las consultas SQL.
     *
     * @param jdbcTemplate Objeto utilizado para ejecutar consultas SQL.
     */
    public AlquilerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Recupera todos los alquileres almacenados en la base de datos.
     *
     * <p>Ejecuta la consulta SQL asociada a la clave <code>listar-alquileres</code>
     * en el archivo de propiedades SQL. Cada fila del resultado se mapea a un objeto
     * {@link Alquiler} mediante un {@link RowMapper} interno.</p>
     *
     * @return Lista de objetos {@link Alquiler} o {@code null} si la consulta no existe.
     * @throws RuntimeException Si ocurre un error al acceder a la base de datos.
     */
    public List<Alquiler> obtenerAlquileres() {
        try {
            String query = sqlQueries.getProperty("listar-alquileres");

            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<Alquiler>() {
                    @Override
                    public Alquiler mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        Alquiler alquiler = new Alquiler();
                        alquiler.setId(rs.getInt("id"));
                        alquiler.setTitular(rs.getString("titular"));
                        alquiler.setDniSocio(rs.getString("dniSocio"));
                        alquiler.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
                        alquiler.setFechaInicio(rs.getDate("fechaInicio").toLocalDate());
                        alquiler.setFechaFin(rs.getDate("fechaFin").toLocalDate());
                        alquiler.setNumPersonas(rs.getInt("numPersonas"));
                        alquiler.setPrecio(rs.getDouble("precio"));
                        return alquiler;
                    }
                });
            } else {
                System.err.println("❌ Query 'listar-alquileres' not found in sql.properties");
                return null;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Unable to retrieve rentals: " + exception.getMessage());
            throw new RuntimeException("Error accessing rental data", exception);
        }
    }

    /**
     * Inserta un nuevo alquiler en la base de datos.
     *
     * <p>Utiliza la consulta SQL asociada a la clave <code>insert-alquiler</code>
     * en el archivo de propiedades SQL. Envía los valores del objeto {@link Alquiler}
     * como parámetros de la consulta.</p>
     *
     * @param alquiler El objeto {@link Alquiler} que se desea insertar.
     * @return {@code true} si el alquiler fue insertado correctamente, {@code false} si no.
     * @throws RuntimeException Si ocurre un error durante la inserción en la base de datos.
     */
    public boolean addAlquiler(Alquiler alquiler) {
        try {
            String query = sqlQueries.getProperty("insert-alquiler");

            if (query != null) {

                int result = jdbcTemplate.update(
                    query,
                    alquiler.getTitular(),
                    alquiler.getDniSocio(),
                    alquiler.getMatriculaEmbarcacion(),
                    Date.valueOf(alquiler.getFechaInicio()),
                    Date.valueOf(alquiler.getFechaFin()),
                    alquiler.getNumPersonas(),
                    alquiler.getPrecio()
                );

                return result > 0;

            } else {
                System.err.println("❌ Query 'insert-alquiler' not found in sql.properties");
                return false;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Unable to insert rental: " + exception.getMessage());
            throw new RuntimeException("Error inserting rental", exception);
        }
    }

    


    //Nuevo en metodo para obtener alquileres por fecha fin P2
    public List<Alquiler> obtenerAlquileresPorFechaFin(String fechaFin) {
        try {
            String query = sqlQueries.getProperty("listar-alquileres-por-fecha-fin");

            if (query != null) {
                return jdbcTemplate.query(query, new Object[]{Date.valueOf(fechaFin)}, new RowMapper<Alquiler>() {
                    @Override
                    public Alquiler mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        Alquiler alquiler = new Alquiler();
                        alquiler.setId(rs.getInt("id"));
                        alquiler.setTitular(rs.getString("titular"));
                        alquiler.setDniSocio(rs.getString("dniSocio"));
                        alquiler.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
                        alquiler.setFechaInicio(rs.getDate("fechaInicio").toLocalDate());
                        alquiler.setFechaFin(rs.getDate("fechaFin").toLocalDate());
                        alquiler.setNumPersonas(rs.getInt("numPersonas"));
                        alquiler.setPrecio(rs.getDouble("precio"));
                        return alquiler;
                    }
                });
            } else {
                System.err.println("❌ Query 'listar-alquileres-por-fecha-fin' not found in sql.properties");
                return null;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Unable to retrieve rentals by end date: " + exception.getMessage());
            throw new RuntimeException("Error accessing rental data by end date", exception);
        }
    }

    //Nuevo en metodo para obtener alquileres por id P2
    public Alquiler obtenerAlquilerPorId(int id) {
        try {
            String query = sqlQueries.getProperty("listar-alquileres-por-id");

            if (query != null) {
                return jdbcTemplate.queryForObject(query, new Object[]{id}, new RowMapper<Alquiler>() {
                    @Override
                    public Alquiler mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        Alquiler alquiler = new Alquiler();
                        alquiler.setId(rs.getInt("id"));
                        alquiler.setTitular(rs.getString("titular"));
                        alquiler.setDniSocio(rs.getString("dniSocio"));
                        alquiler.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
                        alquiler.setFechaInicio(rs.getDate("fechaInicio").toLocalDate());
                        alquiler.setFechaFin(rs.getDate("fechaFin").toLocalDate());
                        alquiler.setNumPersonas(rs.getInt("numPersonas"));
                        alquiler.setPrecio(rs.getDouble("precio"));
                        return alquiler;
                    }
                });
            } else {
                System.err.println("❌ Query 'listar-alquileres-por-id' not found in sql.properties");
                return null;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Unable to retrieve rental by ID: " + exception.getMessage());
            throw new RuntimeException("Error accessing rental data by ID", exception);
        }
    }

    //Nuevo método para buscar embarcaciones disponibles por fechas P2
    public List<Embarcacion> buscarDisponibles(String inicio, String fin) { // 🚩 CAMBIO DE TIPO DE RETORNO
        try {
            String query = sqlQueries.getProperty("buscar-embaraciones-disponibles-por-fechas");

            if (query != null) {
                
                // Si la URL usa YYYY-MM-DD, esto funciona:
                Date sqlDateInicio = Date.valueOf(inicio);
                Date sqlDateFin = Date.valueOf(fin);

                return jdbcTemplate.query(
                    query, 
                    // 🚩 ¡IMPORTANTE! El orden de los parámetros DEBE coincidir con el SQL:
                    // El SQL es: ... WHERE fechaFin > ? AND fechaInicio < ?
                    new Object[]{sqlDateFin, sqlDateInicio}, 
                    new RowMapper<Embarcacion>() { 
                        @Override
                        public Embarcacion mapRow(ResultSet rs, int rowNumber) throws SQLException {
                            Embarcacion embarcacion = new Embarcacion();
                            embarcacion.setMatricula(rs.getString("matricula"));
                            embarcacion.setNombre(rs.getString("nombre"));
                            embarcacion.setTipo(TipoBarco.valueOf(rs.getString("tipo"))); 
                            embarcacion.setDimensiones(rs.getInt("dimensiones")); 
                            embarcacion.setNumPlazas(rs.getInt("num_plazas"));
                            embarcacion.setPatron(rs.getString("patron")); 
                            return embarcacion;
                        }
                    }
                );
            } else {
                System.err.println("❌ Query 'buscar-embaraciones-disponibles-por-fechas' not found in sql.properties");
                return null;
            }

        } catch (DataAccessException exception) {
            System.err.println("⚠️ Unable to retrieve available boats by dates: " + exception.getMessage());
            throw new RuntimeException("Error accessing available boats data by dates", exception);
        }
    }
    

    // Nuevo método para actualizar numPersonas y precio de un alquiler P2
    public int actualizarCosteYPlazas(int id, int nuevasPersonas, double nuevoPrecio) {
        try {
            String query = sqlQueries.getProperty("update-alquiler-coste-plazas");
            if (query != null) {
                // Ejecuta el UPDATE SQL
                return jdbcTemplate.update(query, nuevasPersonas, nuevoPrecio, id);
            }
            return 0;
        } catch (Exception e) {
            System.err.println("❌ Error actualizando alquiler: " + e.getMessage());
            return 0;
        }
    }

    //Nuevo metodo para eliminar alquiler P2
    // Añade este método en tu clase AlquilerRepository

    public boolean eliminarAlquiler(int id) {
        try {
            String query = sqlQueries.getProperty("delete-alquiler");
            if (query != null) {
                int filas = jdbcTemplate.update(query, id);
                return filas > 0;
            }
            return false;
        } catch (Exception e) {
            System.err.println("❌ Error eliminando alquiler: " + e.getMessage());
            return false;
        }
    }

}
