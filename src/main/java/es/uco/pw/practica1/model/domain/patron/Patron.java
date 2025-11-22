package es.uco.pw.practica1.model.domain.patron;

import java.time.LocalDate;

public class Patron {

    private String nombre;
    private String apellidos;
    private String dni;
    private LocalDate fechanacimiento;
    private LocalDate expiracionTituloPatron;

    public Patron()
    {
        this.nombre="";
        this.apellidos="";
        this.dni="";
        this.fechanacimiento=LocalDate.now();
        this.expiracionTituloPatron=LocalDate.now();
    }

    public Patron(String nombre, String apellidos, String dni, LocalDate fechanacimiento, LocalDate expiracionTituloPatron)
    {
        this.nombre=nombre;
        this.apellidos=apellidos;
        this.dni=dni;
        this.fechanacimiento=fechanacimiento;
        this.expiracionTituloPatron=expiracionTituloPatron;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public LocalDate getFechanacimiento() {
        return fechanacimiento;
    }

    public void setFechanacimiento(LocalDate fechanacimiento) {
        this.fechanacimiento = fechanacimiento;
    }

    public LocalDate getExpiracionTituloPatron() {
        return expiracionTituloPatron;
    }

    public void setExpiracionTituloPatron(LocalDate expiracionTituloPatron) {
        this.expiracionTituloPatron = expiracionTituloPatron;
    }



}
