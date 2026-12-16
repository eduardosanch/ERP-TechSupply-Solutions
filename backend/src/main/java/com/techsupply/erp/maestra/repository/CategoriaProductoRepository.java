package com.techsupply.erp.maestra.repository;

import com.techsupply.erp.maestra.domain.CategoriaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, UUID>, JpaSpecificationExecutor<CategoriaProducto> {
    List<CategoriaProducto> findAllByOrderByNivelAscNombreAsc();
}
