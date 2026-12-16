package com.techsupply.erp.inventario.repository;

import com.techsupply.erp.inventario.domain.DetalleConteo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleConteoRepository extends JpaRepository<DetalleConteo, UUID> {
    List<DetalleConteo> findByConteoId(UUID conteoId);
}
