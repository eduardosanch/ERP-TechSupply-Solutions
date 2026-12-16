package com.techsupply.erp.inventario.repository;

import com.techsupply.erp.inventario.domain.ClasificacionAbc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ClasificacionAbcRepository extends JpaRepository<ClasificacionAbc, UUID>, JpaSpecificationExecutor<ClasificacionAbc> {
    Optional<ClasificacionAbc> findByProductoId(UUID productoId);
}
