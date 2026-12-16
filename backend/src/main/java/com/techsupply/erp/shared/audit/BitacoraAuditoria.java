package com.techsupply.erp.shared.audit;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "bitacora_auditoria")
public class BitacoraAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "usuario_id", updatable = false)
    private UUID usuarioId;

    @Column(nullable = false, length = 80, updatable = false)
    private String entidad;

    @Column(name = "entidad_id", updatable = false)
    private UUID entidadId;

    @Column(nullable = false, length = 40, updatable = false)
    private String accion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "valor_anterior", columnDefinition = "jsonb", updatable = false)
    private Map<String, Object> valorAnterior;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "valor_nuevo", columnDefinition = "jsonb", updatable = false)
    private Map<String, Object> valorNuevo;

    @Column(name = "ip_origen", length = 45, updatable = false)
    private String ipOrigen;

    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private Instant fechaHora = Instant.now();

    public UUID getId() { return id; }
    public UUID getUsuarioId() { return usuarioId; }
    public void setUsuarioId(UUID usuarioId) { this.usuarioId = usuarioId; }
    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public UUID getEntidadId() { return entidadId; }
    public void setEntidadId(UUID entidadId) { this.entidadId = entidadId; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public Map<String, Object> getValorAnterior() { return valorAnterior; }
    public void setValorAnterior(Map<String, Object> valorAnterior) { this.valorAnterior = valorAnterior; }
    public Map<String, Object> getValorNuevo() { return valorNuevo; }
    public void setValorNuevo(Map<String, Object> valorNuevo) { this.valorNuevo = valorNuevo; }
    public String getIpOrigen() { return ipOrigen; }
    public void setIpOrigen(String ipOrigen) { this.ipOrigen = ipOrigen; }
    public Instant getFechaHora() { return fechaHora; }
}
