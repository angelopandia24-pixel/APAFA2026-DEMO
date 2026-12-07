package pe.edu.apafa.finanzas.service;

import org.springframework.stereotype.Service;
import pe.edu.apafa.finanzas.model.BalanceContable;
import pe.edu.apafa.finanzas.model.TransaccionFinanciera;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransaccionServiceImpl implements ITransaccionService {

    @Override
    public BalanceContable calcularBalancePolimorfico(List<TransaccionFinanciera> transacciones) {
        BalanceContable balance = new BalanceContable();
        balance.calcularBalance(transacciones);
        return balance;
    }

    @Override
    public BigDecimal calcularSaldoNeto(List<TransaccionFinanciera> transacciones) {
        BigDecimal saldo = BigDecimal.ZERO;
        if (transacciones != null) {
            for (TransaccionFinanciera tx : transacciones) {
                saldo = saldo.add(tx.calcularImpactoSaldo());
            }
        }
        return saldo;
    }

    @Override
    public List<String> generarResumenOperaciones(List<TransaccionFinanciera> transacciones) {
        List<String> resumen = new ArrayList<>();
        if (transacciones != null) {
            for (TransaccionFinanciera tx : transacciones) {
                if (tx.validarOperacion()) {
                    resumen.add(tx.obtenerDetalles());
                }
            }
        }
        return resumen;
    }
}
