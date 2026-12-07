package pe.edu.apafa.historial.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.usuarios.model.Usuario;

import java.time.LocalDate;

@Entity(name = "CandidatoDirectiva")
@Table(name = "candidatos_directiva")
public class CandidatoDirectiva extends BaseEntity {

    @ManyToOne(optional = false)
    private Usuario usuario;

    private String cargoPostulacion;

    private LocalDate fechaPostulacion;

    private String estadoCandidatura = "INSCRITO";

    private boolean antecedentesValidados;

    @Column(length = 2000)
    private String observaciones;

    public CandidatoDirectiva() {
    }

    public boolean registrarCandidato() {
        if (usuario == null || cargoPostulacion == null || cargoPostulacion.isBlank()) {
            return false;
        }
        if (this.fechaPostulacion == null) {
            this.fechaPostulacion = LocalDate.now();
        }
        this.estadoCandidatura = "INSCRITO";
        return true;
    }

    public boolean validarAntecedentes(boolean aprobado, String observacion) {
        this.antecedentesValidados = aprobado;
        this.estadoCandidatura = aprobado ? "APROBADO" : "OBSERVADO";
        if (observacion != null && !observacion.isBlank()) {
            this.observaciones = observacion;
        }
        return true;
    }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getCargoPostulacion() { return cargoPostulacion; }
    public void setCargoPostulacion(String cargoPostulacion) { this.cargoPostulacion = cargoPostulacion; }

    public LocalDate getFechaPostulacion() { return fechaPostulacion; }
    public void setFechaPostulacion(LocalDate fechaPostulacion) { this.fechaPostulacion = fechaPostulacion; }

    public String getEstadoCandidatura() { return estadoCandidatura; }
    public void setEstadoCandidatura(String estadoCandidatura) { this.estadoCandidatura = estadoCandidatura; }

    public boolean isAntecedentesValidados() { return antecedentesValidados; }
    public void setAntecedentesValidados(boolean antecedentesValidados) { this.antecedentesValidados = antecedentesValidados; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
