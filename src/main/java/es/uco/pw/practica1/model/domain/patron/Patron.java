package es.uco.pw.practica1.model.domain.patron;
import java.time.LocalDate;

public class Patron {

    private String dni;
    private String nombre;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private LocalDate expiracionTituloPatron;

    public Patron() {}

    public Patron(String dni, String nombre, String apellidos,
                  LocalDate fechaNacimiento, LocalDate expiracionTituloPatron) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.expiracionTituloPatron = expiracionTituloPatron;
    }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public LocalDate getExpiracionTituloPatron() { return expiracionTituloPatron; }
    public void setExpiracionTituloPatron(LocalDate expiracionTituloPatron) { this.expiracionTituloPatron = expiracionTituloPatron; }

    
}
