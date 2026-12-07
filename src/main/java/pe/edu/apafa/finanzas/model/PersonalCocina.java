package pe.edu.apafa.finanzas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import pe.edu.apafa.comun.model.BaseEntity;

import java.math.BigDecimal;

@Entity(name = "PersonalCocina")
@Table(name = "personal_cocina")
public class PersonalCocina extends BaseEntity {

    private String nombresCompletos;
    private String dni;
    private String cargo;

    @Column(precision = 12, scale = 2)
    private BigDecimal sueldoMensual;

    private boolean activo = true;

    public PersonalCocina() {
    }

    public String getNombresCompletos() { return nombresCompletos; }
    public void setNombresCompletos(String nombresCompletos) { this.nombresCompletos = nombresCompletos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public BigDecimal getSueldoMensual() { return sueldoMensual; }
    public void setSueldoMensual(BigDecimal sueldoMensual) { this.sueldoMensual = sueldoMensual; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
