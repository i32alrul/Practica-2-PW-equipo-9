package es.uco.pw.practica1.model.domain.embarcaciones;

public class Embarcacion {

    private String nombre;
    private TipoBarco tipo;
    private String matricula;
    private int num_plazas;
    private double dimensiones;
    private String patron;


    public Embarcacion() {
        this.nombre = "";
        this.tipo = TipoBarco.NONE;
        this.matricula = "";
        this.num_plazas = 0;
        this.dimensiones = 0;
        this.patron = "";
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoBarco getTipo() {
        return tipo;
    }

    public void setTipo(TipoBarco tipo) {
        this.tipo = tipo;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int getNumPlazas() {
        return num_plazas;
    }

    public void setNumPlazas(int num_plazas) {
        this.num_plazas = num_plazas;
    }

    public double getDimensiones() {
        return dimensiones;
    }

    public void setDimensiones(double dimensiones) {
        this.dimensiones = dimensiones;
    }

    public String getPatron() {
        return patron;
    }

    public void setPatron(String patron) {
        this.patron = patron;
    }



}
