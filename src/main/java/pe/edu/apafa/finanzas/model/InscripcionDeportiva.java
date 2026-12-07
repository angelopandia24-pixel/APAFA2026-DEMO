package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity(name = "InscripcionDeportiva")
@Table(name = "inscripciones_deportivas")
public class InscripcionDeportiva extends BaseEntity {

    @ManyToOne(optional = false)
    private EquipoDeportivo equipo;

    @Column(precision = 12, scale = 2)
    private BigDecimal costoInscripcion;

    private LocalDate fechaInscripcion;
    private boolean estadoPago;
    private String numeroRecibo;

    public InscripcionDeportiva() {
    }

    public boolean confirmarPagoInscripcion() {
        this.estadoPago = true;
        if (this.fechaInscripcion == null) {
            this.fechaInscripcion = LocalDate.now();
        }
        return true;
    }

    public EquipoDeportivo getEquipo() { return equipo; }
    public void setEquipo(EquipoDeportivo equipo) { this.equipo = equipo; }

    public BigDecimal getCostoInscripcion() { return costoInscripcion; }
    public void setCostoInscripcion(BigDecimal costoInscripcion) { this.costoInscripcion = costoInscripcion; }

    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(LocalDate fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }

    public boolean isEstadoPago() { return estadoPago; }
    public void setEstadoPago(boolean estadoPago) { this.estadoPago = estadoPago; }

    public String getNumeroRecibo() { return numeroRecibo; }
    public void setNumeroRecibo(String numeroRecibo) { this.numeroRecibo = numeroRecibo; }
}
