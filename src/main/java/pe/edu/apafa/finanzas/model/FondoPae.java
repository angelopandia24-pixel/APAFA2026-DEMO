package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity(name = "FondoPAE")
@Table(name = "fondos_pae")
public class FondoPae extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String nombre = "Fondo PAE";

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal saldoDisponible = BigDecimal.ZERO;

    private LocalDate fechaActualizacion = LocalDate.now();

    public FondoPae() {
    }

    public boolean abonarFondo(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            return false;
        }
        this.saldoDisponible = this.saldoDisponible.add(monto);
        this.fechaActualizacion = LocalDate.now();
        return true;
    }

    public boolean debitarFondo(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            return false;
        }
        if (this.saldoDisponible.compareTo(monto) < 0) {
            return false;
        }
        this.saldoDisponible = this.saldoDisponible.subtract(monto);
        this.fechaActualizacion = LocalDate.now();
        return true;
    }

    public BigDecimal consultarSaldo() {
        return saldoDisponible;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getSaldoDisponible() { return saldoDisponible; }
    public LocalDate getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDate fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
