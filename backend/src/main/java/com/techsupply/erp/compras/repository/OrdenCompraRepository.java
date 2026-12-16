package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.OrdenCompra;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface OrdenCompraRepository extends JpaRepository<OrdenCompra, UUID>, JpaSpecificationExecutor<OrdenCompra> {
    boolean existsByFolio(String folio);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrdenCompra o WHERE o.id = :id")
    Optional<OrdenCompra> findByIdForUpdate(@Param("id") UUID id);
}
