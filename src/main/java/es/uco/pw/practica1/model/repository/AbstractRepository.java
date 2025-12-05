package es.uco.pw.practica1.model.repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Clase abstracta base para todos los repositorios del sistema.
 *
 * <p>Proporciona la estructura y funcionalidad común para trabajar con
 * un archivo de propiedades que contiene consultas SQL, permitiendo así
 * centralizar la gestión de dichas consultas.</p>
 *
 * <p>Las clases que extienden este repositorio deben asignar
 * el nombre del archivo SQL mediante {@link #setSQLQueriesFileName(String)}
 * para que las consultas sean cargadas automáticamente.</p>
 *
 * <p>Incluye un {@link JdbcTemplate} para facilitar las operaciones con la base de datos.</p>
 * 
 * @author tu_nombre
 */
public abstract class AbstractRepository {

    /** Plantilla JDBC utilizada para ejecutar consultas SQL. */
    protected JdbcTemplate jdbcTemplate;

    /** Propiedades que almacenan las consultas SQL cargadas desde un archivo. */
    protected Properties sqlQueries;

    /** Nombre del archivo .properties que contiene las consultas SQL. */
    protected String sqlQueriesFileName;

    /**
     * Establece el nombre del archivo de propiedades que contiene las consultas SQL,
     * e inicia la carga del mismo.
     *
     * @param sqlQueriesFileName Nombre del archivo ubicado en <code>resources/</code>.
     */
    public void setSQLQueriesFileName(String sqlQueriesFileName) {
        this.sqlQueriesFileName = sqlQueriesFileName;
        createProperties();
    }

    /**
     * Carga las consultas SQL desde el archivo de propiedades especificado.
     *
     * <p>Este método es llamado automáticamente al establecerse el nombre
     * del archivo mediante {@link #setSQLQueriesFileName(String)}.</p>
     *
     * <p>Si el archivo no se encuentra o no puede leerse, se muestra un mensaje
     * de error por consola.</p>
     */
    private void createProperties() {
        sqlQueries = new Properties();

        try (InputStream inputStream =
                     getClass().getClassLoader().getResourceAsStream(sqlQueriesFileName)) {

            if (inputStream != null) {
                sqlQueries.load(inputStream);
                // System.out.println(" SQL properties loaded successfully: " + sqlQueriesFileName); // Opcional: se puede comentar para limpiar la consola
            } else {
                // Si el archivo no se encuentra, es un error crítico. Lanzamos una excepción.
                String errorMessage = "Could not find " + sqlQueriesFileName + " in resources folder. Check the path.";
                System.err.println("❌ " + errorMessage);
                throw new IOException(errorMessage);
            }

        } catch (IOException e) {
            throw new RuntimeException("Fatal error: Could not load SQL queries from " + sqlQueriesFileName, e);
        }
    }
}
