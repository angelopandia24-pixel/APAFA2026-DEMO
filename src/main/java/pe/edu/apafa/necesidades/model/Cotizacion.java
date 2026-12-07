package pe.edu.apafa.necesidades.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity(name = "Cotizacion")
@Table(name = "cotizaciones")
public class Cotizacion extends BaseEntity {

    @ManyToOne(optional = false)
    private NecesidadInstitucional necesidad;

    @ManyToOne(optional = false)
    private Proveedor proveedor;

    private LocalDate fechaCotizacion;

    @Column(precision = 12, scale = 2)
    private BigDecimal montoTotal;

    private int tiempoEntregaDias;
    private String observacion;
    private boolean seleccionada;

    public Cotizacion() {
    }

    public boolean seleccionarCotizacion() {
        this.seleccionada = true;
        return true;
    }

    public NecesidadInstitucional getNecesidad() { return necesidad; }
    public void setNecesidad(NecesidadInstitucional necesidad) { this.necesidad = necesidad; }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }

    public LocalDate getFechaCotizacion() { return fechaCotizacion; }
    public void setFechaCotizacion(LocalDate fechaCotizacion) { this.fechaCotizacion = fechaCotizacion; }

    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }

    public int getTiempoEntregaDias() { return tiempoEntregaDias; }
    public void setTiempoEntregaDias(int tiempoEntregaDias) { this.tiempoEntregaDias = tiempoEntregaDias; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public boolean isSeleccionada() { return seleccionada; }
    public void setSeleccionada(boolean seleccionada) { this.seleccionada = seleccionada; }
}
