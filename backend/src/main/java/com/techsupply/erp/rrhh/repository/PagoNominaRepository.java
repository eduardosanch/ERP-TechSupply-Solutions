package com.techsupply.erp.rrhh.repository;

import com.techsupply.erp.rrhh.domain.PagoNomina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PagoNominaRepository extends JpaRepository<PagoNomina, UUID> {
    Optional<PagoNomina> findByNominaId(UUID nominaId);
    Optional<PagoNomina> findByIdempotencyKey(String idempotencyKey);
}
