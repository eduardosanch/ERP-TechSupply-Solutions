package com.techsupply.erp.compras.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "requisicion_automatica_activa")
@IdClass(RequisicionAutomaticaActivaId.class)
public class RequisicionAutomaticaActiva {

    @Id
    @Column(name = "producto_id", nullable = false)
    private UUID productoId;

    @Id
    @Column(name = "almacen_id", nullable = false)
    private UUID almacenId;

    @Column(name = "requisicion_id", nullable = false)
    private UUID requisicionId;

    public UUID getProductoId() { return productoId; }
    public void setProductoId(UUID productoId) { this.productoId = productoId; }
    public UUID getAlmacenId() { return almacenId; }
    public void setAlmacenId(UUID almacenId) { this.almacenId = almacenId; }
    public UUID getRequisicionId() { return requisicionId; }
    public void setRequisicionId(UUID requisicionId) { this.requisicionId = requisicionId; }
}
