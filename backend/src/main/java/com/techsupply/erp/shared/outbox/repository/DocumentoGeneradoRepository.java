package com.techsupply.erp.shared.outbox.repository;

import com.techsupply.erp.shared.outbox.domain.DocumentoGenerado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DocumentoGeneradoRepository extends JpaRepository<DocumentoGenerado, UUID> {
    Optional<DocumentoGenerado> findByTareaId(UUID tareaId);
}
