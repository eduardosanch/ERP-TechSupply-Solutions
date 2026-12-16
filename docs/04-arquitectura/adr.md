# Registro de decisiones arquitectónicas

| ADR | Decisión | Motivo y consecuencia | Estado |
|---|---|---|---|
| NX-001 | Mantener Java 21 + Spring Boot | Correspondencia clara entre clases UML y código; aprovecha reglas del dominio. Se usa una línea de dependencias coherente. | Implementado |
| NX-002 | React + TypeScript | Requisito del usuario; permite conservar clientes y formularios valiosos y reemplazar navegación e interacción transversal. | Implementado |
| NX-003 | Monolito modular con capa de aplicación | Los módulos permanecen cohesionados y un caso de uso transversal puede tener una sola transacción. | Implementado |
| NX-004 | Puerto `DespachoCompletoUseCase` | El controlador conoce la intención, la implementación coordina módulos. Facilita pruebas y futuras implementaciones. | Implementado |
| NX-005 | Despacho y factura atómicos | Evita descontar stock y dejar facturación pendiente por un fallo dentro de la operación Nexus. Requiere que ambos servicios compartan la transacción exterior. | Implementado |
| NX-006 | Idempotencia del despacho por orden | Una orden tiene un solo efecto de despacho. El reintento recupera sus documentos sin aplicar cambios adicionales; no modifica la guía previa. | Implementado |
| NX-007 | PostgreSQL con migraciones Flyway | Las restricciones e integridad se ejecutan en el motor real. Hibernate valida el esquema; los datos se conservan en una instancia nativa o un volumen Docker. | Implementado |
| NX-008 | Proyección comercial de lectura | Ofrece datos de formulario y crédito propios con filtrado por principal; evita exponer catálogos de clientes completos a B2B. | Implementado |
| NX-009 | Pago de nómina dentro de la transacción principal | Evita pagos persistidos si falla el asiento o el cambio de estado. Se mantiene el lock de nómina y la clave de idempotencia. | Implementado |
| NX-010 | Seguridad por método y servicios | Las anotaciones y los puertos de autorización se ejecutan en servidor, además de la protección de rutas React. | Implementado |
| NX-011 | Sesión por pestaña con `sessionStorage` | Mantiene la sesión del sistema limitada a la pestaña. No elimina la exposición de un token ante XSS. | Implementado |
| NX-012 | Canales externos como evolución | La demo usa datos y guías locales. No se simulan llamadas fiscales/bancarias como si hubieran ocurrido. | Propuesto |
| NX-013 | Puerto de bloqueo portable de nómina | `NominaLockPort` desacopla la generación de un advisory lock específico de PostgreSQL; `JpaNominaLock` bloquea una fila durante la transacción. | Implementado |
