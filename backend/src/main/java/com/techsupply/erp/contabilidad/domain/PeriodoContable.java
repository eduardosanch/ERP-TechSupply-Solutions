package com.techsupply.erp.contabilidad.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "periodo_contable", uniqueConstraints = @UniqueConstraint(columnNames = {"anio", "mes"}))
public class PeriodoContable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private Integer anio;

    @Column(nullable = false)
    private Integer mes;

    @Column(nullable = false, length = 20)
    private String estado = "ABIERTO";

    public UUID getId() { return id; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public Integer getMes() { return mes; }
    public void setMes(Integer mes) { this.mes = mes; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
