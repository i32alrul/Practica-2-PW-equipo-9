package es.uco.pw.practica1.model.domain.alquiler;

import java.time.LocalDate;

public class Alquiler {

    private int id;
    private String titular;
    private String dniSocio;
    private String matriculaEmbarcacion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private int numPersonas;
    private double precio;

    //  Constructor vacío (necesario para Spring/Thymeleaf)
    public Alquiler() {}

    //  Constructor completo
    public Alquiler(int id, String titular, String dniSocio, String matriculaEmbarcacion,
                    LocalDate fechaInicio, LocalDate fechaFin, int numPersonas) {
        this.id = id;
        this.titular = titular;
        this.dniSocio = dniSocio;
        this.matriculaEmbarcacion = matriculaEmbarcacion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.numPersonas = numPersonas;
        calcularPrecio();
    }

    //  Constructor sin id (para nuevos registros)
    public Alquiler(String titular, String dniSocio, String matriculaEmbarcacion,
                    LocalDate fechaInicio, LocalDate fechaFin, int numPersonas) {
        this(0, titular, dniSocio, matriculaEmbarcacion, fechaInicio, fechaFin, numPersonas);
    }

    // === Getters y Setters ===
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitular() { return titular; }
    public void setTitular(String titular) { this.titular = titular; }

    public String getDniSocio() { return dniSocio; }
    public void setDniSocio(String dniSocio) { this.dniSocio = dniSocio; }

    public String getMatriculaEmbarcacion() { return matriculaEmbarcacion; }
    public void setMatriculaEmbarcacion(String matriculaEmbarcacion) { this.matriculaEmbarcacion = matriculaEmbarcacion; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public int getNumPersonas() { return numPersonas; }
    public void setNumPersonas(int numPersonas) { this.numPersonas = numPersonas; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    // === Método auxiliar ===
    public void calcularPrecio() {
        if (fechaInicio != null && fechaFin != null && numPersonas > 0) {
            long dias = java.time.temporal.ChronoUnit.DAYS.between(fechaInicio, fechaFin) + 1;
            this.precio = dias * numPersonas * 20.0; // 💶 20 €/persona/día
        } else {
            this.precio = 0.0;
        }
    }

    @Override
    public String toString() {
        return String.format("Alquiler{id=%d, titular='%s', dni='%s', matricula='%s', inicio=%s, fin=%s, personas=%d, precio=%.2f}",
                id, titular, dniSocio, matriculaEmbarcacion, fechaInicio, fechaFin, numPersonas, precio);
    }
}
