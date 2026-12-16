package com.techsupply.erp.compras.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "detalle_requisicion")
public class DetalleRequisicion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "requisicion_id", nullable = false)
    private UUID requisicionId;

    @Column(name = "producto_id", nullable = false)
    private UUID productoId;

    @Column(name = "cantidad_solicitada", nullable = false)
    private Integer cantidadSolicitada;

    public UUID getId() { return id; }
    public UUID getRequisicionId() { return requisicionId; }
    public void setRequisicionId(UUID requisicionId) { this.requisicionId = requisicionId; }
    public UUID getProductoId() { return productoId; }
    public void setProductoId(UUID productoId) { this.productoId = productoId; }
    public Integer getCantidadSolicitada() { return cantidadSolicitada; }
    public void setCantidadSolicitada(Integer cantidadSolicitada) { this.cantidadSolicitada = cantidadSolicitada; }
}
