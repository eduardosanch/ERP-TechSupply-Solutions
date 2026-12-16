package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.DetalleOrdenVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleOrdenVentaRepository extends JpaRepository<DetalleOrdenVenta, UUID> {
    List<DetalleOrdenVenta> findByOrdenVentaId(UUID ordenVentaId);
}
