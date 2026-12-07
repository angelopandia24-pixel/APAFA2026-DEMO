package pe.edu.apafa.comunicacion.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.LocalDateTime;

@Entity(name = "Convocatoria")
@Table(name = "convocatorias")
public class Convocatoria extends BaseEntity {

    @ManyToOne(optional = false)
    private PublicacionOficial publicacion;

    private String tipoAsamblea;
    private LocalDateTime fechaAsamblea;
    private String lugar;

    public Convocatoria() {
    }

    public PublicacionOficial getPublicacion() { return publicacion; }
    public void setPublicacion(PublicacionOficial publicacion) { this.publicacion = publicacion; }

    public String getTipoAsamblea() { return tipoAsamblea; }
    public void setTipoAsamblea(String tipoAsamblea) { this.tipoAsamblea = tipoAsamblea; }

    public LocalDateTime getFechaAsamblea() { return fechaAsamblea; }
    public void setFechaAsamblea(LocalDateTime fechaAsamblea) { this.fechaAsamblea = fechaAsamblea; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }
}
