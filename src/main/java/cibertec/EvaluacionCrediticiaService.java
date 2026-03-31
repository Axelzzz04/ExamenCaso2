package cibertec;

public interface EvaluacionCrediticiaService {
    int obtenerScoreCrediticio(Cliente cliente);
    boolean tieneDeudasPendientes(Cliente cliente);
    double obtenerMontoMaximo(Cliente cliente);
}
