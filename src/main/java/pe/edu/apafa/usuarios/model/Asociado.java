package pe.edu.apafa.usuarios.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity(name = "Asociado")
@Table(name = "asociados")
public class Asociado extends Usuario {

    private String codigoPadron;

    public Asociado() {
    }

    @Override
    public String obtenerRolInstitucional() {
        String padron = (codigoPadron != null && !codigoPadron.isBlank()) ? codigoPadron : "S/N";
        return "Asociado / Padre de Familia (Padrón: " + padron + ")";
    }

    public String getCodigoPadron() { return codigoPadron; }
    public void setCodigoPadron(String codigoPadron) { this.codigoPadron = codigoPadron; }
}
