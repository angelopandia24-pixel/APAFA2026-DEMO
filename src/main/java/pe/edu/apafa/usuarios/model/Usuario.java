package pe.edu.apafa.usuarios.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pe.edu.apafa.comun.model.BaseEntity;
import pe.edu.apafa.comun.model.EstadoCuenta;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity(name = "Usuario")
@Inheritance(strategy = InheritanceType.JOINED)
@Table(
    name = "usuarios",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "correo"),
        @UniqueConstraint(columnNames = "dni")
    }
)
public class Usuario extends BaseEntity {

    @NotBlank
    @Size(max = 8)
    @Column(nullable = false, length = 8)
    private String dni;

    @NotBlank
    @Column(nullable = false)
    private String nombres;

    @NotBlank
    @Column(nullable = false)
    private String apellidos;

    @Email
    @NotBlank
    @Column(nullable = false)
    private String correo;

    @NotBlank
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCuenta estado = EstadoCuenta.ACTIVO;

    private String fotoPerfilUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_roles", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "rol")
    private Set<String> roles = new HashSet<>();

    public Usuario() {
    }

    public boolean registrarUsuario() {
        if (dni == null || dni.isBlank() || correo == null || correo.isBlank() || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        this.estado = EstadoCuenta.ACTIVO;
        return true;
    }

    public boolean autenticar(String correoIngresado, String hashVerificado) {
        return this.estado == EstadoCuenta.ACTIVO
                && this.correo != null
                && this.correo.equalsIgnoreCase(correoIngresado)
                && this.passwordHash != null
                && this.passwordHash.equals(hashVerificado);
    }

    public boolean cambiarPassword(String nuevoPasswordHash) {
        if (nuevoPasswordHash == null || nuevoPasswordHash.isBlank()) {
            return false;
        }
        this.passwordHash = nuevoPasswordHash;
        return true;
    }

    public boolean desactivarUsuario() {
        if (this.estado == EstadoCuenta.INACTIVO) {
            return false;
        }
        this.estado = EstadoCuenta.INACTIVO;
        return true;
    }

    public boolean activarUsuario() {
        this.estado = EstadoCuenta.ACTIVO;
        return true;
    }

    public void asignarRol(String rol) {
        if (rol != null && !rol.isBlank()) {
            this.roles.add(rol.trim().toUpperCase());
        }
    }

    public String obtenerRolInstitucional() {
        return "Usuario de la comunidad APAFA I.E. 9 de Diciembre";
    }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public EstadoCuenta getEstado() { return estado; }
    public void setEstado(EstadoCuenta estado) {
        if (estado != null) {
            this.estado = estado;
        }
    }

    public String getFotoPerfilUrl() { return fotoPerfilUrl; }
    public void setFotoPerfilUrl(String fotoPerfilUrl) { this.fotoPerfilUrl = fotoPerfilUrl; }

    public Set<String> getRoles() { return Collections.unmodifiableSet(roles); }
    public void setRoles(Set<String> roles) {
        this.roles = (roles != null) ? new HashSet<>(roles) : new HashSet<>();
    }
}
