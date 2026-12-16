package com.techsupply.erp.contabilidad.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "asiento_contable")
public class AsientoContable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_poliza", nullable = false, unique = true, length = 40)
    private String numeroPoliza;

    @Column(name = "periodo_id", nullable = false)
    private UUID periodoId;

    @Column(name = "documento_origen_id", nullable = false)
    private UUID documentoOrigenId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(nullable = false)
    private Instant fecha;

    @Column(nullable = false, length = 255)
    private String concepto;

    @Column(name = "es_automatico", nullable = false)
    private boolean esAutomatico = true;

    @PrePersist
    void onCreate() {
        if (this.fecha == null) {
            this.fecha = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getNumeroPoliza() { return numeroPoliza; }
    public void setNumeroPoliza(String numeroPoliza) { this.numeroPoliza = numeroPoliza; }
    public UUID getPeriodoId() { return periodoId; }
    public void setPeriodoId(UUID periodoId) { this.periodoId = periodoId; }
    public UUID getDocumentoOrigenId() { return documentoOrigenId; }
    public void setDocumentoOrigenId(UUID documentoOrigenId) { this.documentoOrigenId = documentoOrigenId; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public Instant getFecha() { return fecha; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public boolean isEsAutomatico() { return esAutomatico; }
    public void setEsAutomatico(boolean esAutomatico) { this.esAutomatico = esAutomatico; }
}
