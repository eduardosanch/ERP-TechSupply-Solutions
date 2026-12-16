package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.DetalleRequisicion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleRequisicionRepository extends JpaRepository<DetalleRequisicion, UUID> {
    List<DetalleRequisicion> findByRequisicionId(UUID requisicionId);
}
