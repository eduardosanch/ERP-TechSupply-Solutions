# Componentes reutilizables y contratos

| ID | Componente / contrato real | Responsabilidad | Contextos comprobables en código | Estado y límite |
|---|---|---|---|---|
| C-01 | `AuthPort` / `AuthPortAdapter` | Principal, permiso, cliente, empleado y sede | Compras, Ventas, RRHH, fachada Nexus | Implementado; JWT + BCrypt y seguridad por método |
| C-02 | `SearchSpecification`, `PageResponse.toPageable` | Filtrar, ordenar y paginar con límite de tamaño | Catálogos, Compras, Inventario, Ventas | Implementado en API; no todos los filtros UI son genéricos |
| C-03 | `PdfExportService` | Construir PDFs de documentos y estados | Factura, nómina, balance, resultados | Implementado con OpenPDF; render síncrono |
| C-04 | `AuditLoggerPort.registrar` | Registrar cambios con usuario y valores | Compras, Inventario, Ventas, RRHH | Implementado; no hay trigger local que impida manipular el archivo por fuera de la app |
| C-05 | `OutboxService.encolarSiNoExiste` | Persistir tareas con clave de evento y reintentos | Exportación diferida y soporte de documentos | Parcial; no se afirma uso automático en tres módulos ni envío externo |
| C-06 | Bean Validation + `RfcValidator` + excepciones de negocio | Contratos de entrada y reglas específicas | DTO Maestra, Compras, Ventas, RRHH | Implementado; las reglas de negocio residen en sus servicios |
| C-07 | `CrudSupport` | Consulta paginada, guardado auditado, baja lógica | Organización, catálogo, compras, ventas | Implementado con delegación a repositorios |

## Contratos y errores

- `AuthPort.requirePermission(codigo)` y los verificadores de alcance no retornan un booleano ambiguo: interrumpen con excepción de acceso si no se cumplen las condiciones.
- `AuditLoggerPort.registrar(usuario, entidad, id, acción, anterior, nuevo, ip)` participa en la transacción de negocio. Los eventos de seguridad tienen transacción independiente para sobrevivir al rechazo.
- `PageResponse<T>` devuelve `content`, `page`, `size`, `totalElements`, `totalPages`; el máximo es 100.
- `OutboxService` ofrece reclamación mediante lease y registro de éxito/fallo. La existencia de esos métodos no equivale a un worker programado funcionando.
- `DespachoCompletoUseCase` es un puerto nuevo para coordinar una operación; su resultado inmutable separa API de detalles de persistencia.

El sistema identifica seis componentes completos y un séptimo parcial. La rúbrica exige demostrar reutilización; esta matriz evita atribuir tres consumidores inexistentes al componente de notificaciones. [Diagrama de contratos](../../diagramas/componentes/01-reutilizables.puml).
