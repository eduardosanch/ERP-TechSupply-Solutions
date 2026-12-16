package com.techsupply.erp.ventas.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "factura")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "folio_interno", nullable = false, unique = true, length = 50)
    private String folioInterno;

    @Column(name = "orden_venta_id", nullable = false, unique = true)
    private UUID ordenVentaId;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "fecha_emision", nullable = false)
    private Instant fechaEmision;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal iva;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total;

    @Column(name = "estado_pago", nullable = false, length = 20)
    private String estadoPago = "PENDIENTE";

    @PrePersist
    void onCreate() {
        if (this.fechaEmision == null) {
            this.fechaEmision = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getFolioInterno() { return folioInterno; }
    public void setFolioInterno(String folioInterno) { this.folioInterno = folioInterno; }
    public UUID getOrdenVentaId() { return ordenVentaId; }
    public void setOrdenVentaId(UUID ordenVentaId) { this.ordenVentaId = ordenVentaId; }
    public UUID getClienteId() { return clienteId; }
    public void setClienteId(UUID clienteId) { this.clienteId = clienteId; }
    public Instant getFechaEmision() { return fechaEmision; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getIva() { return iva; }
    public void setIva(BigDecimal iva) { this.iva = iva; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getEstadoPago() { return estadoPago; }
    public void setEstadoPago(String estadoPago) { this.estadoPago = estadoPago; }
}
