package es.uco.pw.practica1.model.domain.embarcaciones;

public class Embarcacion {

    private String matricula;
    private String nombre;
    private TipoBarco tipo;
    private int dimensiones;
    private int num_plazas;
    private String patron; // puede ser null

    public Embarcacion() {}

    public Embarcacion(String matricula, String nombre, TipoBarco tipo, int dimensiones, int num_plazas, String patron) {
        this.matricula = matricula;
        this.nombre = nombre;
        this.tipo = tipo;
        this.dimensiones = dimensiones;
        this.num_plazas = num_plazas;
        this.patron = patron;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public TipoBarco getTipo() { return tipo; }
    public void setTipo(TipoBarco tipo) { this.tipo = tipo; }

    public int getDimensiones() { return dimensiones; }
    public void setDimensiones(int dimensiones) { this.dimensiones = dimensiones; }

    public int getNum_plazas() { return num_plazas; }
    public void setNum_plazas(int num_plazas) { this.num_plazas = num_plazas; }

    public String getPatron() { return patron; }
    public void setPatron(String patron) { this.patron = patron; }
}
