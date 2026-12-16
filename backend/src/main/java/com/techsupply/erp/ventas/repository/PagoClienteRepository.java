package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.PagoCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PagoClienteRepository extends JpaRepository<PagoCliente, UUID>, JpaSpecificationExecutor<PagoCliente> {
    Optional<PagoCliente> findByIdempotencyKey(String idempotencyKey);
    List<PagoCliente> findByFacturaId(UUID facturaId);
}
