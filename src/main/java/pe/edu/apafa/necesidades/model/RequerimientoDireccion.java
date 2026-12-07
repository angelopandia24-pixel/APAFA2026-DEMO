package pe.edu.apafa.necesidades.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.LocalDate;

@Entity(name = "RequerimientoDireccion")
@Table(name = "requerimientos_direccion")
public class RequerimientoDireccion extends BaseEntity {

    private String codigoOficio;
    private String emisor;

    @Column(length = 3000)
    private String detalleSolicitud;

    private LocalDate fechaRecepcion;
    private boolean derivadoACatalogo;

    @ManyToOne
    private NecesidadInstitucional necesidad;

    public RequerimientoDireccion() {
    }

    public boolean derivarANecesidad(NecesidadInstitucional necesidad) {
        if (necesidad == null) {
            return false;
        }
        this.necesidad = necesidad;
        this.derivadoACatalogo = true;
        return true;
    }

    public String getCodigoOficio() { return codigoOficio; }
    public void setCodigoOficio(String codigoOficio) { this.codigoOficio = codigoOficio; }

    public String getEmisor() { return emisor; }
    public void setEmisor(String emisor) { this.emisor = emisor; }

    public String getDetalleSolicitud() { return detalleSolicitud; }
    public void setDetalleSolicitud(String detalleSolicitud) { this.detalleSolicitud = detalleSolicitud; }

    public LocalDate getFechaRecepcion() { return fechaRecepcion; }
    public void setFechaRecepcion(LocalDate fechaRecepcion) { this.fechaRecepcion = fechaRecepcion; }

    public boolean isDerivadoACatalogo() { return derivadoACatalogo; }
    public void setDerivadoACatalogo(boolean derivadoACatalogo) { this.derivadoACatalogo = derivadoACatalogo; }

    public NecesidadInstitucional getNecesidad() { return necesidad; }
    public void setNecesidad(NecesidadInstitucional necesidad) { this.necesidad = necesidad; }
}
