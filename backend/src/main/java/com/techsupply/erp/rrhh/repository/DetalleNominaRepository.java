package com.techsupply.erp.rrhh.repository;

import com.techsupply.erp.rrhh.domain.DetalleNomina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleNominaRepository extends JpaRepository<DetalleNomina, UUID> {
    List<DetalleNomina> findByNominaId(UUID nominaId);
}
