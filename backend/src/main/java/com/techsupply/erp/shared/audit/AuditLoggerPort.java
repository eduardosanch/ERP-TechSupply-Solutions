package com.techsupply.erp.shared.audit;

import java.util.Map;
import java.util.UUID;

public interface AuditLoggerPort {

    void registrar(UUID usuarioId,
                   String entidad,
                   UUID entidadId,
                   String accion,
                   Map<String, Object> valorAnterior,
                   Map<String, Object> valorNuevo,
                   String ipOrigen);

    void registrarEventoSeguridad(UUID usuarioId,
                                  String accion,
                                  Map<String, Object> detalle,
                                  String ipOrigen);
}
