package com.techsupply.erp.shared.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface BitacoraAuditoriaRepository extends JpaRepository<BitacoraAuditoria, UUID> {
    Page<BitacoraAuditoria> findAllByOrderByFechaHoraDesc(Pageable pageable);
    Page<BitacoraAuditoria> findByAccionOrderByFechaHoraDesc(String accion, Pageable pageable);
}
