package com.techsupply.erp.inventario.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stock_almacen", uniqueConstraints = @UniqueConstraint(columnNames = {"producto_id", "almacen_id"}))
public class StockAlmacen {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "producto_id", nullable = false)
    private UUID productoId;

    @Column(name = "almacen_id", nullable = false)
    private UUID almacenId;

    @Column(name = "cantidad_fisica", nullable = false)
    private Integer cantidadFisica = 0;

    @Column(name = "cantidad_reservada", nullable = false)
    private Integer cantidadReservada = 0;

    @Column(name = "ultima_actualizacion", nullable = false)
    private Instant ultimaActualizacion;

    @PrePersist
    @PreUpdate
    void touch() {
        this.ultimaActualizacion = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getProductoId() { return productoId; }
    public void setProductoId(UUID productoId) { this.productoId = productoId; }
    public UUID getAlmacenId() { return almacenId; }
    public void setAlmacenId(UUID almacenId) { this.almacenId = almacenId; }
    public Integer getCantidadFisica() { return cantidadFisica; }
    public void setCantidadFisica(Integer cantidadFisica) { this.cantidadFisica = cantidadFisica; }
    public Integer getCantidadReservada() { return cantidadReservada; }
    public void setCantidadReservada(Integer cantidadReservada) { this.cantidadReservada = cantidadReservada; }
    public Instant getUltimaActualizacion() { return ultimaActualizacion; }

    /** Invariante del agregado: el stock disponible nunca puede ser negativo. */
    public int disponible() { return cantidadFisica - cantidadReservada; }
    public void reservar(int cantidad) {
        if (cantidad <= 0 || cantidad > disponible()) throw new com.techsupply.erp.shared.exception.BusinessException("Stock disponible insuficiente");
        cantidadReservada += cantidad;
    }
    public void liberar(int cantidad) {
        if (cantidad <= 0 || cantidad > cantidadReservada) throw new com.techsupply.erp.shared.exception.BusinessException("Reserva inconsistente");
        cantidadReservada -= cantidad;
    }
    public void despachar(int cantidad) {
        if (cantidad <= 0 || cantidad > cantidadReservada || cantidad > cantidadFisica) throw new com.techsupply.erp.shared.exception.BusinessException("Stock o reserva insuficiente para despacho");
        cantidadReservada -= cantidad;
        cantidadFisica -= cantidad;
    }
}
