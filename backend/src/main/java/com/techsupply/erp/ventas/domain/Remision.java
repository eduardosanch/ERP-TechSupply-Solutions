package com.techsupply.erp.ventas.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "remision")
public class Remision {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String folio;

    @Column(name = "orden_venta_id", nullable = false, unique = true)
    private UUID ordenVentaId;

    @Column(name = "ruta_entrega_id")
    private UUID rutaEntregaId;

    @Column(name = "fecha_despacho", nullable = false)
    private Instant fechaDespacho;

    @PrePersist
    void onCreate() {
        if (this.fechaDespacho == null) {
            this.fechaDespacho = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }
    public UUID getOrdenVentaId() { return ordenVentaId; }
    public void setOrdenVentaId(UUID ordenVentaId) { this.ordenVentaId = ordenVentaId; }
    public UUID getRutaEntregaId() { return rutaEntregaId; }
    public void setRutaEntregaId(UUID rutaEntregaId) { this.rutaEntregaId = rutaEntregaId; }
    public Instant getFechaDespacho() { return fechaDespacho; }
}
