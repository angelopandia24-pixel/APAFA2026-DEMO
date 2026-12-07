package pe.edu.apafa.comun.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Clase base abstracta para todas las entidades del dominio.
 * Implementa el pilar de Abstracción y Encapsulamiento común.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();

    protected BaseEntity() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.creadoEn == null) {
            this.creadoEn = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }
}
