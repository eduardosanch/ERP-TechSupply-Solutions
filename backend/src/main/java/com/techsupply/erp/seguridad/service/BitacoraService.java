package com.techsupply.erp.seguridad.service;

import com.techsupply.erp.seguridad.api.dto.BitacoraResponse;
import com.techsupply.erp.shared.audit.BitacoraAuditoria;
import com.techsupply.erp.shared.audit.BitacoraAuditoriaRepository;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BitacoraService {

    private final BitacoraAuditoriaRepository repository;
    private final AuthPort authPort;

    public BitacoraService(BitacoraAuditoriaRepository repository, AuthPort authPort) {
        this.repository = repository;
        this.authPort = authPort;
    }

    @Transactional(readOnly = true)
    public Page<BitacoraResponse> listar(String accion, int page, int size) {
        authPort.requirePermission("SEGURIDAD:BITACORA:READ");
        if (page < 0) {
            throw new BusinessException("El parámetro page debe ser >= 0");
        }
        if (size < 1 || size > 100) {
            throw new BusinessException("El parámetro size debe estar entre 1 y 100");
        }

        var pageable = PageRequest.of(page, size);
        Page<BitacoraAuditoria> result = (accion != null && !accion.isBlank())
                ? repository.findByAccionOrderByFechaHoraDesc(accion.trim(), pageable)
                : repository.findAllByOrderByFechaHoraDesc(pageable);

        return result.map(b -> new BitacoraResponse(
                b.getId(),
                b.getUsuarioId(),
                b.getEntidad(),
                b.getEntidadId(),
                b.getAccion(),
                b.getValorAnterior(),
                b.getValorNuevo(),
                b.getIpOrigen(),
                b.getFechaHora()
        ));
    }
}
