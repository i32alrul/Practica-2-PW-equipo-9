package es.uco.pw.practica1.model.domain.alquiler;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Alquiler {

    private int id;
    private String dniSocio;
    private String matriculaEmbarcacion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private double precio;
    private List<String> pasajeros;

    public Alquiler() {}

    public Alquiler(int id, String dniSocio, String matriculaEmbarcacion,
                    LocalDate fechaInicio, LocalDate fechaFin) {
        this.id = id;
        this.dniSocio = dniSocio;
        this.matriculaEmbarcacion = matriculaEmbarcacion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        
        calcularPrecio();
    }

    public Alquiler(String dniSocio, String matriculaEmbarcacion,
                    LocalDate fechaInicio, LocalDate fechaFin) {
        this(0, dniSocio, matriculaEmbarcacion, fechaInicio, fechaFin);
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
    public List<String> getPasajeros() {
        return pasajeros;
    }

    public void setPasajeros(List<String> pasajeros) {
        this.pasajeros = pasajeros;
    }

    public void calcularPrecio() {
    if (fechaInicio != null && fechaFin != null) {

        long dias = ChronoUnit.DAYS.between(fechaInicio, fechaFin) + 1;

        if (dias <= 0) dias = 1; // seguridad

        int totalPersonas = 1; // titular

        if (pasajeros != null) {
            totalPersonas += pasajeros.size();
        }

        this.precio = dias * totalPersonas * 20.0;
    }
}

    @Override
    public String toString() {
        return "Alquiler{id=" + id +
                ", dniSocio='" + dniSocio + '\'' +
                ", matriculaEmbarcacion='" + matriculaEmbarcacion + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", precio=" + precio +
                '}';
    }
}
