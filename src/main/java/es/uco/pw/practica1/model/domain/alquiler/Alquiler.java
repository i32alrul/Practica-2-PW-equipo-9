package es.uco.pw.practica1.model.domain.alquiler;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList; // Import necesario
import java.util.List;      // Import necesario

public class Alquiler {

    private int id;
    private String titular;
    private String dniSocio;
    private String matriculaEmbarcacion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private double precio;

    // === NUEVO CAMPO AGREGADO ===
    // Lista para transportar los DNIs de los pasajeros hasta el Repositorio.
    // Se inicializa vacía para evitar NullPointerException.
    private List<String> dnisPasajeros = new ArrayList<>();

    // Constructores

    public Alquiler() {
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getDniSocio() {
        return dniSocio;
    }

    public void setDniSocio(String dniSocio) {
        this.dniSocio = dniSocio;
    }

    public String getMatriculaEmbarcacion() {
        return matriculaEmbarcacion;
    }

    public void setMatriculaEmbarcacion(String matriculaEmbarcacion) {
        this.matriculaEmbarcacion = matriculaEmbarcacion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    // === NUEVOS GETTER Y SETTER PARA PASAJEROS ===
    
    public List<String> getDnisPasajeros() {
        return dnisPasajeros;
    }

    public void setDnisPasajeros(List<String> dnisPasajeros) {
        this.dnisPasajeros = dnisPasajeros;
    }

    // ============================================

    @Override
    public String toString() {
        return "Alquiler{" +
                "id=" + id +
                ", titular='" + titular + '\'' +
                ", dniSocio='" + dniSocio + '\'' +
                ", matriculaEmbarcacion='" + matriculaEmbarcacion + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", precio=" + precio +
                ", numPasajeros=" + (dnisPasajeros != null ? dnisPasajeros.size() : 0) + 
                '}';
    }

    /**
     * Calcula el precio del alquiler basándose en la duración.
     * <p>
     * La lógica es: (número de días de alquiler) * (precio base por día).
     * Se asume un precio base de 100€ por día.
     * </p>
     */
    public void calcularPrecio() {
        if (fechaInicio != null && fechaFin != null && !fechaFin.isBefore(fechaInicio)) {
            // Se cuentan los días de forma inclusiva. Un alquiler de un solo día (inicio=fin) cuenta como 1 día.
            long dias = ChronoUnit.DAYS.between(fechaInicio, fechaFin) + 1;
            double precioBasePorDia = 100.0; // Precio base de 100€ por día
            this.precio = dias * precioBasePorDia;
        } else {
            this.precio = 0.0; // Si las fechas no son válidas, el precio es 0.
        }
    }
}