package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.HistorialPrecioProveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface HistorialPrecioProveedorRepository extends JpaRepository<HistorialPrecioProveedor, UUID> {
    List<HistorialPrecioProveedor> findByProveedorIdAndProductoIdOrderByFechaVigenciaDesc(UUID proveedorId, UUID productoId);
}
