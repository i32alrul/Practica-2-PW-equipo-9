package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;

@Repository
public class AlquilerRepository extends AbstractRepository {
    
    // Mantenemos esto por si tu configuración de Spring lo requiere, 
    // aunque la lógica SQL la haremos directa para asegurar que funciona.
    private final PasajeroRepository pasajeroRepository;

    public AlquilerRepository(JdbcTemplate jdbcTemplate, PasajeroRepository pasajeroRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.pasajeroRepository = pasajeroRepository;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * 🔥 MÉTODO CLAVE: Este RowMapper se encarga de convertir la fila de la BD a Objeto
     * y ADEMÁS busca los pasajeros asociados.
     */
    private RowMapper<Alquiler> getAlquilerRowMapper() {
        return new RowMapper<Alquiler>() {
            @Override
            public Alquiler mapRow(ResultSet rs, int rowNumber) throws SQLException {
                Alquiler alquiler = new Alquiler();
                alquiler.setId(rs.getInt("id"));
                alquiler.setTitular(rs.getString("titular"));
                alquiler.setDniSocio(rs.getString("dniSocio"));
                alquiler.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
                alquiler.setFechaInicio(rs.getDate("fechaInicio").toLocalDate());
                alquiler.setFechaFin(rs.getDate("fechaFin").toLocalDate());
                alquiler.setPrecio(rs.getDouble("precio"));

                // === AQUÍ ESTÁ LA SOLUCIÓN ===
                // Buscamos los pasajeros en la otra tabla y los metemos en la lista
                List<String> pasajeros = cargarPasajerosDeAlquiler(alquiler.getId());
                alquiler.setDnisPasajeros(pasajeros);
                
                return alquiler;
            }
        };
    }

    /**
     * Método auxiliar para buscar los DNIs de los pasajeros de un alquiler concreto.
     * Requiere que exista 'listar-pasajeros-por-alquiler' en sql.properties.
     */
    private List<String> cargarPasajerosDeAlquiler(int idAlquiler) {
        try {
            String query = sqlQueries.getProperty("listar-pasajeros-por-alquiler");
            if (query == null) return new ArrayList<>();

            return jdbcTemplate.query(query, new Object[]{idAlquiler}, (rs, rowNum) -> rs.getString("dniSocio"));
        } catch (Exception e) {
            System.err.println("⚠️ Error cargando pasajeros del alquiler " + idAlquiler + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Recupera todos los alquileres (incluyendo sus pasajeros).
     */
    public List<Alquiler> obtenerAlquileres() {
        try {
            String query = sqlQueries.getProperty("listar-alquileres");
            if (query != null) {
                // Usamos el Mapper inteligente que hemos creado arriba
                return jdbcTemplate.query(query, getAlquilerRowMapper());
            }
            return null;
        } catch (DataAccessException exception) {
            throw new RuntimeException("Error accessing rental data", exception);
        }
    }

    /**
     * Inserta alquiler y sus pasajeros.
     */
    public boolean addAlquiler(Alquiler alquiler) {
        try {
            String query = sqlQueries.getProperty("insert-alquiler");
            if (query == null) return false;

            GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
            int result = jdbcTemplate.update(con -> {
                java.sql.PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, alquiler.getTitular());
                ps.setString(2, alquiler.getDniSocio());
                ps.setString(3, alquiler.getMatriculaEmbarcacion());
                ps.setDate(4, Date.valueOf(alquiler.getFechaInicio()));
                ps.setDate(5, Date.valueOf(alquiler.getFechaFin()));
                ps.setDouble(6, alquiler.getPrecio());
                return ps;
            }, keyHolder);

            if (result > 0) {
                Number generatedId = keyHolder.getKey();
                if (generatedId != null) {
                    int idAlquiler = generatedId.intValue();
                    alquiler.setId(idAlquiler);

                    // Insertamos los pasajeros en la tabla secundaria
                    insertarPasajeros(idAlquiler, alquiler.getDnisPasajeros());
                }
                return true;
            }
            return false;
        } catch (DataAccessException exception) {
            throw new RuntimeException("Error inserting rental", exception);
        }
    }

    /**
     * Método auxiliar privado para guardar la lista de pasajeros
     */
    private void insertarPasajeros(int idAlquiler, List<String> dnis) {
        if (dnis == null || dnis.isEmpty()) return;

        String queryPasajero = sqlQueries.getProperty("insert-pasajero");
        if (queryPasajero == null) {
            System.err.println("❌ Error: No existe la query 'insert-pasajero'");
            return;
        }

        for (String dni : dnis) {
            jdbcTemplate.update(queryPasajero, idAlquiler, dni);
        }
    }

    // =======================================================
    // MÉTODOS P2 (Conservados intactos, solo actualizados al nuevo Mapper)
    // =======================================================

    public List<Alquiler> obtenerAlquileresPorFechaFin(String fechaFin) {
        try {
            String query = sqlQueries.getProperty("listar-alquileres-por-fecha-fin");
            if (query != null) {
                // Usamos el Mapper inteligente
                return jdbcTemplate.query(query, new Object[]{Date.valueOf(fechaFin)}, getAlquilerRowMapper());
            }
            return null;
        } catch (DataAccessException exception) {
            throw new RuntimeException("Error accessing rental data by end date", exception);
        }
    }

    public Alquiler obtenerAlquilerPorId(int id) {
        try {
            String query = sqlQueries.getProperty("listar-alquileres-por-id");
            if (query != null) {
                // Usamos el Mapper inteligente
                return jdbcTemplate.queryForObject(query, new Object[]{id}, getAlquilerRowMapper());
            }
            return null;
        } catch (DataAccessException exception) {
            throw new RuntimeException("Error accessing rental data by ID", exception);
        }
    }

    public List<Embarcacion> buscarDisponibles(String inicio, String fin) {
        try {
            String query = sqlQueries.getProperty("buscar-embaraciones-disponibles-por-fechas");
            if (query != null) {
                Date sqlDateInicio = Date.valueOf(inicio);
                Date sqlDateFin = Date.valueOf(fin);

                return jdbcTemplate.query(
                    query, 
                    new Object[]{sqlDateFin, sqlDateInicio}, 
                    new RowMapper<Embarcacion>() { 
                        @Override
                        public Embarcacion mapRow(ResultSet rs, int rowNumber) throws SQLException {
                            Embarcacion embarcacion = new Embarcacion();
                            embarcacion.setMatricula(rs.getString("matricula"));
                            embarcacion.setNombre(rs.getString("nombre"));
                            String tipoStr = rs.getString("tipo");
                            if (tipoStr != null) {
                                embarcacion.setTipo(TipoBarco.valueOf(tipoStr));
                            }
                            embarcacion.setDimensiones(rs.getInt("dimensiones")); 
                            embarcacion.setNumPlazas(rs.getInt("num_plazas"));
                            embarcacion.setPatron(rs.getString("patron")); 
                            return embarcacion;
                        }
                    }
                );
            }
            return null;
        } catch (DataAccessException exception) {
            throw new RuntimeException("Error accessing available boats", exception);
        }
    }
}