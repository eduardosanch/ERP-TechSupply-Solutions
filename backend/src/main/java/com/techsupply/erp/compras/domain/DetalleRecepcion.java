package com.techsupply.erp.compras.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "detalle_recepcion")
public class DetalleRecepcion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "recepcion_id", nullable = false)
    private UUID recepcionId;

    @Column(name = "detalle_orden_compra_id", nullable = false)
    private UUID detalleOrdenCompraId;

    @Column(name = "cantidad_recibida", nullable = false)
    private Integer cantidadRecibida;

    @Column(name = "cantidad_aceptada", nullable = false)
    private Integer cantidadAceptada;

    @Column(name = "cantidad_rechazada", nullable = false)
    private Integer cantidadRechazada;

    @Column(name = "precio_verificado", nullable = false, precision = 14, scale = 2)
    private BigDecimal precioVerificado;

    @Column(name = "estado_calidad", nullable = false, length = 30)
    private String estadoCalidad;

    public UUID getId() { return id; }
    public UUID getRecepcionId() { return recepcionId; }
    public void setRecepcionId(UUID recepcionId) { this.recepcionId = recepcionId; }
    public UUID getDetalleOrdenCompraId() { return detalleOrdenCompraId; }
    public void setDetalleOrdenCompraId(UUID detalleOrdenCompraId) { this.detalleOrdenCompraId = detalleOrdenCompraId; }
    public Integer getCantidadRecibida() { return cantidadRecibida; }
    public void setCantidadRecibida(Integer cantidadRecibida) { this.cantidadRecibida = cantidadRecibida; }
    public Integer getCantidadAceptada() { return cantidadAceptada; }
    public void setCantidadAceptada(Integer cantidadAceptada) { this.cantidadAceptada = cantidadAceptada; }
    public Integer getCantidadRechazada() { return cantidadRechazada; }
    public void setCantidadRechazada(Integer cantidadRechazada) { this.cantidadRechazada = cantidadRechazada; }
    public BigDecimal getPrecioVerificado() { return precioVerificado; }
    public void setPrecioVerificado(BigDecimal precioVerificado) { this.precioVerificado = precioVerificado; }
    public String getEstadoCalidad() { return estadoCalidad; }
    public void setEstadoCalidad(String estadoCalidad) { this.estadoCalidad = estadoCalidad; }
}
