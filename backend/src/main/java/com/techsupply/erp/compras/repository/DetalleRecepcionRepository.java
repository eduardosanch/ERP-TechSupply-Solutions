package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.DetalleRecepcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleRecepcionRepository extends JpaRepository<DetalleRecepcion, UUID> {
    List<DetalleRecepcion> findByRecepcionId(UUID recepcionId);
    List<DetalleRecepcion> findByDetalleOrdenCompraId(UUID detalleOrdenCompraId);
}
