package cibertec;

public interface SimuladorPrestamoService {
    boolean fueSimulado(Cliente cliente, double monto, int plazoMeses);
    double calcularCuotaMensual(double monto, int plazoMeses);
}
