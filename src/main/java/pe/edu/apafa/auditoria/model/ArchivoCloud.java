package pe.edu.apafa.auditoria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.Instant;

@Entity(name = "ArchivoCloud")
@Table(name = "archivos_cloud")
public class ArchivoCloud extends BaseEntity {

    private String nombreOriginal;
    private String tipoMime;
    private long tamanioBytes;

    @Column(nullable = false, length = 1500)
    private String urlPublica;

    private Instant fechaCarga = Instant.now();

    public ArchivoCloud() {
    }

    public String obtenerUrlSegura() {
        return urlPublica;
    }

    public String getNombreOriginal() { return nombreOriginal; }
    public void setNombreOriginal(String nombreOriginal) { this.nombreOriginal = nombreOriginal; }

    public String getTipoMime() { return tipoMime; }
    public void setTipoMime(String tipoMime) { this.tipoMime = tipoMime; }

    public long getTamanioBytes() { return tamanioBytes; }
    public void setTamanioBytes(long tamanioBytes) { this.tamanioBytes = tamanioBytes; }

    public String getUrlPublica() { return urlPublica; }
    public void setUrlPublica(String urlPublica) { this.urlPublica = urlPublica; }

    public Instant getFechaCarga() { return fechaCarga; }
    public void setFechaCarga(Instant fechaCarga) { this.fechaCarga = fechaCarga; }
}
