package com.techsupply.erp.inventario.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "movimiento_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "stock_almacen_id", nullable = false)
    private UUID stockAlmacenId;

    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String motivo;

    @Column(name = "documento_origen_id")
    private UUID documentoOrigenId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "fecha_movimiento", nullable = false)
    private Instant fechaMovimiento;

    @PrePersist
    void onCreate() {
        if (this.fechaMovimiento == null) {
            this.fechaMovimiento = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public UUID getStockAlmacenId() { return stockAlmacenId; }
    public void setStockAlmacenId(UUID stockAlmacenId) { this.stockAlmacenId = stockAlmacenId; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public UUID getDocumentoOrigenId() { return documentoOrigenId; }
    public void setDocumentoOrigenId(UUID documentoOrigenId) { this.documentoOrigenId = documentoOrigenId; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public Instant getFechaMovimiento() { return fechaMovimiento; }
}
