package pe.edu.apafa.finanzas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.comun.model.EstadoTransaccion;
import pe.edu.apafa.usuarios.model.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Clase base abstracta para todos los movimientos económicos de la APAFA.
 * Implementa Abstracción, Encapsulamiento y Herencia (@Inheritance JOINED).
 */
@Entity(name = "TransaccionFinanciera")
@Table(name = "transacciones_financieras")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class TransaccionFinanciera extends BaseEntity {

    @Column(nullable = false)
    private LocalDate fecha = LocalDate.now();

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String concepto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTransaccion estado = EstadoTransaccion.REGISTRADO;

    @ManyToOne
    private Usuario registradoPor;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "comprobante_id", nullable = false)
    private ComprobantePago comprobante;

    private String categoria;

    protected TransaccionFinanciera() {
    }

    public boolean registrarTransaccion() {
        if (monto == null || monto.signum() <= 0 || comprobante == null || !comprobante.validarComprobante()) {
            return false;
        }
        if (this.fecha == null) {
            this.fecha = LocalDate.now();
        }
        this.estado = EstadoTransaccion.REGISTRADO;
        return true;
    }

    public boolean cancelarTransaccion() {
        if (this.estado == EstadoTransaccion.ANULADO) {
            return false;
        }
        this.estado = EstadoTransaccion.ANULADO;
        return true;
    }

    public boolean aprobarTransaccion() {
        if (this.estado == EstadoTransaccion.ANULADO) {
            return false;
        }
        this.estado = EstadoTransaccion.APROBADO;
        return true;
    }

    public abstract String obtenerDetalles();

    public abstract boolean validarOperacion();

    public abstract BigDecimal calcularImpactoSaldo();

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto de la transacción debe ser mayor que cero.");
        }
        this.monto = monto;
    }

    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }

    public EstadoTransaccion getEstado() { return estado; }
    public void setEstado(EstadoTransaccion estado) {
        if (estado != null) {
            this.estado = estado;
        }
    }

    public Usuario getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(Usuario registradoPor) { this.registradoPor = registradoPor; }

    public ComprobantePago getComprobante() { return comprobante; }
    public void setComprobante(ComprobantePago comprobante) { this.comprobante = comprobante; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}
