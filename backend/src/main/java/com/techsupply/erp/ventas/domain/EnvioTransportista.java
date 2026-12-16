package com.techsupply.erp.ventas.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "envio_transportista")
public class EnvioTransportista {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "remision_id", nullable = false, unique = true)
    private UUID remisionId;

    @Column(name = "numero_guia", length = 80)
    private String numeroGuia;

    @Column(nullable = false, length = 80)
    private String transportista;

    @Column(nullable = false, length = 35)
    private String estatus = "PENDIENTE_GUIA";

    @Column(name = "ultima_actualizacion", nullable = false)
    private Instant ultimaActualizacion;

    @PrePersist
    @PreUpdate
    void touch() {
        this.ultimaActualizacion = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getRemisionId() { return remisionId; }
    public void setRemisionId(UUID remisionId) { this.remisionId = remisionId; }
    public String getNumeroGuia() { return numeroGuia; }
    public void setNumeroGuia(String numeroGuia) { this.numeroGuia = numeroGuia; }
    public String getTransportista() { return transportista; }
    public void setTransportista(String transportista) { this.transportista = transportista; }
    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }
    public Instant getUltimaActualizacion() { return ultimaActualizacion; }
}
