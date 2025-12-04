package es.uco.pw.practica1.model.domain.reserva;

import java.time.LocalDate;

public class Reserva {

    private int id;
    private LocalDate fechaReserva;
    private int plazas;
    private String proposito;
    private String matriculaEmbarcacion; // <--- NUEVO CAMPO (Sustituye a patron)
    private String dniSocio;
    private double precio;

    // --- Constructor vacío ---
    public Reserva() {
        this.fechaReserva = LocalDate.now();
        this.plazas = 0;
        this.proposito = "";
        this.id = 0;
        this.matriculaEmbarcacion = "";
        this.dniSocio = "";
        this.precio = 0.0;
    }

    // --- Constructor completo ---
    public Reserva(LocalDate fechaReserva, int plazas, String proposito, int id, String matriculaEmbarcacion, String dniSocio) {
        this.fechaReserva = fechaReserva;
        this.plazas = plazas;
        this.proposito = proposito;
        this.id = id;
        this.matriculaEmbarcacion = matriculaEmbarcacion; // Guardamos la matrícula
        this.dniSocio = dniSocio;
        calcularPrecio(); // 💶 calcula automáticamente el precio
    }

    // --- Getters y Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDate getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDate fechaReserva) { this.fechaReserva = fechaReserva; }

    public int getPlazas() { return plazas; }
    public void setPlazas(int plazas) { 
        this.plazas = plazas; 
        calcularPrecio(); // recalcula si cambian las plazas
    }

    public String getProposito() { return proposito; }
    public void setProposito(String proposito) { this.proposito = proposito; }

    // --- NUEVOS GETTER Y SETTER PARA MATRICULA ---
    public String getMatriculaEmbarcacion() { return matriculaEmbarcacion; }
    public void setMatriculaEmbarcacion(String matriculaEmbarcacion) { this.matriculaEmbarcacion = matriculaEmbarcacion; }

    public String getDniSocio() { return dniSocio; }
    public void setDniSocio(String dniSocio) { this.dniSocio = dniSocio; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    // --- Lógica de negocio ---
    public void calcularPrecio() {
        this.precio = this.plazas * 40.0; // 💰 precio = 40 € × plazas
    }

    @Override
    public String toString() {
        return String.format("Reserva{id=%d, fecha=%s, plazas=%d, proposito='%s', barco='%s', socio='%s', precio=%.2f€}",
                id, fechaReserva, plazas, proposito, matriculaEmbarcacion, dniSocio, precio);
    }
}