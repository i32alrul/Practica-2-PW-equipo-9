package es.uco.pw.practica1.model.domain.inscripcion;

public class Inscripcion {

    private int id;
    private String dni; // DNI del titular
    private TipoInscripcion tipo;
    private double cuota;

    public Inscripcion() {}

    public Inscripcion(int id, String dni, TipoInscripcion tipo, double cuota) {
        this.id = id;
        this.dni = dni;
        this.tipo = tipo;
        this.cuota = cuota;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public TipoInscripcion getTipo() { return tipo; }
    public void setTipo(TipoInscripcion tipo) { this.tipo = tipo; }

    public double getCuota() { return cuota; }
    public void setCuota(double cuota) { this.cuota = cuota; }
}
