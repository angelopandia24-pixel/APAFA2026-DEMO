package pe.edu.apafa.usuarios.model;

import jakarta.persistence.*;
import pe.edu.apafa.comun.model.BaseEntity;

import java.util.HashSet;
import java.util.Set;

@Entity(name = "Rol")
@Table(name = "roles")
public class Rol extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String nombreRol;

    private String descripcion;

    private boolean estado = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "rol_permisos",
        joinColumns = @JoinColumn(name = "rol_id"),
        inverseJoinColumns = @JoinColumn(name = "permiso_id")
    )
    private Set<Permiso> permisos = new HashSet<>();

    public Rol() {
    }

    public boolean crearRol() {
        if (nombreRol == null || nombreRol.isBlank()) {
            return false;
        }
        this.estado = true;
        return true;
    }

    public boolean asignarPermiso(Permiso permiso) {
        if (permiso == null) {
            return false;
        }
        return this.permisos.add(permiso);
    }

    public boolean revocarPermiso(Permiso permiso) {
        if (permiso == null) {
            return false;
        }
        return this.permisos.remove(permiso);
    }

    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    public Set<Permiso> getPermisos() { return permisos; }
    public void setPermisos(Set<Permiso> permisos) {
        this.permisos = (permisos != null) ? permisos : new HashSet<>();
    }
}
