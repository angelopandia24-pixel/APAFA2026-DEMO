package pe.edu.apafa.comunicacion.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.LocalDate;

@Entity(name = "ActaAsamblea")
@Table(name = "actas_asamblea")
public class ActaAsamblea extends BaseEntity {

    @ManyToOne(optional = false)
    private PublicacionOficial publicacion;

    private String numeroActa;
    private LocalDate fechaAsamblea;

    public ActaAsamblea() {
    }

    public PublicacionOficial getPublicacion() { return publicacion; }
    public void setPublicacion(PublicacionOficial publicacion) { this.publicacion = publicacion; }

    public String getNumeroActa() { return numeroActa; }
    public void setNumeroActa(String numeroActa) { this.numeroActa = numeroActa; }

    public LocalDate getFechaAsamblea() { return fechaAsamblea; }
    public void setFechaAsamblea(LocalDate fechaAsamblea) { this.fechaAsamblea = fechaAsamblea; }
}
