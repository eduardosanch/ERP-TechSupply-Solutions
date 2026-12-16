# Propuesta de software: TechSupply Nexus

TechSupply Nexus es un ERP para una distribuidora de componentes electrónicos y suministros TI. Organiza la experiencia alrededor de operaciones verificables de principio a fin, con un espacio transversal y pantallas especializadas por área.

## Diseño del sistema

| Aspecto | Solución |
|---|---|
| Navegación | Workspace con centro de operaciones, flujo comercial y áreas funcionales |
| Inicio | Indicadores de inventario, ventas, pedidos y obligaciones obtenidos de la API |
| Flujo comercial | Reserva inicial; despacho y factura atómicos mediante `DespachoCompletoUseCase` |
| Portal B2B | Contexto comercial filtrado por identidad del cliente |
| Arranque | PostgreSQL con Flyway y datos de demostración reproducibles |
| Personas e inteligencia | Rutas protegidas para RRHH y reportes |
| Consistencia de nómina | Pago, estado y asiento contable participan en la misma transacción |
| Seguridad | JWT, BCrypt, autorización por método y validación de alcance |
| Tecnología | Java 21, Spring Boot, React y TypeScript |
| Documentación | Vistas 4+1, diagramas UML, contratos API y trazabilidad con el código |

La operación **Despachar y facturar** bloquea la orden y coordina remisión, salida de inventario y factura con su asiento en una única transacción. Si un paso falla, se revierten todos sus efectos. Un reintento recupera los documentos por identidad de la orden.

El dominio utiliza UUID para identidad, `BigDecimal` para importes, contratos DTO, reservas de existencias, cuentas contables e historiales laborales. Los servicios de aplicación coordinan módulos y los servicios específicos aplican las reglas de cada área.

La persistencia usa PostgreSQL con restricciones relacionales y migraciones versionadas. El motor puede ejecutarse localmente o en un servidor configurado. La demostración local no acredita por sí sola metas de alta disponibilidad o carga productiva. Las capacidades parciales y previstas se identifican en los casos de uso.
