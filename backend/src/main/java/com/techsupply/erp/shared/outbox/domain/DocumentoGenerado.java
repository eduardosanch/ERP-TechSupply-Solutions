package com.techsupply.erp.shared.outbox.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "documento_generado")
public class DocumentoGenerado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tarea_id", nullable = false, unique = true)
    private UUID tareaId;

    @Column(name = "documento_origen_id")
    private UUID documentoOrigenId;

    @Column(name = "clave_almacenamiento", nullable = false, unique = true)
    private String claveAlmacenamiento;

    @Column(nullable = false, length = 10)
    private String formato;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();

    public UUID getId() { return id; }
    public UUID getTareaId() { return tareaId; }
    public void setTareaId(UUID tareaId) { this.tareaId = tareaId; }
    public UUID getDocumentoOrigenId() { return documentoOrigenId; }
    public void setDocumentoOrigenId(UUID documentoOrigenId) { this.documentoOrigenId = documentoOrigenId; }
    public String getClaveAlmacenamiento() { return claveAlmacenamiento; }
    public void setClaveAlmacenamiento(String claveAlmacenamiento) { this.claveAlmacenamiento = claveAlmacenamiento; }
    public String getFormato() { return formato; }
    public void setFormato(String formato) { this.formato = formato; }
    public Instant getCreadoEn() { return creadoEn; }
}
