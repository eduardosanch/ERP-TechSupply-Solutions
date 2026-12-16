package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.EnvioTransportista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface EnvioTransportistaRepository extends JpaRepository<EnvioTransportista, UUID>, JpaSpecificationExecutor<EnvioTransportista> {
    Optional<EnvioTransportista> findByRemisionId(UUID remisionId);
}
