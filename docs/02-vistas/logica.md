# Vista lógica

Nexus organiza el dominio en Seguridad, Maestra, Compras, Inventario, Ventas, Contabilidad, RRHH y Reportes, con componentes compartidos y la nueva aplicación `nexus`.

**Entidades** poseen identidad y estado persistente: Producto, Cliente, StockAlmacen, OrdenVenta, Factura, Nomina. **DTO y records** establecen contratos de entrada/salida y proyecciones. **Servicios** aplican reglas y coordinan repositorios. **Puertos** (`AuthPort`, `AuditLoggerPort`, `DespachoCompletoUseCase`) expresan dependencias de comportamiento. Los adaptadores concretan seguridad, auditoría y orquestación.

Los diagramas de clases incluyen atributos del Java final. Las asociaciones por campos UUID representan relaciones conceptuales; las colecciones `Usuario.roles` y `Rol.permisos` corresponden a relaciones JPA reales. Una entidad con UUID hacia otra no equivale a una FK declarada por Hibernate.

La nueva colaboración es `FlujoComercialController → DespachoCompletoUseCase ← FlujoComercialService → DespachoFacturacionService`. La proyección `ContextoComercialService` separa la consulta del formulario del proceso de escritura. El resultado inmutable `DespachoCompletoResult` transporta remisión, factura e indicador de recuperación.

Artefactos: [mapa global](../../diagramas/clases/00-mapa-global.puml), [orquestación](../../diagramas/clases/09-orquestacion-nexus.puml), [capas](../../diagramas/logica/01-capas.puml), [paquetes](../../diagramas/logica/02-paquetes.puml), y [mapa de todas las clases](mapa-clases-codigo.md).
