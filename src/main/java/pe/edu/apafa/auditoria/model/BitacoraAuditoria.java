package pe.edu.apafa.auditoria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;
import pe.edu.apafa.comun.model.BaseEntity;

import java.time.Instant;

/**
 * Registro inmutable de auditoría.
 * No expone setters públicos para proteger la integridad de la bitácora.
 */
@Entity(name = "BitacoraAuditoria")
@Immutable
@Table(name = "bitacora_auditoria")
public class BitacoraAuditoria extends BaseEntity {

    @Column(updatable = false)
    private String usuarioAccion;

    @Column(updatable = false)
    private String tipoOperacion;

    @Column(updatable = false)
    private String moduloAfectado;

    @Column(length = 4000, updatable = false)
    private String descripcionDetallada;

    @Column(updatable = false)
    private String direccionIP;

    @Column(updatable = false)
    private Instant fechaHora = Instant.now();

    protected BitacoraAuditoria() {
    }

    private BitacoraAuditoria(String usuarioAccion, String tipoOperacion, String moduloAfectado,
                              String descripcionDetallada, String direccionIP) {
        this.usuarioAccion = usuarioAccion;
        this.tipoOperacion = tipoOperacion;
        this.moduloAfectado = moduloAfectado;
        this.descripcionDetallada = descripcionDetallada;
        this.direccionIP = direccionIP;
        this.fechaHora = Instant.now();
    }

    public static BitacoraAuditoria registrarEvento(String usuarioAccion, String tipoOperacion,
                                                    String moduloAfectado, String descripcionDetallada,
                                                    String direccionIP) {
        return new BitacoraAuditoria(usuarioAccion, tipoOperacion, moduloAfectado, descripcionDetallada, direccionIP);
    }

    public String getUsuarioAccion() { return usuarioAccion; }
    public String getTipoOperacion() { return tipoOperacion; }
    public String getModuloAfectado() { return moduloAfectado; }
    public String getDescripcionDetallada() { return descripcionDetallada; }
    public String getDireccionIP() { return direccionIP; }
    public Instant getFechaHora() { return fechaHora; }
}
