package pe.edu.apafa.finanzas.service;

import pe.edu.apafa.finanzas.model.BalanceContable;
import pe.edu.apafa.finanzas.model.TransaccionFinanciera;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interfaz de servicio para operaciones polimórficas sobre transacciones financieras.
 * Aplica el principio de Inversión de Dependencias (DIP - SOLID).
 */
public interface ITransaccionService {
    BalanceContable calcularBalancePolimorfico(List<TransaccionFinanciera> transacciones);
    BigDecimal calcularSaldoNeto(List<TransaccionFinanciera> transacciones);
    List<String> generarResumenOperaciones(List<TransaccionFinanciera> transacciones);
}
