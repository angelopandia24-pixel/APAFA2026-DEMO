package pe.edu.apafa.historial.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.LocalDate;

@Entity(name = "EvaluacionDesempeno")
@Table(name = "evaluaciones_desempeno")
public class EvaluacionDesempeno extends BaseEntity {

    @OneToOne(optional = false)
    private PeriodoGestion periodo;

    private LocalDate fechaEvaluacion;

    private String calificacion;

    @Column(length = 5000)
    private String informeFinal;

    @Column(length = 3000)
    private String observaciones;

    public EvaluacionDesempeno() {
    }

    public boolean registrarEvaluacion() {
        if (periodo == null || calificacion == null || calificacion.isBlank()) {
            return false;
        }
        if (this.fechaEvaluacion == null) {
            this.fechaEvaluacion = LocalDate.now();
        }
        return true;
    }

    public PeriodoGestion getPeriodo() { return periodo; }
    public void setPeriodo(PeriodoGestion periodo) { this.periodo = periodo; }

    public LocalDate getFechaEvaluacion() { return fechaEvaluacion; }
    public void setFechaEvaluacion(LocalDate fechaEvaluacion) { this.fechaEvaluacion = fechaEvaluacion; }

    public String getCalificacion() { return calificacion; }
    public void setCalificacion(String calificacion) { this.calificacion = calificacion; }

    public String getInformeFinal() { return informeFinal; }
    public void setInformeFinal(String informeFinal) { this.informeFinal = informeFinal; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
