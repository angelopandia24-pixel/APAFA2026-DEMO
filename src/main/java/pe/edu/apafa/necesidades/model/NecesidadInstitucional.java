package pe.edu.apafa.necesidades.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.usuarios.model.Usuario;

import java.time.LocalDate;

@Entity(name = "NecesidadInstitucional")
@Table(name = "necesidades")
public class NecesidadInstitucional extends BaseEntity {

    @NotBlank
    @Column(nullable = false)
    private String titulo;

    @Column(length = 3000)
    private String descripcion;

    private String categoria;

    private String nivelPrioridad = "MEDIA";

    private String estadoAtencion = "PENDIENTE";

    private LocalDate fechaRegistro = LocalDate.now();

    @ManyToOne
    private Usuario registradoPor;

    public NecesidadInstitucional() {
    }

    public boolean actualizarEstadoAtencion(String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            return false;
        }
        this.estadoAtencion = nuevoEstado;
        return true;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getNivelPrioridad() { return nivelPrioridad; }
    public void setNivelPrioridad(String nivelPrioridad) { this.nivelPrioridad = nivelPrioridad; }

    public String getEstadoAtencion() { return estadoAtencion; }
    public void setEstadoAtencion(String estadoAtencion) { this.estadoAtencion = estadoAtencion; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public Usuario getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(Usuario registradoPor) { this.registradoPor = registradoPor; }
}
