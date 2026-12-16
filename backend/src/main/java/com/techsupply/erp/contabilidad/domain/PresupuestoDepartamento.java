package com.techsupply.erp.contabilidad.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "presupuesto_departamento")
public class PresupuestoDepartamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "departamento_id", nullable = false)
    private UUID departamentoId;

    @Column(nullable = false)
    private Integer anio;

    @Column(nullable = false)
    private Integer mes;

    @Column(name = "monto_asignado", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoAsignado;

    @Column(name = "monto_comprometido", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoComprometido = BigDecimal.ZERO;

    @Column(name = "monto_ejercido", nullable = false, precision = 14, scale = 2)
    private BigDecimal montoEjercido = BigDecimal.ZERO;

    public UUID getId() { return id; }
    public UUID getDepartamentoId() { return departamentoId; }
    public void setDepartamentoId(UUID departamentoId) { this.departamentoId = departamentoId; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public Integer getMes() { return mes; }
    public void setMes(Integer mes) { this.mes = mes; }
    public BigDecimal getMontoAsignado() { return montoAsignado; }
    public void setMontoAsignado(BigDecimal montoAsignado) { this.montoAsignado = montoAsignado; }
    public BigDecimal getMontoComprometido() { return montoComprometido; }
    public void setMontoComprometido(BigDecimal montoComprometido) { this.montoComprometido = montoComprometido; }
    public BigDecimal getMontoEjercido() { return montoEjercido; }
    public void setMontoEjercido(BigDecimal montoEjercido) { this.montoEjercido = montoEjercido; }
}
