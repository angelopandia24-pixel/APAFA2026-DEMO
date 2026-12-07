package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.EstadoTransaccion;

import java.math.BigDecimal;

@Entity(name = "EgresoEconomico")
@Table(name = "egresos")
public class EgresoEconomico extends TransaccionFinanciera {

    private String categoriaGasto;

    private String destinoGasto;

    private String autorizadoPor;

    @ManyToOne
    private FondoPae fondoPae;

    @ManyToOne
    private ActividadInstitucional actividad;

    public EgresoEconomico() {
    }

    public boolean aprobarEgreso() {
        if (!verificarPresupuesto() || getComprobante() == null || !getComprobante().validarComprobante()) {
            return false;
        }
        return aprobarTransaccion();
    }

    public boolean verificarPresupuesto() {
        return getMonto() != null && getMonto().signum() > 0;
    }

    @Override
    public String obtenerDetalles() {
        return "Egreso (" + categoriaGasto + ") en " + destinoGasto + " por S/ " + getMonto();
    }

    @Override
    public boolean validarOperacion() {
        return verificarPresupuesto()
                && getComprobante() != null
                && getComprobante().validarComprobante()
                && destinoGasto != null
                && !destinoGasto.isBlank();
    }

    @Override
    public BigDecimal calcularImpactoSaldo() {
        if (getEstado() == EstadoTransaccion.ANULADO || getMonto() == null) {
            return BigDecimal.ZERO;
        }
        return getMonto().negate();
    }

    public String getCategoriaGasto() { return categoriaGasto; }
    public void setCategoriaGasto(String categoriaGasto) { this.categoriaGasto = categoriaGasto; }

    public String getDestinoGasto() { return destinoGasto; }
    public void setDestinoGasto(String destinoGasto) { this.destinoGasto = destinoGasto; }

    public String getAutorizadoPor() { return autorizadoPor; }
    public void setAutorizadoPor(String autorizadoPor) { this.autorizadoPor = autorizadoPor; }

    public FondoPae getFondoPae() { return fondoPae; }
    public void setFondoPae(FondoPae fondoPae) { this.fondoPae = fondoPae; }

    public ActividadInstitucional getActividad() { return actividad; }
    public void setActividad(ActividadInstitucional actividad) { this.actividad = actividad; }
}
