package com.techsupply.erp.contabilidad.repository;

import com.techsupply.erp.contabilidad.domain.AsientoContable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface AsientoContableRepository extends JpaRepository<AsientoContable, UUID>, JpaSpecificationExecutor<AsientoContable> {
    boolean existsByNumeroPoliza(String numeroPoliza);
    Optional<AsientoContable> findByDocumentoOrigenIdAndEsAutomaticoTrue(UUID documentoOrigenId);
}
