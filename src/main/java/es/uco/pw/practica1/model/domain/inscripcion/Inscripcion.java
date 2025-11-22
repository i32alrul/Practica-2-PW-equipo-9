package es.uco.pw.practica1.model.domain.inscripcion;

import es.uco.pw.practica1.model.domain.socio.Socio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Inscripcion {

    private TipoInscripcion tipo;
    private String dni; // DNI del socio titular
    private int id;
    private List<Socio> familiares; // familiares añadidos
    private double cuota; // cuota total de la inscripción

    //  NUEVOS CAMPOS
    private int numAdultos;
    private int numMenores;

    public Inscripcion() {
        this.tipo = TipoInscripcion.NONE;
        this.dni = "";
        this.id = 0;
        this.familiares = new ArrayList<>();
        this.cuota = 0;
        this.numAdultos = 0;
        this.numMenores = 0;
    }

    public Inscripcion(TipoInscripcion tipo, String dni, int id, double cuota) {
        this.tipo = tipo;
        this.dni = dni;
        this.id = id;
        this.familiares = new ArrayList<>();
        this.cuota = cuota;
        this.numAdultos = 0;
        this.numMenores = 0;
    }

    public TipoInscripcion getTipo() { return tipo; }
    public void setTipo(TipoInscripcion tipo) { this.tipo = tipo; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public List<Socio> getFamiliares() { return familiares; }
    public void setFamiliares(List<Socio> familiares) { this.familiares = familiares; }

    public double getCuota() { return cuota; }
    public void setCuota(double cuota) { this.cuota = cuota; }

    //  NUEVOS GETTERS
    public int getNumAdultos() {
    return numAdultos;
    }

    public void setNumAdultos(int numAdultos) {
    this.numAdultos = numAdultos;
    }

    public int getNumMenores() {
    return numMenores;
    }

    public void setNumMenores(int numMenores) {
    this.numMenores = numMenores;
    }


    /**
     * Recalcula la cuota total según las reglas oficiales:
     * - Individual: 300 €
     * - Familiar:
     *   * Primer adulto (titular): 300 €
     *   * Segundo adulto: 250 €
     *   * Cada hijo menor de 18 años: 100 €
     */
    public void recalcularCuota() {
    double total = 0;

    int adultos = 1; // el titular siempre cuenta como adulto
    int menores = 0;

    if (familiares != null) {
        for (Socio familiar : familiares) {
            // Evitar contar al titular (mismo DNI)
            if (familiar.getDni() != null && familiar.getDni().equals(this.dni)) {
                continue;
            }

            if (familiar.getFechaNacimiento() == null) continue;

            LocalDate nacimiento = familiar.getFechaNacimiento();
            LocalDate hoy = LocalDate.now();

            int edad = hoy.getYear() - nacimiento.getYear();
            if (nacimiento.plusYears(edad).isAfter(hoy)) {
                edad--;
            }

            if (edad >= 18) adultos++;
            else menores++;
        }
    }

    total += 300; // titular
    if (adultos > 1) total += (adultos - 1) * 250; // solo adultos extra, no el titular
    total += menores * 100; // hijos

    this.cuota = total;
    this.numAdultos = adultos;
    this.numMenores = menores;

    System.out.println("🔄 Recalculando cuota → Adultos: " + adultos + ", Menores: " + menores + ", Total: " + total);
}

    @Override
    public String toString() {
        return "Inscripcion [id=" + id + ", tipo=" + tipo + ", dni=" + dni +
               ", familiares=" + (familiares != null ? familiares.size() : 0) +
               ", adultos=" + numAdultos +
               ", menores=" + numMenores +
               ", cuota=" + cuota + "]";
    }
}
