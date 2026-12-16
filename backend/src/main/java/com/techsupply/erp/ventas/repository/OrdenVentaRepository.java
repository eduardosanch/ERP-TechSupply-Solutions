package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.OrdenVenta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface OrdenVentaRepository extends JpaRepository<OrdenVenta, UUID>, JpaSpecificationExecutor<OrdenVenta> {
    boolean existsByFolio(String folio);
    Optional<OrdenVenta> findByIdempotencyKey(String idempotencyKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrdenVenta o WHERE o.id = :id")
    Optional<OrdenVenta> findByIdForUpdate(@Param("id") UUID id);
}
