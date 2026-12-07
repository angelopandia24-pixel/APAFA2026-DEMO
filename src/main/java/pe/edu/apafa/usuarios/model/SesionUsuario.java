package pe.edu.apafa.usuarios.model;

import jakarta.persistence.*;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.Instant;

@Entity(name = "SesionUsuario")
@Table(name = "sesiones_usuario")
public class SesionUsuario extends BaseEntity {

    @ManyToOne(optional = false)
    private Usuario usuario;

    @Column(nullable = false, unique = true)
    private String token;

    private String direccionIP;

    private Instant fechaInicio;

    private Instant fechaExpiracion;

    private boolean activa = true;

    public SesionUsuario() {
    }

    public boolean iniciarSesion() {
        if (usuario == null || token == null || token.isBlank()) {
            return false;
        }
        this.fechaInicio = Instant.now();
        this.activa = true;
        return true;
    }

    public boolean cerrarSesion() {
        if (!this.activa) {
            return false;
        }
        this.activa = false;
        this.fechaExpiracion = Instant.now();
        return true;
    }

    public boolean validarToken() {
        return this.activa && (this.fechaExpiracion == null || this.fechaExpiracion.isAfter(Instant.now()));
    }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getDireccionIP() { return direccionIP; }
    public void setDireccionIP(String direccionIP) { this.direccionIP = direccionIP; }

    public Instant getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(Instant fechaInicio) { this.fechaInicio = fechaInicio; }

    public Instant getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(Instant fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
