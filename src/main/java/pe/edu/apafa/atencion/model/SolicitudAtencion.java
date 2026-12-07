package pe.edu.apafa.atencion.model;

import jakarta.persistence.*;
import pe.edu.apafa.comun.model.BaseEntity;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes_atencion")
public class SolicitudAtencion extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String codigoSeguimiento;

    @Column(nullable = false)
    private String tipoSolicitante; // ESTUDIANTE, DOCENTE, PADRE

    @Column(nullable = false, length = 15)
    private String dni;

    @Column(nullable = false)
    private String nombresCompletos;

    private String gradoArea;

    private String telefonoContacto;

    @Column(nullable = false)
    private String asunto;

    @Column(nullable = false, length = 1500)
    private String descripcion;

    private String urlCorroborante;

    private String nombreArchivoCorroborante;

    @Column(nullable = false)
    private String estado = "PENDIENTE"; // PENDIENTE, EN_REVISION, ATENDIDO, OBSERVADO

    @Column(length = 1500)
    private String respuestaEncargado;

    private String atendidoPor;

    private LocalDateTime fechaRegistro = LocalDateTime.now();

    private LocalDateTime fechaAtencion;

    public String getCodigoSeguimiento() { return codigoSeguimiento; }
    public void setCodigoSeguimiento(String codigoSeguimiento) { this.codigoSeguimiento = codigoSeguimiento; }
    public String getTipoSolicitante() { return tipoSolicitante; }
    public void setTipoSolicitante(String tipoSolicitante) { this.tipoSolicitante = tipoSolicitante; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombresCompletos() { return nombresCompletos; }
    public void setNombresCompletos(String nombresCompletos) { this.nombresCompletos = nombresCompletos; }
    public String getGradoArea() { return gradoArea; }
    public void setGradoArea(String gradoArea) { this.gradoArea = gradoArea; }
    public String getTelefonoContacto() { return telefonoContacto; }
    public void setTelefonoContacto(String telefonoContacto) { this.telefonoContacto = telefonoContacto; }
    public String getAsunto() { return asunto; }
    public void setAsunto(String asunto) { this.asunto = asunto; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getUrlCorroborante() { return urlCorroborante; }
    public void setUrlCorroborante(String urlCorroborante) { this.urlCorroborante = urlCorroborante; }
    public String getNombreArchivoCorroborante() { return nombreArchivoCorroborante; }
    public void setNombreArchivoCorroborante(String nombreArchivoCorroborante) { this.nombreArchivoCorroborante = nombreArchivoCorroborante; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getRespuestaEncargado() { return respuestaEncargado; }
    public void setRespuestaEncargado(String respuestaEncargado) { this.respuestaEncargado = respuestaEncargado; }
    public String getAtendidoPor() { return atendidoPor; }
    public void setAtendidoPor(String atendidoPor) { this.atendidoPor = atendidoPor; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public LocalDateTime getFechaAtencion() { return fechaAtencion; }
    public void setFechaAtencion(LocalDateTime fechaAtencion) { this.fechaAtencion = fechaAtencion; }
}