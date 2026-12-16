# SRS · TechSupply Nexus 1.0

## Propósito y límites

ERP académico de una distribuidora TI con tres sedes y ocho módulos. El sistema prioriza diseño 4+1 coherente con Java orientado a objetos, ejecución local y procesos integrados en React. El requisito de datos locales sustituye la necesidad de desplegar un motor de base de datos externo para la demo. No sustituye una validación de infraestructura productiva.

## Requisitos funcionales del sistema

| ID | Requisito | Criterio de aceptación | Casos de uso |
|---|---|---|---|
| NX-SEG-01 | Autenticación y RBAC | Login válido emite JWT; token ausente/incorrecto devuelve 401; permiso insuficiente 403 | UC-01..03 |
| NX-SEG-02 | Auditoría de operaciones | Cambios críticos registran usuario, entidad, instante y valores sin contraseña en claro | UC-04 |
| NX-MAE-01 | Catálogos y organización | SKU único, RFC validado, datos maestros consultables y bajas lógicas | UC-05..09 |
| NX-COM-01 | Requisición y presupuesto | Aprobar solo con presupuesto suficiente en periodo | UC-10..13 |
| NX-COM-02 | Compra y recepción | Recibir cantidades pendientes actualiza stock, CxP y contabilidad; reintento no duplica | UC-14..17 |
| NX-INV-01 | Existencias y movimientos | Disponible = físico − reservado; cambios quedan registrados | UC-18..24 |
| NX-INV-02 | Conteo y análisis | Conteo captura diferencias y ajuste autorizado; ABC puede recalcularse | UC-22,25,26 |
| NX-VEN-01 | Pedido y reserva | Precios de servidor; comprobación de crédito; stock físico no cambia al confirmar | UC-27..31 |
| NX-VEN-02 | Despacho comercial coordinado | Una transacción emite remisión y factura; error contable revierte salida y documentos | UC-20,32,37; NX-01 |
| NX-VEN-03 | Recuperación de despacho | Repetir la operación devuelve documentos previos y `recuperado=true` | NX-01 |
| NX-VEN-04 | Proyección para B2B | Principal cliente recibe solo su propio cliente en el contexto y no puede despachar | UC-27,34 |
| NX-CON-01 | Pólizas y tesorería | Debe=haber; cuentas activas; periodos abiertos; vínculo a origen | UC-36..45 |
| NX-RHH-01 | Expedientes y calendario | Vigencias y solicitudes superpuestas se validan; asistencia y vacaciones operables | UC-46..48 |
| NX-RHH-02 | Nómina integrada | Borrador → confirmada → pagada; pago, estado y asiento atómicos | UC-49,50 |
| NX-REP-01 | Reportes conectados | Dashboard y reportes consultan datos reales del almacenamiento local | UC-51..54 |
| NX-LOC-01 | Arranque local | Sin `.env` se crean datos de demo; segundo arranque conserva cambios | Transversal |
| NX-UI-01 | Interfaz React | Navegación nueva; RRHH/reportes accesibles; estados de error y espera visibles | Transversal |

Consultar el catálogo de casos de uso para el detalle **implementado/parcial/diseñado**. La presencia de un requisito no equivale a validación completa: devoluciones, integraciones y automatismos avanzados tienen límites explícitos.

## Requisitos no funcionales y evaluación

| ID | Meta | Método de verificación | Estado de alcance |
|---|---|---|---|
| NX-RNF-01 | Mantenibilidad | Paquetes por módulo, puerto de entrada, DTO, clases UML y tests | Estructura implementada |
| NX-RNF-02 | Exactitud monetaria | `BigDecimal`, escala y redondeo explícito en servicios | Implementado; no auditoría fiscal |
| NX-RNF-03 | Consistencia | Pruebas de rollback, idempotencia y estados | Ver reporte de ejecución |
| NX-RNF-04 | Seguridad local | JWT, BCrypt, permisos, propiedad y sede | Ver pruebas; sin certificación de seguridad |
| NX-RNF-05 | Usabilidad | React responsive, formularios y guía | Verificación visual y build |
| NX-RNF-06 | Consultas <2 s / reportes <5 s | Medir con datos y hardware representativos | Meta de rendimiento, no SLA demostrado |
| NX-RNF-07 | 99.5% disponibilidad / 200 usuarios | Despliegue administrado y prueba de carga | Fuera de la demo de una instancia local |

## Reglas de dominio

1. Confirmar venta reserva stock y compromete crédito; el descuento físico ocurre al despachar.
2. Un despacho por el puerto Nexus incluye remisión y factura con póliza en la misma transacción.
3. La identidad de orden evita duplicar el efecto de despacho en reintentos.
4. Una reserva no se libera dos veces ni se despacha una orden cancelada.
5. Recepciones no exceden pendientes y deben mantener su clave de idempotencia al reintentar.
6. Las nóminas se calculan primero en borrador; confirmar crea la obligación; pagar la liquida en una transacción separada y completa.
7. Los clientes B2B operan solo sobre su identidad vinculada a la sesión.
8. Los documentos académicos no tienen validez fiscal y los registros de pago no realizan transferencias bancarias.
