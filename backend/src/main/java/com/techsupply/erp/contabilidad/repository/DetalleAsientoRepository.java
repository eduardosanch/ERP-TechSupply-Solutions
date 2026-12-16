package com.techsupply.erp.contabilidad.repository;

import com.techsupply.erp.contabilidad.domain.DetalleAsiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleAsientoRepository extends JpaRepository<DetalleAsiento, UUID> {
    List<DetalleAsiento> findByAsientoId(UUID asientoId);
    List<DetalleAsiento> findByAsientoIdIn(List<UUID> asientoIds);
}
