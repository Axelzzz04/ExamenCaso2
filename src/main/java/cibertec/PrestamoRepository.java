package cibertec;

public interface PrestamoRepository {
    boolean existeCodigo(String codigoPrestamo);
    void guardar(Prestamo prestamo);
}
