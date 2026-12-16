package com.techsupply.erp.maestra.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "ruta_entrega")
public class RutaEntrega {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "almacen_id", nullable = false)
    private UUID almacenId;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String zona;

    @Column(name = "tiempo_estimado_hrs", nullable = false)
    private Integer tiempoEstimadoHrs;

    @Column(nullable = false)
    private boolean activa = true;

    public UUID getId() { return id; }
    public UUID getAlmacenId() { return almacenId; }
    public void setAlmacenId(UUID almacenId) { this.almacenId = almacenId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public Integer getTiempoEstimadoHrs() { return tiempoEstimadoHrs; }
    public void setTiempoEstimadoHrs(Integer tiempoEstimadoHrs) { this.tiempoEstimadoHrs = tiempoEstimadoHrs; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
