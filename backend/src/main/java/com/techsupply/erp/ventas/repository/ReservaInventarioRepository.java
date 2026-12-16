package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.ReservaInventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ReservaInventarioRepository extends JpaRepository<ReservaInventario, UUID> {
    Optional<ReservaInventario> findByDetalleOrdenVentaId(UUID detalleOrdenVentaId);
}
