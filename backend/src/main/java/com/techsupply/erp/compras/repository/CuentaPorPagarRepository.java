package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.CuentaPorPagar;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CuentaPorPagarRepository extends JpaRepository<CuentaPorPagar, UUID>, JpaSpecificationExecutor<CuentaPorPagar> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CuentaPorPagar c WHERE c.id = :id")
    Optional<CuentaPorPagar> findByIdForUpdate(@Param("id") UUID id);
}
