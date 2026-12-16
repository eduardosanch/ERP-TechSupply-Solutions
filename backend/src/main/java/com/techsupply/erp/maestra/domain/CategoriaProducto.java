package com.techsupply.erp.maestra.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "categoria_producto")
public class CategoriaProducto {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private Integer nivel;

    @Column(name = "categoria_padre_id")
    private UUID categoriaPadreId;

    @Column(nullable = false)
    private boolean activo = true;

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getNivel() { return nivel; }
    public void setNivel(Integer nivel) { this.nivel = nivel; }
    public UUID getCategoriaPadreId() { return categoriaPadreId; }
    public void setCategoriaPadreId(UUID categoriaPadreId) { this.categoriaPadreId = categoriaPadreId; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
