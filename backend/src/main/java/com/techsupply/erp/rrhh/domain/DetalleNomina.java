package com.techsupply.erp.rrhh.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "detalle_nomina", uniqueConstraints = @UniqueConstraint(columnNames = {"nomina_id", "empleado_id"}))
public class DetalleNomina {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "nomina_id", nullable = false)
    private UUID nominaId;

    @Column(name = "empleado_id", nullable = false)
    private UUID empleadoId;

    @Column(name = "departamento_id", nullable = false)
    private UUID departamentoId;

    @Column(name = "sueldo_bruto", nullable = false, precision = 14, scale = 2)
    private BigDecimal sueldoBruto;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal deducciones;

    @Column(name = "neto_a_pagar", nullable = false, precision = 14, scale = 2)
    private BigDecimal netoAPagar;

    public UUID getId() { return id; }
    public UUID getNominaId() { return nominaId; }
    public void setNominaId(UUID nominaId) { this.nominaId = nominaId; }
    public UUID getEmpleadoId() { return empleadoId; }
    public void setEmpleadoId(UUID empleadoId) { this.empleadoId = empleadoId; }
    public UUID getDepartamentoId() { return departamentoId; }
    public void setDepartamentoId(UUID departamentoId) { this.departamentoId = departamentoId; }
    public BigDecimal getSueldoBruto() { return sueldoBruto; }
    public void setSueldoBruto(BigDecimal sueldoBruto) { this.sueldoBruto = sueldoBruto; }
    public BigDecimal getDeducciones() { return deducciones; }
    public void setDeducciones(BigDecimal deducciones) { this.deducciones = deducciones; }
    public BigDecimal getNetoAPagar() { return netoAPagar; }
    public void setNetoAPagar(BigDecimal netoAPagar) { this.netoAPagar = netoAPagar; }
}
