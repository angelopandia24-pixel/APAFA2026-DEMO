package pe.edu.apafa.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

@Entity(name = "Permiso")
@Table(name = "permisos")
public class Permiso extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String codigoPermiso;

    private String modulo;

    private String descripcion;

    public Permiso() {
    }

    public boolean registrarPermiso() {
        return codigoPermiso != null && !codigoPermiso.isBlank();
    }

    public String getCodigoPermiso() { return codigoPermiso; }
    public void setCodigoPermiso(String codigoPermiso) { this.codigoPermiso = codigoPermiso; }

    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
