package cibertec;

public class RegistroPrestamoService {
    private PrestamoRepository prestamoRepository;
    private EvaluacionCrediticiaService evaluacionCrediticiaService;
    private SimuladorPrestamoService simuladorPrestamoService;

    public RegistroPrestamoService(PrestamoRepository prestamoRepository,
                                   EvaluacionCrediticiaService evaluacionCrediticiaService,
                                   SimuladorPrestamoService simuladorPrestamoService) {
        this.prestamoRepository = prestamoRepository;
        this.evaluacionCrediticiaService = evaluacionCrediticiaService;
        this.simuladorPrestamoService = simuladorPrestamoService;
    }

    public String registrarPrestamo(String codigoPrestamo, Cliente cliente, double monto, int plazoMeses) {

        if (codigoPrestamo == null || codigoPrestamo.isBlank()
                || cliente == null
                || monto <= 0
                || plazoMeses <= 0) {
            return "Debe ingresar los datos requeridos";
        }

        if (prestamoRepository.existeCodigo(codigoPrestamo)) {
            return "El código de préstamo ya existe";
        }

        if (evaluacionCrediticiaService.obtenerScoreCrediticio(cliente) < 600) {
            return "El cliente no cumple con el score crediticio mínimo";
        }

        if (evaluacionCrediticiaService.tieneDeudasPendientes(cliente)) {
            return "El cliente tiene deudas pendientes";
        }

        if (monto > evaluacionCrediticiaService.obtenerMontoMaximo(cliente)) {
            return "El monto solicitado supera el máximo permitido";
        }

        if (plazoMeses < 6 || plazoMeses > 60) {
            return "El plazo debe estar entre 6 y 60 meses";
        }

        if (!simuladorPrestamoService.fueSimulado(cliente, monto, plazoMeses)) {
            return "Debe realizar una simulación previa";
        }

        double cuotaMensual = simuladorPrestamoService.calcularCuotaMensual(monto, plazoMeses);

        if (cuotaMensual > cliente.getIngresoMensual() * 0.30) {
            return "La cuota mensual supera el 30% del ingreso";
        }

        Prestamo prestamo = new Prestamo(codigoPrestamo, cliente, monto, plazoMeses);
        prestamoRepository.guardar(prestamo);

        return "El préstamo ha sido registrado exitosamente";
    }
}
