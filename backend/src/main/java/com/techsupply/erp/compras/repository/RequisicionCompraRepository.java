package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.RequisicionCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface RequisicionCompraRepository extends JpaRepository<RequisicionCompra, UUID>, JpaSpecificationExecutor<RequisicionCompra> {
    boolean existsByFolio(String folio);
    long countByFolioStartingWith(String prefix);
}
