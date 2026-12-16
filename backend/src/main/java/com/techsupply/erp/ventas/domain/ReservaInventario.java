package com.techsupply.erp.ventas.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reserva_inventario")
public class ReservaInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "stock_almacen_id", nullable = false)
    private UUID stockAlmacenId;

    @Column(name = "detalle_orden_venta_id", nullable = false, unique = true)
    private UUID detalleOrdenVentaId;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, length = 25)
    private String estado = "ACTIVA";

    @Column(name = "fecha_reserva", nullable = false)
    private Instant fechaReserva;

    @PrePersist
    void onCreate() {
        if (this.fechaReserva == null) {
            this.fechaReserva = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public UUID getStockAlmacenId() { return stockAlmacenId; }
    public void setStockAlmacenId(UUID stockAlmacenId) { this.stockAlmacenId = stockAlmacenId; }
    public UUID getDetalleOrdenVentaId() { return detalleOrdenVentaId; }
    public void setDetalleOrdenVentaId(UUID detalleOrdenVentaId) { this.detalleOrdenVentaId = detalleOrdenVentaId; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Instant getFechaReserva() { return fechaReserva; }
}
