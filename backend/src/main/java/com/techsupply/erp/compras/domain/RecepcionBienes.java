package com.techsupply.erp.compras.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "recepcion_bienes")
public class RecepcionBienes {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String folio;

    @Column(name = "orden_compra_id", nullable = false)
    private UUID ordenCompraId;

    @Column(name = "almacen_id", nullable = false)
    private UUID almacenId;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(name = "estado_calidad", nullable = false, length = 30)
    private String estadoCalidad;

    private String observaciones;

    @Column(name = "fecha_recepcion", nullable = false, updatable = false)
    private Instant fechaRecepcion = Instant.now();

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    public UUID getId() { return id; }
    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }
    public UUID getOrdenCompraId() { return ordenCompraId; }
    public void setOrdenCompraId(UUID ordenCompraId) { this.ordenCompraId = ordenCompraId; }
    public UUID getAlmacenId() { return almacenId; }
    public void setAlmacenId(UUID almacenId) { this.almacenId = almacenId; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getEstadoCalidad() { return estadoCalidad; }
    public void setEstadoCalidad(String estadoCalidad) { this.estadoCalidad = estadoCalidad; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public Instant getFechaRecepcion() { return fechaRecepcion; }
    public String getRequestHash() { return requestHash; }
    public void setRequestHash(String requestHash) { this.requestHash = requestHash; }
}
