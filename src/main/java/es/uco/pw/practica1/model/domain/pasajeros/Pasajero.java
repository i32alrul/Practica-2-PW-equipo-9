package es.uco.pw.practica1.model.domain.pasajeros;

/**
 * Representa la relación entre un Alquiler y un Socio que participa como pasajero.
 */
public class Pasajero {

    private int id;
    private int idAlquiler; // Clave foránea a la tabla 'alquiler'
    private String dniSocio; // DNI del socio que es pasajero

    // Constructores, Getters y Setters

    public Pasajero() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdAlquiler() {
        return idAlquiler;
    }

    public void setIdAlquiler(int idAlquiler) {
        this.idAlquiler = idAlquiler;
    }

    public String getDniSocio() {
        return dniSocio;
    }

    public void setDniSocio(String dniSocio) {
        this.dniSocio = dniSocio;
    }
}