package com.techsupply.erp.maestra.repository;

import com.techsupply.erp.maestra.domain.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface ProveedorRepository extends JpaRepository<Proveedor, UUID>, JpaSpecificationExecutor<Proveedor> {
    List<Proveedor> findAllByOrderByRazonSocialAsc();
    boolean existsByRfc(String rfc);
    boolean existsByRfcAndIdNot(String rfc, UUID id);
}
