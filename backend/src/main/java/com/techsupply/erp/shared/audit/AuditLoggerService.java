package com.techsupply.erp.shared.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class AuditLoggerService implements AuditLoggerPort {

    private final BitacoraAuditoriaRepository repository;

    public AuditLoggerService(BitacoraAuditoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void registrar(UUID usuarioId,
                          String entidad,
                          UUID entidadId,
                          String accion,
                          Map<String, Object> valorAnterior,
                          Map<String, Object> valorNuevo,
                          String ipOrigen) {
        guardar(usuarioId, entidad, entidadId, accion, valorAnterior, valorNuevo, ipOrigen);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarEventoSeguridad(UUID usuarioId,
                                         String accion,
                                         Map<String, Object> detalle,
                                         String ipOrigen) {
        guardar(usuarioId, "SEGURIDAD", usuarioId, accion, null, detalle, ipOrigen);
    }

    private void guardar(UUID usuarioId,
                         String entidad,
                         UUID entidadId,
                         String accion,
                         Map<String, Object> valorAnterior,
                         Map<String, Object> valorNuevo,
                         String ipOrigen) {
        BitacoraAuditoria entry = new BitacoraAuditoria();
        entry.setUsuarioId(usuarioId);
        entry.setEntidad(entidad);
        entry.setEntidadId(entidadId);
        entry.setAccion(accion);
        entry.setValorAnterior(valorAnterior);
        entry.setValorNuevo(valorNuevo);
        entry.setIpOrigen(ipOrigen);
        repository.save(entry);
    }
}
