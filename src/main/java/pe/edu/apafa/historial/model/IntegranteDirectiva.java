package pe.edu.apafa.historial.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.usuarios.model.Usuario;

import java.time.LocalDate;

@Entity(name = "IntegranteDirectiva")
@Table(name = "integrantes_directiva")
public class IntegranteDirectiva extends BaseEntity {

    @ManyToOne(optional = false)
    private PeriodoGestion periodo;

    @ManyToOne(optional = false)
    private Usuario usuario;

    @Column(nullable = false)
    private String cargo;

    private LocalDate fechaAsuncion;

    private LocalDate fechaCese;

    private String estadoCargo = "TITULAR";

    public IntegranteDirectiva() {
    }

    public boolean asignarCargo() {
        if (periodo == null || usuario == null || cargo == null || cargo.isBlank()) {
            return false;
        }
        if (this.fechaAsuncion == null) {
            this.fechaAsuncion = LocalDate.now();
        }
        this.estadoCargo = "TITULAR";
        return true;
    }

    public boolean cesarCargo() {
        if ("CESADO".equals(this.estadoCargo)) {
            return false;
        }
        this.fechaCese = LocalDate.now();
        this.estadoCargo = "CESADO";
        return true;
    }

    public PeriodoGestion getPeriodo() { return periodo; }
    public void setPeriodo(PeriodoGestion periodo) { this.periodo = periodo; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public LocalDate getFechaAsuncion() { return fechaAsuncion; }
    public void setFechaAsuncion(LocalDate fechaAsuncion) { this.fechaAsuncion = fechaAsuncion; }

    public LocalDate getFechaCese() { return fechaCese; }
    public void setFechaCese(LocalDate fechaCese) { this.fechaCese = fechaCese; }

    public String getEstadoCargo() { return estadoCargo; }
    public void setEstadoCargo(String estadoCargo) { this.estadoCargo = estadoCargo; }
}
