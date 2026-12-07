package pe.edu.apafa.comunicacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.usuarios.model.Usuario;

import java.time.Instant;

@Entity(name = "Comentario")
@Table(name = "comentarios")
public class Comentario extends BaseEntity {

    @ManyToOne(optional = false)
    private PublicacionOficial publicacion;

    @ManyToOne(optional = false)
    private Usuario autor;

    @NotBlank
    @Column(nullable = false, length = 2000)
    private String contenido;

    private Instant fechaComentario = Instant.now();
    private boolean moderado;

    public Comentario() {
    }

    public boolean ocultarComentario() {
        this.moderado = true;
        return true;
    }

    public PublicacionOficial getPublicacion() { return publicacion; }
    public void setPublicacion(PublicacionOficial publicacion) { this.publicacion = publicacion; }

    public Usuario getAutor() { return autor; }
    public void setAutor(Usuario autor) { this.autor = autor; }

    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    public Instant getFechaComentario() { return fechaComentario; }
    public void setFechaComentario(Instant fechaComentario) { this.fechaComentario = fechaComentario; }

    public boolean isModerado() { return moderado; }
    public void setModerado(boolean moderado) { this.moderado = moderado; }
}
