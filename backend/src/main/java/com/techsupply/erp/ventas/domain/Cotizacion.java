package com.techsupply.erp.ventas.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "cotizacion")
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String folio;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "vendedor_id", nullable = false)
    private UUID vendedorId;

    @Column(nullable = false)
    private Instant fecha;

    @Column(nullable = false)
    private LocalDate vigencia;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total;

    @Column(nullable = false, length = 25)
    private String estado = "VIGENTE";

    @PrePersist
    void onCreate() {
        if (this.fecha == null) {
            this.fecha = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public String getFolio() { return folio; }
    public void setFolio(String folio) { this.folio = folio; }
    public UUID getClienteId() { return clienteId; }
    public void setClienteId(UUID clienteId) { this.clienteId = clienteId; }
    public UUID getVendedorId() { return vendedorId; }
    public void setVendedorId(UUID vendedorId) { this.vendedorId = vendedorId; }
    public Instant getFecha() { return fecha; }
    public LocalDate getVigencia() { return vigencia; }
    public void setVigencia(LocalDate vigencia) { this.vigencia = vigencia; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
