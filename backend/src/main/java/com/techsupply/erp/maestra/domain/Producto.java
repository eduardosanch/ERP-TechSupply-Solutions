package com.techsupply.erp.maestra.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "categoria_id", nullable = false)
    private UUID categoriaId;

    @Column(name = "proveedor_id", nullable = false)
    private UUID proveedorId;

    @Column(nullable = false, unique = true, length = 60)
    private String sku;

    @Column(name = "codigo_barras", unique = true, length = 80)
    private String codigoBarras;

    @Column(nullable = false, length = 180)
    private String nombre;

    @Column(name = "precio_compra_base", nullable = false, precision = 14, scale = 2)
    private BigDecimal precioCompraBase;

    @Column(name = "precio_venta", nullable = false, precision = 14, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 0;

    @Column(name = "dias_obsolescencia", nullable = false)
    private Integer diasObsolescencia = 180;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();

    public UUID getId() { return id; }
    public UUID getCategoriaId() { return categoriaId; }
    public void setCategoriaId(UUID categoriaId) { this.categoriaId = categoriaId; }
    public UUID getProveedorId() { return proveedorId; }
    public void setProveedorId(UUID proveedorId) { this.proveedorId = proveedorId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getPrecioCompraBase() { return precioCompraBase; }
    public void setPrecioCompraBase(BigDecimal precioCompraBase) { this.precioCompraBase = precioCompraBase; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }
    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }
    public Integer getDiasObsolescencia() { return diasObsolescencia; }
    public void setDiasObsolescencia(Integer diasObsolescencia) { this.diasObsolescencia = diasObsolescencia; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public Instant getCreadoEn() { return creadoEn; }
}
