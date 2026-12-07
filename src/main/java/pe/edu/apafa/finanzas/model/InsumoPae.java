package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.math.BigDecimal;

@Entity(name = "InsumoPAE")
@Table(name = "insumos_pae")
public class InsumoPae extends BaseEntity {

    private String nombreInsumo;
    private BigDecimal cantidad;
    private String unidadMedida;

    @Column(precision = 12, scale = 2)
    private BigDecimal costoUnitario;

    public InsumoPae() {
    }

    public void actualizarStock(BigDecimal delta) {
        if (delta == null) return;
        BigDecimal actual = (this.cantidad != null) ? this.cantidad : BigDecimal.ZERO;
        BigDecimal nuevo = actual.add(delta);
        if (nuevo.signum() >= 0) {
            this.cantidad = nuevo;
        }
    }

    public BigDecimal calcularCostoTotal() {
        if (cantidad == null || costoUnitario == null) {
            return BigDecimal.ZERO;
        }
        return cantidad.multiply(costoUnitario);
    }

    public String getNombreInsumo() { return nombreInsumo; }
    public void setNombreInsumo(String nombreInsumo) { this.nombreInsumo = nombreInsumo; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String unidadMedida) { this.unidadMedida = unidadMedida; }

    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(BigDecimal costoUnitario) { this.costoUnitario = costoUnitario; }
}
