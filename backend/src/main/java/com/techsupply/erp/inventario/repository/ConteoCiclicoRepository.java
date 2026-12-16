package com.techsupply.erp.inventario.repository;

import com.techsupply.erp.inventario.domain.ConteoCiclico;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ConteoCiclicoRepository extends JpaRepository<ConteoCiclico, UUID>, JpaSpecificationExecutor<ConteoCiclico> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM ConteoCiclico c WHERE c.id = :id")
    Optional<ConteoCiclico> findByIdForUpdate(@Param("id") UUID id);
}
