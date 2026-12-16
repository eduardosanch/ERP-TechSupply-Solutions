package com.techsupply.erp.maestra.repository;

import com.techsupply.erp.maestra.domain.RutaEntrega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface RutaEntregaRepository extends JpaRepository<RutaEntrega, UUID>, JpaSpecificationExecutor<RutaEntrega> {
    List<RutaEntrega> findAllByOrderByNombreAsc();
}
