package com.techsupply.erp.compras.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "detalle_devolucion")
public class DetalleDevolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "devolucion_id", nullable = false)
    private UUID devolucionId;

    @Column(name = "detalle_recepcion_id", nullable = false)
    private UUID detalleRecepcionId;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;

    public UUID getId() { return id; }
    public UUID getDevolucionId() { return devolucionId; }
    public void setDevolucionId(UUID devolucionId) { this.devolucionId = devolucionId; }
    public UUID getDetalleRecepcionId() { return detalleRecepcionId; }
    public void setDetalleRecepcionId(UUID detalleRecepcionId) { this.detalleRecepcionId = detalleRecepcionId; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
}
