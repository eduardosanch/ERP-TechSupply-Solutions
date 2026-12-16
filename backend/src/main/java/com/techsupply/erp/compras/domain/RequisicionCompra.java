package com.techsupply.erp.compras.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "requisicion_compra")
public class RequisicionCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String folio;

    @Column(name = "departamento_id", nullable = false)
    private UUID departamentoId;

    @Column(name = "solicitante_id")
    private UUID solicitanteId;

    @Column(nullable = false, length = 20)
    private String origen;

    @Column(nullable = false, length = 30)
    private String estado = "PENDIENTE";

    private String justificacion;

    @Column(name = "motivo_rechazo")
    private String motivoRechazo;

    @Column(nullable = false, updatable = false)
    private Instant fecha = Instant.now();

    @Column(name = "almacen_id")
    private UUID almacenId;

    public UUID getId() { return id; }
    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }
    public UUID getDepartamentoId() { return departamentoId; }
    public void setDepartamentoId(UUID departamentoId) { this.departamentoId = departamentoId; }
    public UUID getSolicitanteId() { return solicitanteId; }
    public void setSolicitanteId(UUID solicitanteId) { this.solicitanteId = solicitanteId; }
    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getJustificacion() { return justificacion; }
    public void setJustificacion(String justificacion) { this.justificacion = justificacion; }
    public String getMotivoRechazo() { return motivoRechazo; }
    public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = motivoRechazo; }
    public Instant getFecha() { return fecha; }
    public UUID getAlmacenId() { return almacenId; }
    public void setAlmacenId(UUID almacenId) { this.almacenId = almacenId; }
}
