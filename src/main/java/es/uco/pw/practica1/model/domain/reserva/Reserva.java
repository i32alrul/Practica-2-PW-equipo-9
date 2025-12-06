package es.uco.pw.practica1.model.domain.reserva;

import java.time.LocalDate;

public class Reserva {

    private int id;
    private LocalDate fechaReserva;
    private int plazas;
    private String proposito;
    private String dniSocio;
    private String matriculaEmbarcacion;
    private double precio;

    public Reserva() {}

    public Reserva(LocalDate fechaReserva, int plazas, String proposito, String dniSocio, String matriculaEmbarcacion, double precio) {
        this.fechaReserva = fechaReserva;
        this.plazas = plazas;
        this.proposito = proposito;
        this.dniSocio = dniSocio;
        this.matriculaEmbarcacion = matriculaEmbarcacion;
        this.precio = precio;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDate getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDate fechaReserva) { this.fechaReserva = fechaReserva; }

    public int getPlazas() { return plazas; }
    public void setPlazas(int plazas) { 
        this.plazas = plazas; 
        calcularPrecio(); // Recalcular automáticamente si cambian las plazas
    }

    public String getProposito() { return proposito; }
    public void setProposito(String proposito) { this.proposito = proposito; }

    public String getDniSocio() { return dniSocio; }
    public void setDniSocio(String dniSocio) { this.dniSocio = dniSocio; }

    public String getMatriculaEmbarcacion() { return matriculaEmbarcacion; }
    public void setMatriculaEmbarcacion(String matriculaEmbarcacion) { this.matriculaEmbarcacion = matriculaEmbarcacion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    // --- MÉTODO QUE FALTABA ---
    public void calcularPrecio() {
        // Regla de negocio: 40€ por persona para reservas de un día (actividades)
        this.precio = this.plazas * 40.0;
    }
    
    @Override
    public String toString() {
        return "Reserva [id=" + id + ", fecha=" + fechaReserva + ", plazas=" + plazas 
             + ", barco=" + matriculaEmbarcacion + ", precio=" + precio + "]";
    }
}