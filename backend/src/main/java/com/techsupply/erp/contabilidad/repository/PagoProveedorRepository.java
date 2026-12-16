package com.techsupply.erp.contabilidad.repository;

import com.techsupply.erp.contabilidad.domain.PagoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PagoProveedorRepository extends JpaRepository<PagoProveedor, UUID>, JpaSpecificationExecutor<PagoProveedor> {
    Optional<PagoProveedor> findByIdempotencyKey(String idempotencyKey);
    List<PagoProveedor> findByCuentaPorPagarId(UUID cuentaPorPagarId);
}
