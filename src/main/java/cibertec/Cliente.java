package cibertec;

public class Cliente {
    private String nombre;
    private double ingresoMensual;

    public Cliente(String nombre, double ingresoMensual) {
        this.nombre = nombre;
        this.ingresoMensual = ingresoMensual;
    }

    public String getNombre() {
        return nombre;
    }

    public double getIngresoMensual() {
        return ingresoMensual;
    }
}
