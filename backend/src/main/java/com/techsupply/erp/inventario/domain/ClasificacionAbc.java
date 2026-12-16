package com.techsupply.erp.inventario.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "clasificacion_abc")
public class ClasificacionAbc {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "producto_id", nullable = false, unique = true)
    private UUID productoId;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "categoria_abc", nullable = false, length = 1)
    private String categoriaAbc;

    @Column(name = "valor_consumo_anual", nullable = false, precision = 14, scale = 2)
    private BigDecimal valorConsumoAnual;

    @Column(name = "indice_rotacion", nullable = false, precision = 8, scale = 2)
    private BigDecimal indiceRotacion;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn;

    @PrePersist
    @PreUpdate
    void touch() {
        this.actualizadoEn = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getProductoId() { return productoId; }
    public void setProductoId(UUID productoId) { this.productoId = productoId; }
    public String getCategoriaAbc() { return categoriaAbc; }
    public void setCategoriaAbc(String categoriaAbc) { this.categoriaAbc = categoriaAbc; }
    public BigDecimal getValorConsumoAnual() { return valorConsumoAnual; }
    public void setValorConsumoAnual(BigDecimal valorConsumoAnual) { this.valorConsumoAnual = valorConsumoAnual; }
    public BigDecimal getIndiceRotacion() { return indiceRotacion; }
    public void setIndiceRotacion(BigDecimal indiceRotacion) { this.indiceRotacion = indiceRotacion; }
    public Instant getActualizadoEn() { return actualizadoEn; }
}
