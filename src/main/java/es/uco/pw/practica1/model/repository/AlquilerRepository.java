package es.uco.pw.practica1.model.repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
//import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco; // Asegúrate de tener este Enum
/**
 * Repositorio para gestionar la persistencia de los alquileres de embarcaciones.
 * <p>
 * Proporciona métodos para crear, leer, actualizar y eliminar alquileres,
 * así como funcionalidades para buscar embarcaciones disponibles y validar
 * la capacidad de las mismas.
 * </p>
 */
@Repository
public class AlquilerRepository extends AbstractRepository {

    /**
     * Constructor que inicializa el repositorio con la plantilla JDBC
     * y carga las consultas SQL desde el archivo de propiedades.
     *
     * @param jdbcTemplate La plantilla JDBC para la interacción con la base de datos.
     */
    public AlquilerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Mapea una fila del {@link ResultSet} a un objeto {@link Alquiler}.
     */
    private static class AlquilerRowMapper implements RowMapper<Alquiler> {
        @Override
        public Alquiler mapRow(ResultSet rs, int rowNum) throws SQLException {
            Alquiler alquiler = new Alquiler();
            alquiler.setId(rs.getInt("id"));
            alquiler.setDniSocio(rs.getString("dniSocio"));
            alquiler.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
            alquiler.setFechaInicio(rs.getDate("fechaInicio") != null ? rs.getDate("fechaInicio").toLocalDate() : null);
            alquiler.setFechaFin(rs.getDate("fechaFin") != null ? rs.getDate("fechaFin").toLocalDate() : null);
            alquiler.setPrecio(rs.getDouble("precio"));
            return alquiler;
        }
    }

    // --- MÉTODOS DE LECTURA ---

    /**
     * Obtiene la lista completa de todos los alquileres, incluyendo sus pasajeros.
     *
     * @return Una lista de objetos {@link Alquiler}. Devuelve una lista vacía si ocurre un error.
     */
    public List<Alquiler> obtenerAlquileres() {
    try {
        List<Alquiler> lista = jdbcTemplate.query(
            sqlQueries.getProperty("listar-alquileres"),
            new AlquilerRowMapper()
        );

        String sqlPasajeros = sqlQueries.getProperty("listar-pasajeros");

        for (Alquiler a : lista) {
            List<String> pasajeros =
                jdbcTemplate.queryForList(sqlPasajeros, String.class, a.getId());
            a.setPasajeros(pasajeros);
        }

        return lista;

    } catch (DataAccessException e) {
        return List.of();
    }
}

    /**
     * Obtiene un alquiler específico por su ID, incluyendo sus pasajeros.
     *
     * @param id El ID del alquiler a buscar.
     * @return El objeto {@link Alquiler} si se encuentra, o {@code null} en caso contrario.
     */
    public Alquiler obtenerAlquilerPorId(int id) {
        try {
            // 1. Recuperamos los datos de la tabla ALQUILER
            Alquiler alquiler = jdbcTemplate.queryForObject(
                sqlQueries.getProperty("listar-alquileres-por-id"), 
                new AlquilerRowMapper(), 
                id
            );

            // 2. Recuperamos los PASAJEROS asociados 
            if (alquiler != null) {
                String sqlPasajeros = sqlQueries.getProperty("listar-pasajeros");
                // jdbcTemplate.queryForList saca una lista de Strings directamente
                List<String> listaPasajeros = jdbcTemplate.queryForList(sqlPasajeros, String.class, id);
                
                alquiler.setPasajeros(listaPasajeros);
            }

            return alquiler;

        } catch (DataAccessException e) { 
            return null; 
        }
    }

    /**
     * Obtiene una lista de alquileres que finalizan en una fecha específica.
     *
     * @param fechaFin La fecha de finalización en formato "YYYY-MM-DD".
     * @return Una lista de objetos {@link Alquiler}.
     */
    public List<Alquiler> obtenerAlquileresPorFechaFin(String fechaFin) {
        try {
            return jdbcTemplate.query(
                sqlQueries.getProperty("listar-alquileres-por-fecha-fin"), 
                new AlquilerRowMapper(), 
                java.sql.Date.valueOf(fechaFin)
            );
        } catch (DataAccessException e) { return List.of(); }
    }

    // --- MÉTODOS DE ESCRITURA ---
    // ==========================================
    //  MÉTODO ADD ALQUILER MODIFICADO
    // ==========================================
    
