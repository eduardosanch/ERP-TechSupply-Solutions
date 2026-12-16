package com.techsupply.erp.rrhh.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "nomina")
public class Nomina {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "periodo_inicio", nullable = false)
    private LocalDate periodoInicio;

    @Column(name = "periodo_fin", nullable = false)
    private LocalDate periodoFin;

    @Column(name = "fecha_pago_prevista")
    private LocalDate fechaPagoPrevista;

    @Column(name = "fecha_pago")
    private LocalDate fechaPago;

    @Column(name = "total_percepciones", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPercepciones;

    @Column(name = "total_deducciones", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDeducciones;

    @Column(name = "total_neto", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalNeto;

    @Column(nullable = false, length = 20)
    private String estado = "BORRADOR";

    @Column(name = "generada_por_id", nullable = false)
    private UUID generadaPorId;

    public UUID getId() { return id; }
    public LocalDate getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(LocalDate periodoInicio) { this.periodoInicio = periodoInicio; }
    public LocalDate getPeriodoFin() { return periodoFin; }
    public void setPeriodoFin(LocalDate periodoFin) { this.periodoFin = periodoFin; }
    public LocalDate getFechaPagoPrevista() { return fechaPagoPrevista; }
    public void setFechaPagoPrevista(LocalDate fechaPagoPrevista) { this.fechaPagoPrevista = fechaPagoPrevista; }
    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }
    public BigDecimal getTotalPercepciones() { return totalPercepciones; }
    public void setTotalPercepciones(BigDecimal totalPercepciones) { this.totalPercepciones = totalPercepciones; }
    public BigDecimal getTotalDeducciones() { return totalDeducciones; }
    public void setTotalDeducciones(BigDecimal totalDeducciones) { this.totalDeducciones = totalDeducciones; }
    public BigDecimal getTotalNeto() { return totalNeto; }
    public void setTotalNeto(BigDecimal totalNeto) { this.totalNeto = totalNeto; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public UUID getGeneradaPorId() { return generadaPorId; }
    public void setGeneradaPorId(UUID generadaPorId) { this.generadaPorId = generadaPorId; }
}
