# Vista de procesos

Cada solicitud HTTP corre en un hilo de Spring MVC y delega en servicios. `@Transactional` establece el commit/rollback; las escrituras dependientes se ejecutan secuencialmente. JPA usa bloqueos pesimistas para recursos cuya modificación debe serializarse.

| Escenario | Sincronización | Recuperación |
|---|---|---|
| Confirmar orden | Stock y cliente bloqueados; validación de disponible y crédito | Clave persistida con huella de petición |
| Despachar con Nexus | Lock de orden; transacción exterior abarca remisión y factura | Documentos existentes por identidad de orden |
| Recibir mercancía | Validación contra cantidades pendientes y entrada transaccional | Clave de recepción e invariantes del servicio |
| Pagar nómina | Lock de nómina; pago, estado, origen y asiento en la misma transacción | Clave idempotente y estado de nómina |
| Consultar B2B | Filtro de identidad desde principal de seguridad | Repetición de consulta no cambia estado |
| Reportar | Lecturas agregadas con alcance por sede | Solicitud de lectura repetible |

No se usa una cola de red para cambios que deben quedar atómicos. El outbox conserva tareas diferidas, pero no se presenta un canal email/SMS ni un scheduler de recuperación como implementados. Los PDF actuales se generan síncronamente; una evolución puede separar snapshot de datos y render.

[Secuencias y estados](../../diagramas/README.md) detallan caminos felices, rechazo y reintento. La prueba de fallo contable de la nueva fachada es esencial: debe conservar orden CONFIRMADA, stock sin salida y ausencia de remisión/factura.