    /**
     * Añade un nuevo alquiler a la base de datos.
     * <p>
     * Antes de insertar, valida que el número total de personas (socio + pasajeros)
     * no exceda la capacidad de la embarcación. Si la inserción del alquiler es exitosa,
     * guarda también la lista de pasajeros asociados.
     * </p>
     * @param alquiler El objeto {@link Alquiler} a insertar.
     * @return {@code true} si el alquiler y los pasajeros se guardaron correctamente, {@code false} en caso contrario.
     */
    public boolean addAlquiler(Alquiler alquiler) {
        // 1. Calcular total de personas (Socio titular + lista de pasajeros)
        int totalPersonas = 1; // Contamos al socio titular
        if (alquiler.getPasajeros() != null) {
            totalPersonas += alquiler.getPasajeros().size();
        }

        // 2. Validar capacidad antes de insertar
        if (!validarCapacidadEmbarcacion(alquiler.getMatriculaEmbarcacion(), totalPersonas)) {
            System.out.println("ERROR: El número de pasajeros (" + totalPersonas + ") excede la capacidad del barco.");
            return false; // Cancelamos la operación
        }

        // 3. Insertar el Alquiler
        try {
            int filasAfectadas = jdbcTemplate.update(
                sqlQueries.getProperty("insert-alquiler"),
                alquiler.getDniSocio(),
                alquiler.getMatriculaEmbarcacion(),
                Date.valueOf(alquiler.getFechaInicio()),
                Date.valueOf(alquiler.getFechaFin()),
                alquiler.getPrecio()
            );

            // 4. Si se creó el alquiler, guardamos los pasajeros
            if (filasAfectadas > 0 && alquiler.getPasajeros() != null && !alquiler.getPasajeros().isEmpty()) {
                // Recuperamos el ID generado automáticamente
                int idAlquilerGenerado = obtenerUltimoIdInsertado();
                guardarPasajeros(idAlquilerGenerado, alquiler.getPasajeros());
            }

            return filasAfectadas > 0;

        } catch (DataAccessException e) { 
            e.printStackTrace();
            return false; 
        }
    }

    /**
     * Elimina un alquiler de la base de datos por su ID.
     *
     * @param id El ID del alquiler a eliminar.
     * @return {@code true} si se eliminó correctamente, {@code false} en caso contrario.
     */
    public boolean deleteAlquiler(int id) {
        try {
            return jdbcTemplate.update(sqlQueries.getProperty("delete-alquiler"), id) > 0;
        } catch (DataAccessException e) { return false; }
    }

    /**
     * Busca embarcaciones que no tienen alquileres que se solapen con un rango de fechas dado.
     *
     * @param inicio La fecha de inicio del rango en formato "YYYY-MM-DD".
     * @param fin La fecha de fin del rango en formato "YYYY-MM-DD".
     * @return Una lista de {@link Embarcacion} disponibles.
     */
    public List<Embarcacion> buscarDisponibles(String inicio, String fin) {
        try {
            String query = sqlQueries.getProperty("buscar-embarcaciones-disponibles-por-fechas");
            return jdbcTemplate.query(query, new RowMapper<Embarcacion>() {
                @Override
                public Embarcacion mapRow(ResultSet rs, int rowNum) throws SQLException {
                    Embarcacion e = new Embarcacion();
                    e.setMatricula(rs.getString("matricula"));
                    e.setNombre(rs.getString("nombre"));
                    // Conversión segura del tipo de barco ya que es un Enum con todo mayúsculas
                    String tipoString = rs.getString("tipo");
                    if (tipoString != null) {
                        try {
                            e.setTipo(TipoBarco.valueOf(tipoString.toUpperCase()));
                        } catch (IllegalArgumentException ex) {
                            System.err.println("Error al convertir tipo barco: " + tipoString);
                            e.setTipo(null); 
                        }
                    }                    
                    e.setDimensiones(rs.getInt("dimensiones"));
                    e.setNumPlazas(rs.getInt("num_plazas"));
                    e.setPatron(rs.getString("patron"));
                    return e;
                }
            }, Date.valueOf(fin), Date.valueOf(inicio)); // SQL: fin > ? AND inicio < ?
        } catch (DataAccessException e) { return List.of(); }
    }

