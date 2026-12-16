package com.techsupply.erp.seguridad.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "permiso", uniqueConstraints = @UniqueConstraint(columnNames = {"modulo", "recurso", "accion"}))
public class Permiso {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String modulo;

    @Column(nullable = false, length = 60)
    private String recurso;

    @Column(nullable = false, length = 30)
    private String accion;

    public UUID getId() { return id; }
    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }
    public String getRecurso() { return recurso; }
    public void setRecurso(String recurso) { this.recurso = recurso; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    public String getCodigo() {
        return modulo + ":" + recurso + ":" + accion;
    }
}
