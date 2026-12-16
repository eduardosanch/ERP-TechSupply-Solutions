package com.techsupply.erp.inventario.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "detalle_conteo")
public class DetalleConteo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "conteo_id", nullable = false)
    private UUID conteoId;

    @Column(name = "producto_id", nullable = false)
    private UUID productoId;

    @Column(name = "stock_teorico", nullable = false)
    private Integer stockTeorico;

    @Column(name = "stock_fisico", nullable = false)
    private Integer stockFisico;

    @Column(nullable = false)
    private Integer diferencia;

    public UUID getId() { return id; }
    public UUID getConteoId() { return conteoId; }
    public void setConteoId(UUID conteoId) { this.conteoId = conteoId; }
    public UUID getProductoId() { return productoId; }
    public void setProductoId(UUID productoId) { this.productoId = productoId; }
    public Integer getStockTeorico() { return stockTeorico; }
    public void setStockTeorico(Integer stockTeorico) { this.stockTeorico = stockTeorico; }
    public Integer getStockFisico() { return stockFisico; }
    public void setStockFisico(Integer stockFisico) { this.stockFisico = stockFisico; }
    public Integer getDiferencia() { return diferencia; }
    public void setDiferencia(Integer diferencia) { this.diferencia = diferencia; }
}
