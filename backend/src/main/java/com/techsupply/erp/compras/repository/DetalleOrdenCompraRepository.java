package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.DetalleOrdenCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleOrdenCompraRepository extends JpaRepository<DetalleOrdenCompra, UUID> {
    List<DetalleOrdenCompra> findByOrdenCompraId(UUID ordenCompraId);
}
