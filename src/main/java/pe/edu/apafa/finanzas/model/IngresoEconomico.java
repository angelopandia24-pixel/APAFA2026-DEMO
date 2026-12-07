package pe.edu.apafa.finanzas.model;

import jakarta.persistence.*;
import pe.edu.apafa.comun.model.EstadoTransaccion;
import pe.edu.apafa.comun.model.TipoIngreso;
import pe.edu.apafa.usuarios.model.Usuario;

import java.math.BigDecimal;

@Entity(name = "IngresoEconomico")
@Table(name = "ingresos")
public class IngresoEconomico extends TransaccionFinanciera {

    @Enumerated(EnumType.STRING)
    private TipoIngreso tipoIngreso;

    private String origenAporte;

    private String numeroRecibo;

    @ManyToOne
    private Usuario asociado;

    @ManyToOne
    private FondoPae fondoPae;

    @ManyToOne
    private ActividadInstitucional actividad;

    public IngresoEconomico() {
    }

    public String generarRecibo() {
        String sufijo = (getId() != null) ? String.valueOf(getId()) : "TMP";
        return "REC-" + sufijo;
    }

    public boolean validarIngreso() {
        return getComprobante() != null
                && getComprobante().validarComprobante()
                && getMonto() != null
                && getMonto().signum() > 0;
    }

    @Override
    public String obtenerDetalles() {
        return "Ingreso (" + tipoIngreso + ") de " + origenAporte + " por S/ " + getMonto();
    }

    @Override
    public boolean validarOperacion() {
        return validarIngreso() && tipoIngreso != null;
    }

    @Override
    public BigDecimal calcularImpactoSaldo() {
        if (getEstado() == EstadoTransaccion.ANULADO || getMonto() == null) {
            return BigDecimal.ZERO;
        }
        return getMonto();
    }

    public TipoIngreso getTipoIngreso() { return tipoIngreso; }
    public void setTipoIngreso(TipoIngreso tipoIngreso) { this.tipoIngreso = tipoIngreso; }

    public String getOrigenAporte() { return origenAporte; }
    public void setOrigenAporte(String origenAporte) { this.origenAporte = origenAporte; }

    public String getNumeroRecibo() { return numeroRecibo; }
    public void setNumeroRecibo(String numeroRecibo) { this.numeroRecibo = numeroRecibo; }

    public Usuario getAsociado() { return asociado; }
    public void setAsociado(Usuario asociado) { this.asociado = asociado; }

    public FondoPae getFondoPae() { return fondoPae; }
    public void setFondoPae(FondoPae fondoPae) { this.fondoPae = fondoPae; }

    public ActividadInstitucional getActividad() { return actividad; }
    public void setActividad(ActividadInstitucional actividad) { this.actividad = actividad; }
}
