package com.techsupply.erp.rrhh.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "solicitud_vacaciones")
public class SolicitudVacaciones {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "empleado_id", nullable = false)
    private UUID empleadoId;

    @Column(name = "aprobador_id")
    private UUID aprobadorId;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "dias_solicitados", nullable = false)
    private Integer diasSolicitados;

    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    public UUID getId() { return id; }
    public UUID getEmpleadoId() { return empleadoId; }
    public void setEmpleadoId(UUID empleadoId) { this.empleadoId = empleadoId; }
    public UUID getAprobadorId() { return aprobadorId; }
    public void setAprobadorId(UUID aprobadorId) { this.aprobadorId = aprobadorId; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public Integer getDiasSolicitados() { return diasSolicitados; }
    public void setDiasSolicitados(Integer diasSolicitados) { this.diasSolicitados = diasSolicitados; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
