package pe.edu.apafa.usuarios.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity(name = "Directivo")
@Table(name = "directivos")
public class Directivo extends Usuario {

    private String cargoDirectivo;
    private LocalDate fechaJuramentacion;

    public Directivo() {
    }

    @Override
    public String obtenerRolInstitucional() {
        String cargo = (cargoDirectivo != null && !cargoDirectivo.isBlank()) ? cargoDirectivo : "Miembro";
        return "Directivo de la APAFA (" + cargo + ")";
    }

    public String getCargoDirectivo() { return cargoDirectivo; }
    public void setCargoDirectivo(String cargoDirectivo) { this.cargoDirectivo = cargoDirectivo; }

    public LocalDate getFechaJuramentacion() { return fechaJuramentacion; }
    public void setFechaJuramentacion(LocalDate fechaJuramentacion) { this.fechaJuramentacion = fechaJuramentacion; }
}
