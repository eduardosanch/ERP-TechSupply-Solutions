package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.RecepcionBienes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface RecepcionBienesRepository extends JpaRepository<RecepcionBienes, UUID>, JpaSpecificationExecutor<RecepcionBienes> {
    Optional<RecepcionBienes> findByIdempotencyKey(String idempotencyKey);
    boolean existsByFolio(String folio);
}
