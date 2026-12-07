package pe.edu.apafa.usuarios.model;

import jakarta.persistence.*;
import pe.edu.apafa.comun.model.BaseEntity;

@Entity(name = "Estudiante")
@Table(name = "estudiantes")
public class Estudiante extends BaseEntity {

    private String dni;

    @Column(nullable = false)
    private String nombres;

    @Column(nullable = false)
    private String apellidos;

    private String grado;

    private String seccion;

    private String estado = "MATRICULADO";

    @ManyToOne
    private Usuario apoderado;

    public Estudiante() {
    }

    public boolean registrarEstudiante() {
        return nombres != null && !nombres.isBlank() && apellidos != null && !apellidos.isBlank();
    }

    public boolean vincularApoderado(Usuario apoderado) {
        if (apoderado == null) {
            return false;
        }
        this.apoderado = apoderado;
        return true;
    }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getGrado() { return grado; }
    public void setGrado(String grado) { this.grado = grado; }

    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Usuario getApoderado() { return apoderado; }
    public void setApoderado(Usuario apoderado) { this.apoderado = apoderado; }
}
