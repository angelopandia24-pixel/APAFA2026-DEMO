package pe.edu.apafa.comunicacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.auditoria.model.ArchivoCloud;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.usuarios.model.Usuario;

import java.time.Instant;

@Entity(name = "PublicacionOficial")
@Table(name = "publicaciones")
public class PublicacionOficial extends BaseEntity {

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, length = 10000)
    private String contenido;

    private String tipo = "COMUNICADO";
    private String estado = "BORRADOR";
    private Instant fechaPublicacion;

    @ManyToOne
    private Usuario autor;

    @ManyToOne
    private ArchivoCloud archivo;

    public PublicacionOficial() {
    }

    public boolean publicar() {
        if (titulo == null || titulo.isBlank() || contenido == null || contenido.isBlank()) {
            return false;
        }
        this.estado = "PUBLICADO";
        this.fechaPublicacion = Instant.now();
        return true;
    }

    public boolean archivar() {
        this.estado = "ARCHIVADO";
        return true;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Instant getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(Instant fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public Usuario getAutor() { return autor; }
    public void setAutor(Usuario autor) { this.autor = autor; }

    public ArchivoCloud getArchivo() { return archivo; }
    public void setArchivo(ArchivoCloud archivo) { this.archivo = archivo; }
}
