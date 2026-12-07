package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity(name = "BalanceContable")
@Table(name = "balances_contables")
public class BalanceContable extends BaseEntity {

    private String periodo;

    private LocalDate desde;

    private LocalDate hasta;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalIngresos = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalEgresos = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal saldoFinal = BigDecimal.ZERO;

    public BalanceContable() {
    }

    /**
     * Cálculo polimórfico del balance contable sin usar instanceof ni if/else por tipo.
     */
    public void calcularBalance(List<TransaccionFinanciera> transacciones) {
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal egresos = BigDecimal.ZERO;
        BigDecimal saldo = BigDecimal.ZERO;

        if (transacciones != null) {
            for (TransaccionFinanciera t : transacciones) {
                BigDecimal impacto = t.calcularImpactoSaldo();
                saldo = saldo.add(impacto);
                if (impacto.signum() > 0) {
                    ingresos = ingresos.add(impacto);
                } else if (impacto.signum() < 0) {
                    egresos = egresos.add(impacto.abs());
                }
            }
        }
        this.totalIngresos = ingresos;
        this.totalEgresos = egresos;
        this.saldoFinal = saldo;
    }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public LocalDate getDesde() { return desde; }
    public void setDesde(LocalDate desde) { this.desde = desde; }

    public LocalDate getHasta() { return hasta; }
    public void setHasta(LocalDate hasta) { this.hasta = hasta; }

    public BigDecimal getTotalIngresos() { return totalIngresos; }
    public void setTotalIngresos(BigDecimal totalIngresos) { this.totalIngresos = totalIngresos; }

    public BigDecimal getTotalEgresos() { return totalEgresos; }
    public void setTotalEgresos(BigDecimal totalEgresos) { this.totalEgresos = totalEgresos; }

    public BigDecimal getSaldoFinal() { return saldoFinal; }
    public void setSaldoFinal(BigDecimal saldoFinal) { this.saldoFinal = saldoFinal; }
}