    /**
     * Comprueba si una embarcación específica ya está ocupada (alquilada) en un rango de fechas.
     *
     * @param matricula La matrícula de la embarcación.
     * @param inicio La fecha de inicio del rango.
     * @param fin La fecha de fin del rango.
     * @return {@code true} si la embarcación está ocupada, {@code false} en caso contrario.
     */
    public boolean embarcacionOcupadaEnFechas(String matricula, LocalDate inicio, LocalDate fin) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                sqlQueries.getProperty("alquiler-ocupado-fechas"),
                Integer.class,
                matricula,
                Date.valueOf(inicio),
                Date.valueOf(fin)
            );

            return count != null && count > 0;

        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Obtiene el ID del último alquiler insertado en la base de datos.
     * <p>Este método es una solución para bases de datos que no devuelven el ID autogenerado
     * fácilmente tras una inserción, como HSQLDB en ciertas configuraciones.</p>
     * @return El ID más alto de la tabla 'alquiler', o 0 si no hay alquileres o ocurre un error.
     */
    public int obtenerUltimoIdInsertado() {
        try {
            // Opción segura: Buscar el ID más alto
            String query = "SELECT MAX(id) FROM alquiler";
            Integer id = jdbcTemplate.queryForObject(query, Integer.class);
            return id != null ? id : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    // ==========================================
    //  NUEVOS MÉTODOS DE VALIDACIÓN Y GUARDADO
    // ==========================================

    /**
     * Valida si el número total de personas cabe en la embarcación.
     *
     * @param matricula La matrícula de la embarcación a comprobar.
     * @param totalPersonas El número total de personas (socio + pasajeros).
     * @return {@code true} si la capacidad es suficiente, {@code false} en caso contrario.
     */
    public boolean validarCapacidadEmbarcacion(String matricula, int totalPersonas) {
        try {
            // Buscamos la query en el fichero properties
            String sql = sqlQueries.getProperty("obtener-plazas-embarcacion"); 
            
            Integer numPlazas = jdbcTemplate.queryForObject(sql, Integer.class, matricula);

            if (numPlazas == null) return false; // Si no encuentra el barco

            return totalPersonas <= numPlazas;

        } catch (DataAccessException e) {
            System.err.println("Error validando capacidad: " + e.getMessage());
            return false;
        }
    }

    /**
     * Guarda la lista de DNIs de los pasajeros en la tabla 'pasajeros', asociándolos a un alquiler.
     * <p>Este método realiza inserciones individuales y captura errores si un DNI de pasajero
     * no existe como socio, permitiendo que el resto de pasajeros se inserte.</p>
     * @param idAlquiler El ID del alquiler al que se asocian los pasajeros.
     * @param dnisPasajeros La lista de DNIs de los pasajeros.
     */
    private void guardarPasajeros(int idAlquiler, List<String> dnisPasajeros) {
        String sqlInsert = sqlQueries.getProperty("insert-pasajero");
        
        for (String dni : dnisPasajeros) {
            try {
                jdbcTemplate.update(sqlInsert, idAlquiler, dni);
            } catch (DataAccessException e) {
                System.err.println("Error al insertar pasajero " + dni + ": " + e.getMessage());
                // Esto pasa si el DNI del pasajero no existe en la tabla SOCIO
            }
        }
    }
    // ==========================================
    //  MÉTODO PARA ACTUALIZAR PRECIO
    // ==========================================
    /**
     * Actualiza el precio de un alquiler existente.
     *
     * @param id El ID del alquiler a actualizar.
     * @param nuevoPrecio El nuevo precio a establecer.
     * @return {@code true} si la actualización fue exitosa, {@code false} en caso contrario.
     */
    public boolean actualizarPrecioAlquiler(int id, double nuevoPrecio) {
        try {
            // Busca la query 'update-alquiler-precio' en sql.properties
            String sql = sqlQueries.getProperty("update-alquiler-precio");
            
            // Ejecuta el UPDATE: UPDATE alquiler SET precio = ? WHERE id = ?
            return jdbcTemplate.update(sql, nuevoPrecio, id) > 0;
            
        } catch (DataAccessException e) {
            System.err.println("Error actualizando precio del alquiler " + id + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene el número de plazas (capacidad) de una embarcación específica.
     *
     * @param matricula La matrícula de la embarcación.
     * @return El número de plazas, o 0 si la embarcación no se encuentra o hay un error.
     */
    public int obtenerCapacidadBarco(String matricula) {
        try {
            String sql = sqlQueries.getProperty("obtener-plazas-embarcacion");
            return jdbcTemplate.queryForObject(sql, Integer.class, matricula);
        } catch (Exception e) {
            return 0; 
        }
    }

    /**
     * Obtiene una lista de alquileres cuya fecha de inicio es posterior o igual a la fecha dada.
     *
     * @param fecha La fecha de referencia en formato "YYYY-MM-DD".
     * @return Una lista de {@link Alquiler} futuros, incluyendo sus pasajeros.
     */
    public List<Alquiler> obtenerAlquileresFuturos(String fecha) {
    try {
        List<Alquiler> lista = jdbcTemplate.query(
            sqlQueries.getProperty("listar-alquileres-futuros"),
            new AlquilerRowMapper(),
            java.sql.Date.valueOf(fecha)
        );

        // Cargar pasajeros para cada alquiler
        String sqlPasajeros = sqlQueries.getProperty("listar-pasajeros");

        for (Alquiler a : lista) {
            List<String> pasajeros = jdbcTemplate.queryForList(sqlPasajeros, String.class, a.getId());
            a.setPasajeros(pasajeros);
        }

        return lista;

    } catch (DataAccessException e) {
        return List.of();
    }
}


}