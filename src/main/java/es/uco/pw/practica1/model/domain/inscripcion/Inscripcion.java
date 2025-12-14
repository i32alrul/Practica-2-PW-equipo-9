package es.uco.pw.practica1.model.domain.inscripcion;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

import es.uco.pw.practica1.model.domain.socio.Socio;

public class Inscripcion {

    private int id;
    private String dni; // DNI del titular
    private TipoInscripcion tipo;
    private double cuota;
    
    // Lista auxiliar para gestionar los miembros en memoria
    // (No se mapea directamente en el RowMapper básico, se rellena después)
    private List<Socio> familiares = new ArrayList<>();

    // --- Constructor vacío ---
    public Inscripcion() {}

    // --- Constructor Estándar ---
    public Inscripcion(int id, String dni, TipoInscripcion tipo, double cuota) {
        this.id = id;
        this.dni = dni;
        this.tipo = tipo;
        this.cuota = cuota;
    }

    // --- Constructor para Crear Nueva (Sin ID) ---
    public Inscripcion(TipoInscripcion tipo, String dni, int id, double cuota) {
        this.tipo = tipo;
        this.dni = dni;
        this.id = id;
        this.cuota = cuota;
    }

    // --- Getters y Setters Básicos ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public TipoInscripcion getTipo() { return tipo; }
    public void setTipo(TipoInscripcion tipo) { this.tipo = tipo; }

    public double getCuota() { return cuota; }
    public void setCuota(double cuota) { this.cuota = cuota; }

    // --- Gestión de Familiares ---
    public List<Socio> getFamiliares() { return familiares; }
    public void setFamiliares(List<Socio> familiares) { this.familiares = familiares; }

    // --- LÓGICA DE NEGOCIO ---

    /**
     * Calcula cuántos adultos (>= 18 años) hay en la inscripción.
     */
    public int getNumAdultos() {
        if (familiares == null || familiares.isEmpty()) return 0;
        int adultos = 0;
        for (Socio s : familiares) {
            if (esAdulto(s)) adultos++;
        }
        return adultos;
    }

    /**
     * Calcula cuántos menores (< 18 años) hay en la inscripción.
     */
    public int getNumMenores() {
        if (familiares == null || familiares.isEmpty()) return 0;
        int menores = 0;
        for (Socio s : familiares) {
            if (!esAdulto(s)) menores++;
        }
        return menores;
    }

    /**
     * Aplica las reglas de negocio para actualizar el precio.
     * - 1er adulto: 300€
     * - 2º adulto: +250€
     * - Hijos (<18): +100€ cada uno
     */
    public void recalcularCuota() {
        int adultos = 0;
        int hijos = 0;

        // Contamos a todos los miembros (incluyendo al titular si está en la lista)
        for (Socio s : familiares) {
            if (esAdulto(s)) adultos++;
            else hijos++;
        }

        // Si la lista de familiares no incluye al titular (depende de cómo la cargues),
        // deberíamos asumir al menos 1 adulto base. 
        // Asumiremos que la lista 'familiares' contiene a TODOS los vinculados.
        
        if (adultos == 0 && hijos == 0) {
            // Si está vacía, cobramos la cuota base individual
            this.cuota = 300.0;
            return;
        }

        double total = 0.0;
        
        // 1er Adulto
        if (adultos > 0) {
            total += 300.0;
            adultos--; // Ya hemos cobrado al primero
        }

        // 2o Adulto (Pareja)
        if (adultos > 0) {
            total += 250.0;
            adultos--; 
        }

        // Resto de adultos (si hubiera, aunque el enunciado no lo especifica, los tratamos como hijos o extra)
        // El enunciado dice: "más las cuotas reducidas de los hijos (100€)".
        // Asumiremos que cualquier extra paga 100 o que solo hay 2 adultos máx permitidos por lógica de negocio.
        // Sumamos los hijos:
        total += (hijos * 100.0);
        
        this.cuota = total;
    }

    private boolean esAdulto(Socio s) {
        return Period.between(s.getFechaNacimiento(), LocalDate.now()).getYears() >= 18;
    }

    @Override
    public String toString() {
        return "Inscripcion{id=" + id + ", dni='" + dni + "', tipo=" + tipo + ", cuota=" + cuota + "}";
    }
}