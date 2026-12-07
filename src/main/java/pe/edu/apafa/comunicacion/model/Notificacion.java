package pe.edu.apafa.comunicacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.usuarios.model.Usuario;

import java.time.Instant;

@Entity(name = "Notificacion")
@Table(name = "notificaciones")
public class Notificacion extends BaseEntity {

    @ManyToOne(optional = false)
    private Usuario usuario;

    private String titulo;

    @Column(length = 1000)
    private String mensaje;

    private String urlDestino;
    private Instant fechaEmision = Instant.now();
    private boolean leida;

    public Notificacion() {
    }

    public boolean marcarLeida() {
        this.leida = true;
        return true;
    }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public String getUrlDestino() { return urlDestino; }
    public void setUrlDestino(String urlDestino) { this.urlDestino = urlDestino; }

    public Instant getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(Instant fechaEmision) { this.fechaEmision = fechaEmision; }

    public boolean isLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }
}
