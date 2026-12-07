package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

@Entity(name = "EquipoDeportivo")
@Table(name = "equipos_deportivos")
public class EquipoDeportivo extends BaseEntity {

    @ManyToOne(optional = false)
    private ActividadInstitucional actividad;

    private String nombreEquipo;
    private String disciplina;
    private String delegadoAbono;

    public EquipoDeportivo() {
    }

    public ActividadInstitucional getActividad() { return actividad; }
    public void setActividad(ActividadInstitucional actividad) { this.actividad = actividad; }

    public String getNombreEquipo() { return nombreEquipo; }
    public void setNombreEquipo(String nombreEquipo) { this.nombreEquipo = nombreEquipo; }

    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }

    public String getDelegadoAbono() { return delegadoAbono; }
    public void setDelegadoAbono(String delegadoAbono) { this.delegadoAbono = delegadoAbono; }
}
