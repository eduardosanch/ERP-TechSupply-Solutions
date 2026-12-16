package com.techsupply.erp.shared.document;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "documento_origen", uniqueConstraints = @UniqueConstraint(columnNames = {"tipo_documento", "documento_id"}))
public class DocumentoOrigen {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tipo_documento", nullable = false, length = 40)
    private String tipoDocumento;

    @Column(name = "documento_id", nullable = false)
    private UUID documentoId;

    @Column(name = "folio_externo", nullable = false, length = 60)
    private String folioExterno;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    @PrePersist
    void onCreate() {
        if (this.fechaEvento == null) {
            this.fechaEvento = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public UUID getDocumentoId() { return documentoId; }
    public void setDocumentoId(UUID documentoId) { this.documentoId = documentoId; }
    public String getFolioExterno() { return folioExterno; }
    public void setFolioExterno(String folioExterno) { this.folioExterno = folioExterno; }
    public Instant getFechaEvento() { return fechaEvento; }
}
