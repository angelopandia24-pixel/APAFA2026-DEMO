package pe.edu.apafa.historial.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.LocalDate;

@Entity(name = "PeriodoGestion")
@Table(name = "periodos_gestion")
public class PeriodoGestion extends BaseEntity {

    @Column(nullable = false)
    private LocalDate fechaInicio;

    @Column(nullable = false)
    private LocalDate fechaFin;

    @Column(nullable = false)
    private String estado = "EN_TRANSICION";

    public PeriodoGestion() {
    }

    public boolean registrarPeriodo() {
        if (fechaInicio == null || fechaFin == null || fechaFin.isBefore(fechaInicio)) {
            return false;
        }
        this.estado = "ACTIVO";
        return true;
    }

    public boolean finalizarPeriodo() {
        if ("CONCLUIDO".equals(this.estado)) {
            return false;
        }
        this.estado = "CONCLUIDO";
        return true;
    }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
