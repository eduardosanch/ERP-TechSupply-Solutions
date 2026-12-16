package com.techsupply.erp.contabilidad.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "cuenta_contable")
public class CuentaContable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 140)
    private String nombre;

    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(nullable = false, length = 20)
    private String naturaleza;

    @Column(nullable = false)
    private Integer nivel;

    @Column(name = "cuenta_padre_id")
    private UUID cuentaPadreId;

    @Column(nullable = false)
    private boolean activo = true;

    public UUID getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getNaturaleza() { return naturaleza; }
    public void setNaturaleza(String naturaleza) { this.naturaleza = naturaleza; }
    public Integer getNivel() { return nivel; }
    public void setNivel(Integer nivel) { this.nivel = nivel; }
    public UUID getCuentaPadreId() { return cuentaPadreId; }
    public void setCuentaPadreId(UUID cuentaPadreId) { this.cuentaPadreId = cuentaPadreId; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
