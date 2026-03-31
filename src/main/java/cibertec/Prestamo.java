package cibertec;

public class Prestamo {
    private String codigo;
    private Cliente cliente;
    private double monto;
    private int plazoMeses;

    public Prestamo(String codigo, Cliente cliente, double monto, int plazoMeses) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public double getMonto() {
        return monto;
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }
}
