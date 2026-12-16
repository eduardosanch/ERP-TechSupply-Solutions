package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.DetalleDevolucion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleDevolucionRepository extends JpaRepository<DetalleDevolucion, UUID> {
    List<DetalleDevolucion> findByDevolucionId(UUID devolucionId);
}
