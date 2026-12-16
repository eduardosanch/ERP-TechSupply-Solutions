# Procesos actuales y propuestos

| Proceso | AS-IS del negocio | TO-BE Nexus | Frontera de consistencia |
|---|---|---|---|
| Compras | Correo, Word y aprobación manual | Requisición → aprobación → orden → recepción → CxP | Recepción, entrada, presupuesto y asiento participan en transacción |
| Inventario | Papeletas y conteos irregulares | SKU único, físico/reservado/disponible, movimientos y conteos | Validaciones y bloqueo de stock en servicios |
| Ventas | Verificación telefónica y facturación separada | Formulario de pedido → reserva → operación coordinada de despacho/factura | Reserva y despacho son dos transacciones; remisión y factura comparten la segunda |
| Contabilidad | Conciliación manual quincenal | DocumentoOrigen → póliza balanceada → reportes | Un origen y su registro contable acompañan a la operación |
| Personas | Expedientes y pagos no integrados | Historial vigente → asistencia → nómina borrador → confirmar → pagar | Pago, estado y póliza comparten commit |
| Transversal | Roles informales e información fragmentada | JWT, permiso, alcance, validación y auditoría | El rechazo impide efectos de negocio |

Las seis [actividades UML](../../diagramas/README.md) describen decisiones y caminos de rechazo. Las secuencias detallan sincronización y reintentos. La automatización periódica, las conexiones fiscales y los canales de notificación externos pertenecen al diseño de evolución; la demo no los ejecuta.
