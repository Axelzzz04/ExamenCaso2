package cibertec;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegistroPrestamoServiceTest {
    @Test
    @DisplayName("Should reject loan when code already exists")
    void shouldRejectLoanWhenCodeAlreadyExists() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Mockito.when(prestamoRepository.existeCodigo("P001")).thenReturn(true);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        Cliente cliente = new Cliente("Juan Perez", 3000);

        String actualResult = service.registrarPrestamo("P001", cliente, 10000, 12);

        assertEquals("El código de préstamo ya existe", actualResult);
    }

    @Test
    @DisplayName("Should reject loan when score is less than 600")
    void shouldRejectLoanWhenScoreIsLessThan600() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Cliente cliente = new Cliente("Juan Perez", 3000);

        Mockito.when(prestamoRepository.existeCodigo("P002")).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerScoreCrediticio(cliente)).thenReturn(550);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        String actualResult = service.registrarPrestamo("P002", cliente, 10000, 12);

        assertEquals("El cliente no cumple con el score crediticio mínimo", actualResult);
    }

    @Test
    @DisplayName("Should reject loan when client has pending debts")
    void shouldRejectLoanWhenClientHasPendingDebts() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Cliente cliente = new Cliente("Juan Perez", 3000);

        Mockito.when(prestamoRepository.existeCodigo("P003")).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerScoreCrediticio(cliente)).thenReturn(700);
        Mockito.when(evaluacionCrediticiaService.tieneDeudasPendientes(cliente)).thenReturn(true);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        String actualResult = service.registrarPrestamo("P003", cliente, 10000, 12);

        assertEquals("El cliente tiene deudas pendientes", actualResult);
    }

    @Test
    @DisplayName("Should reject loan when amount exceeds maximum allowed")
    void shouldRejectLoanWhenAmountExceedsMaximumAllowed() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Cliente cliente = new Cliente("Juan Perez", 3000);

        Mockito.when(prestamoRepository.existeCodigo("P004")).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerScoreCrediticio(cliente)).thenReturn(700);
        Mockito.when(evaluacionCrediticiaService.tieneDeudasPendientes(cliente)).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerMontoMaximo(cliente)).thenReturn(8000.0);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        String actualResult = service.registrarPrestamo("P004", cliente, 10000, 12);

        assertEquals("El monto solicitado supera el máximo permitido", actualResult);
    }

    @Test
    @DisplayName("Should reject loan when term is out of range")
    void shouldRejectLoanWhenTermIsOutOfRange() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Cliente cliente = new Cliente("Juan Perez", 3000);

        Mockito.when(prestamoRepository.existeCodigo("P005")).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerScoreCrediticio(cliente)).thenReturn(700);
        Mockito.when(evaluacionCrediticiaService.tieneDeudasPendientes(cliente)).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerMontoMaximo(cliente)).thenReturn(15000.0);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        String actualResult = service.registrarPrestamo("P005", cliente, 10000, 4);

        assertEquals("El plazo debe estar entre 6 y 60 meses", actualResult);
    }

    @Test
    @DisplayName("Should reject loan when simulation was not performed")
    void shouldRejectLoanWhenSimulationWasNotPerformed() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Cliente cliente = new Cliente("Juan Perez", 3000);

        Mockito.when(prestamoRepository.existeCodigo("P006")).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerScoreCrediticio(cliente)).thenReturn(700);
        Mockito.when(evaluacionCrediticiaService.tieneDeudasPendientes(cliente)).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerMontoMaximo(cliente)).thenReturn(15000.0);
        Mockito.when(simuladorPrestamoService.fueSimulado(cliente, 10000, 12)).thenReturn(false);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        String actualResult = service.registrarPrestamo("P006", cliente, 10000, 12);

        assertEquals("Debe realizar una simulación previa", actualResult);
    }

    @Test
    @DisplayName("Should reject loan when monthly installment exceeds thirty percent of income")
    void shouldRejectLoanWhenMonthlyInstallmentExceedsThirtyPercentOfIncome() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Cliente cliente = new Cliente("Juan Perez", 3000);

        Mockito.when(prestamoRepository.existeCodigo("P007")).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerScoreCrediticio(cliente)).thenReturn(700);
        Mockito.when(evaluacionCrediticiaService.tieneDeudasPendientes(cliente)).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerMontoMaximo(cliente)).thenReturn(15000.0);
        Mockito.when(simuladorPrestamoService.fueSimulado(cliente, 10000, 12)).thenReturn(true);
        Mockito.when(simuladorPrestamoService.calcularCuotaMensual(10000, 12)).thenReturn(1200.0);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        String actualResult = service.registrarPrestamo("P007", cliente, 10000, 12);

        assertEquals("La cuota mensual supera el 30% del ingreso", actualResult);
    }

    @Test
    @DisplayName("Should register loan successfully when all conditions are met")
    void shouldRegisterLoanSuccessfullyWhenAllConditionsAreMet() {
        PrestamoRepository prestamoRepository = Mockito.mock(PrestamoRepository.class);
        EvaluacionCrediticiaService evaluacionCrediticiaService = Mockito.mock(EvaluacionCrediticiaService.class);
        SimuladorPrestamoService simuladorPrestamoService = Mockito.mock(SimuladorPrestamoService.class);

        Cliente cliente = new Cliente("Juan Perez", 3000);

        Mockito.when(prestamoRepository.existeCodigo("P008")).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerScoreCrediticio(cliente)).thenReturn(700);
        Mockito.when(evaluacionCrediticiaService.tieneDeudasPendientes(cliente)).thenReturn(false);
        Mockito.when(evaluacionCrediticiaService.obtenerMontoMaximo(cliente)).thenReturn(15000.0);
        Mockito.when(simuladorPrestamoService.fueSimulado(cliente, 8000, 12)).thenReturn(true);
        Mockito.when(simuladorPrestamoService.calcularCuotaMensual(8000, 12)).thenReturn(700.0);

        RegistroPrestamoService service = new RegistroPrestamoService(
                prestamoRepository, evaluacionCrediticiaService, simuladorPrestamoService
        );

        String actualResult = service.registrarPrestamo("P008", cliente, 8000, 12);

        assertEquals("El préstamo ha sido registrado exitosamente", actualResult);
    }
}