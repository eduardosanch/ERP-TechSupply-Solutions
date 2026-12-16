package com.techsupply.erp.rrhh.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "empleado")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_empleado", nullable = false, unique = true, length = 30)
    private String numeroEmpleado;

    @Column(name = "nombre_completo", nullable = false, length = 160)
    private String nombreCompleto;

    @Column(name = "sede_id", nullable = false)
    private UUID sedeId;

    @Column(name = "departamento_id", nullable = false)
    private UUID departamentoId;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "dias_vacaciones_disponibles", nullable = false)
    private Integer diasVacacionesDisponibles = 12;

    @Column(nullable = false)
    private boolean activo = true;

    public UUID getId() { return id; }
    public String getNumeroEmpleado() { return numeroEmpleado; }
    public void setNumeroEmpleado(String numeroEmpleado) { this.numeroEmpleado = numeroEmpleado; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public UUID getSedeId() { return sedeId; }
    public void setSedeId(UUID sedeId) { this.sedeId = sedeId; }
    public UUID getDepartamentoId() { return departamentoId; }
    public void setDepartamentoId(UUID departamentoId) { this.departamentoId = departamentoId; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public Integer getDiasVacacionesDisponibles() { return diasVacacionesDisponibles; }
    public void setDiasVacacionesDisponibles(Integer diasVacacionesDisponibles) { this.diasVacacionesDisponibles = diasVacacionesDisponibles; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
