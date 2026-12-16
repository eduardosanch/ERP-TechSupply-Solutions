package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.DevolucionProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface DevolucionProveedorRepository extends JpaRepository<DevolucionProveedor, UUID>, JpaSpecificationExecutor<DevolucionProveedor> {
    long countByFolioStartingWith(String prefix);
}
