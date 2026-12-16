package com.techsupply.erp.maestra.repository;

import com.techsupply.erp.maestra.domain.Almacen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface AlmacenRepository extends JpaRepository<Almacen, UUID>, JpaSpecificationExecutor<Almacen> {
    List<Almacen> findAllByOrderByCodigoAsc();
    List<Almacen> findBySedeId(UUID sedeId);
    boolean existsByCodigo(String codigo);
    boolean existsByCodigoAndIdNot(String codigo, UUID id);
}
