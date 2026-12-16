package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.Remision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface RemisionRepository extends JpaRepository<Remision, UUID>, JpaSpecificationExecutor<Remision> {
    boolean existsByFolio(String folio);
    Optional<Remision> findByOrdenVentaId(UUID ordenVentaId);
}
