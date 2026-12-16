# Documento de arquitectura de software · Nexus

## Decisión central

Monolito modular orientado a objetos con **casos de uso coordinados en una capa de aplicación**. React presenta datos y captura intención. Spring MVC valida contratos HTTP. Los servicios de aplicación definen las fronteras de transacción que atraviesan módulos. Los servicios de negocio conservan reglas específicas. Spring Data JPA abstrae el acceso al almacenamiento local.

El diseño evita distribuir un único caso de uso transaccional entre varias solicitudes cuando la operación debe quedar completa: `FlujoComercialService` ejecuta remisión y factura de forma conjunta. Esto reduce estados intermedios y deja una frontera fácil de explicar y probar.

## Las cuatro vistas y el +1

| Vista | Pregunta | Artefactos |
|---|---|---|
| Lógica | ¿Qué conceptos, clases y responsabilidades existen? | 10 diagramas de clases; capas, paquetes; mapa clases–Java |
| Procesos | ¿Cómo colaboran y se sincronizan? | 8 secuencias, 6 actividades y 3 máquinas de estado |
| Implementación | ¿Cómo se distribuye el código? | 2 diagramas de componentes/módulos; Maven y Vite |
| Despliegue | ¿Dónde corre y persiste? | Topología local implementada y topología objetivo opcional |
| Casos de uso (+1) | ¿Qué escenarios comprueban las vistas? | 54 casos, 9 diagramas de uso y NX-01 de despacho coordinado |

## Fronteras y dependencias

`FlujoComercialController` depende de `DespachoCompletoUseCase`; `FlujoComercialService` implementa el puerto. Esto desacopla el contrato de intención del detalle de coordinación. `ContextoComercialService` devuelve una proyección de lectura adecuada al formulario, filtrando datos por principal. Las pantallas especializadas usan los controladores de sus módulos. Los clientes nunca acceden por JDBC.

El módulo Ventas utiliza `OrdenVentaService` y `DespachoFacturacionService`; Inventario y Contabilidad siguen siendo responsables de sus propios cambios. La fachada ofrece un punto de entrada compuesto; coexiste con las interfaces operativas de bajo nivel documentadas en la API.

## Datos y transacciones

Se utilizan UUID para identidad y `BigDecimal` para importes. La confirmación y el despacho son transacciones distintas. La primera reserva; la segunda registra salida y facturación. En reintentos, la fachada vuelve a comprobar permisos y sede antes de devolver documentos existentes. Si solo existe una remisión o factura previa, exige revisión en lugar de inventar una reparación.

El perfil local usa H2 embebido en archivo y Hibernate para materializar tablas. Las entidades que representan IDs externos mediante UUID no crean automáticamente todas las FK descritas en el SQL PostgreSQL; sus servicios realizan validaciones. No se afirma equivalencia total de restricciones ni semántica de concurrencia entre ambos motores.

## Componentes transversales

Autenticación/autorización, búsqueda y paginación, reportería, auditoría, notificaciones diferidas, validación y CRUD. Su estado, interfaz, consumidores y límites están en la matriz de componentes. La cola persistente existe; un worker de notificaciones externas no forma parte de la demo.

## Despliegue y evolución

Vite sirve React en 5174 y envía `/api` al backend en 8082, ambos ligados a loopback. H2 persiste en `backend/data/`. El perfil `postgres` conserva una evolución posible con migraciones y credenciales, pero no se considera desplegado ni probado en un servicio remoto. La demo está pensada para una sola JVM por archivo local.

## Evaluación

Las pruebas de servicio verifican las reglas de cada módulo. Las pruebas de integración ejercitan la API completa mediante MockMvc con H2 real: autenticación, contexto filtrado, reserva idempotente, despacho, recuperación sin duplicar y rollback ante fallo contable. Los resultados exactos se registran en el reporte de pruebas. Las metas de carga, disponibilidad y cobertura del enunciado no se declaran cumplidas sin medición.
