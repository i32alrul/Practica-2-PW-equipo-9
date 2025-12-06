package es.uco.pw.practica1.model.domain.alquiler;

import java.time.LocalDate;

public class Alquiler {

    private int id;
    private String dniSocio;
    private String matriculaEmbarcacion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private double precio;

    public Alquiler() {}

    public Alquiler(int id, String dniSocio, String matriculaEmbarcacion,
                    LocalDate fechaInicio, LocalDate fechaFin, double precio) {
        this.id = id;
        this.dniSocio = dniSocio;
        this.matriculaEmbarcacion = matriculaEmbarcacion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.precio = precio;
    }

    public Alquiler(String dniSocio, String matriculaEmbarcacion,
                    LocalDate fechaInicio, LocalDate fechaFin, double precio) {
        this(0, dniSocio, matriculaEmbarcacion, fechaInicio, fechaFin, precio);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDniSocio() { return dniSocio; }
    public void setDniSocio(String dniSocio) { this.dniSocio = dniSocio; }

    public String getMatriculaEmbarcacion() { return matriculaEmbarcacion; }
    public void setMatriculaEmbarcacion(String matriculaEmbarcacion) { this.matriculaEmbarcacion = matriculaEmbarcacion; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    @Override
    public String toString() {
        return String.format("Alquiler{id=%d, dni='%s', matricula='%s', inicio=%s, fin=%s, precio=%.2f}",
                id, dniSocio, matriculaEmbarcacion, fechaInicio, fechaFin, precio);
    }
}
