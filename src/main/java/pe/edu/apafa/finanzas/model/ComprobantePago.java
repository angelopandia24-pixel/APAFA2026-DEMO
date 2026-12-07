package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

@Entity(name = "ComprobantePago")
@Table(name = "comprobantes_pago")
public class ComprobantePago extends BaseEntity {

    private String tipoComprobante;

    private String numeroSerie;

    @Column(nullable = false)
    private String urlArchivoDigital;

    private String rucEmisor;

    public ComprobantePago() {
    }

    public boolean validarComprobante() {
        return urlArchivoDigital != null && !urlArchivoDigital.isBlank();
    }

    public String obtenerUrlDescarga() {
        return urlArchivoDigital;
    }

    public String getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(String tipoComprobante) { this.tipoComprobante = tipoComprobante; }

    public String getNumeroSerie() { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie) { this.numeroSerie = numeroSerie; }

    public String getUrlArchivoDigital() { return urlArchivoDigital; }
    public void setUrlArchivoDigital(String urlArchivoDigital) { this.urlArchivoDigital = urlArchivoDigital; }

    public String getRucEmisor() { return rucEmisor; }
    public void setRucEmisor(String rucEmisor) { this.rucEmisor = rucEmisor; }
}
