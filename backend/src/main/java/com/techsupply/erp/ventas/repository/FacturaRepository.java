package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.Factura;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface FacturaRepository extends JpaRepository<Factura, UUID>, JpaSpecificationExecutor<Factura> {
    boolean existsByFolioInterno(String folioInterno);
    Optional<Factura> findByOrdenVentaId(UUID ordenVentaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Factura f WHERE f.id = :id")
    Optional<Factura> findByIdForUpdate(@Param("id") UUID id);
}
