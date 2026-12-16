package com.techsupply.erp.contabilidad.repository;

import com.techsupply.erp.contabilidad.domain.CuentaContable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CuentaContableRepository extends JpaRepository<CuentaContable, UUID>, JpaSpecificationExecutor<CuentaContable> {
    Optional<CuentaContable> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    List<CuentaContable> findAllByOrderByCodigoAsc();
}
