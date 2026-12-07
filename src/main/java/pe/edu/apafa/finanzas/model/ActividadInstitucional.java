package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity(name = "ActividadInstitucional")
@Table(name = "actividades_institucionales")
public class ActividadInstitucional extends BaseEntity {

    @Column(nullable = false)
    private String nombreEvento;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    @Column(precision = 12, scale = 2)
    private BigDecimal presupuestoAsignado = BigDecimal.ZERO;

    private String estado = "PLANIFICADO";

    public ActividadInstitucional() {
    }

    public boolean cerrarEvento() {
        if ("CERRADO".equals(this.estado)) {
            return false;
        }
        this.estado = "CERRADO";
        return true;
    }

    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public BigDecimal getPresupuestoAsignado() { return presupuestoAsignado; }
    public void setPresupuestoAsignado(BigDecimal presupuestoAsignado) { this.presupuestoAsignado = presupuestoAsignado; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
