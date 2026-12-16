# Matriz de trazabilidad

Los identificadores funcionales vinculan requisitos, casos de uso, código y pruebas. La cobertura de un requisito puede ser parcial aunque existan clases y pruebas del módulo. Los límites de los 54 casos de uso se detallan en el catálogo; no se infiere un porcentaje funcional del número de archivos ni de tests.

| Requisito | Necesidad | Casos relacionados | Código del sistema | Pruebas del módulo |
|---|---|---|---|---|
| RF-SEG-01 | Autenticación robusta | UC-01 | `AuthService, UsuarioService, RolService` | `AuthServiceTest, UsuarioServiceTest` |
| RF-SEG-02 | Control de acceso basado en roles (RBAC) | UC-02, UC-03 | `AuthService, UsuarioService, RolService` | `AuthServiceTest, UsuarioServiceTest` |
| RF-SEG-03 | Auditoría de cambios | UC-04 | `AuthService, UsuarioService, RolService` | `AuthServiceTest, UsuarioServiceTest` |
| RF-MAE-01 | Catálogo de productos (SKU) | UC-05 | `CatalogoService, OrganizacionService` | `CatalogoServiceTest, OrganizacionServiceTest` |
| RF-MAE-02 | Catálogo de proveedores | UC-06, UC-14 | `CatalogoService, OrganizacionService` | `CatalogoServiceTest, OrganizacionServiceTest` |
| RF-MAE-03 | Catálogo de clientes | UC-07 | `CatalogoService, OrganizacionService` | `CatalogoServiceTest, OrganizacionServiceTest` |
| RF-MAE-04 | Catálogo de empleados | UC-46 | `CatalogoService, OrganizacionService` | `CatalogoServiceTest, OrganizacionServiceTest` |
| RF-MAE-05 | Gestión de almacenes | UC-08 | `CatalogoService, OrganizacionService` | `CatalogoServiceTest, OrganizacionServiceTest` |
| RF-MAE-06 | Rutas de entrega | UC-09 | `CatalogoService, OrganizacionService` | `CatalogoServiceTest, OrganizacionServiceTest` |
| RF-COM-01 | Requisiciones manuales | UC-10 | `RequisicionService, OrdenCompraService, RecepcionService` | `RequisicionServiceTest, OrdenCompraServiceTest, RecepcionServiceTest` |
| RF-COM-02 | Requisiciones automáticas | UC-11 | `RequisicionService, OrdenCompraService, RecepcionService` | `RequisicionServiceTest, OrdenCompraServiceTest, RecepcionServiceTest` |
| RF-COM-03 | Aprobación y presupuesto | UC-12 | `RequisicionService, OrdenCompraService, RecepcionService` | `RequisicionServiceTest, OrdenCompraServiceTest, RecepcionServiceTest` |
| RF-COM-04 | Órdenes de compra trazables | UC-13, UC-14 | `RequisicionService, OrdenCompraService, RecepcionService` | `RequisicionServiceTest, OrdenCompraServiceTest, RecepcionServiceTest` |
| RF-COM-05 | Recepción verificada | UC-15 | `RequisicionService, OrdenCompraService, RecepcionService` | `RequisicionServiceTest, OrdenCompraServiceTest, RecepcionServiceTest` |
| RF-COM-06 | Devoluciones y Cuentas por Pagar | UC-16, UC-17 | `RequisicionService, OrdenCompraService, RecepcionService` | `RequisicionServiceTest, OrdenCompraServiceTest, RecepcionServiceTest` |
| RF-INV-01 | Consulta en tiempo real | UC-18 | `StockService, ConteoAbcService, StockAlmacen` | `StockServiceTest, ConteoAbcServiceTest` |
| RF-INV-02 | Entradas y salidas | UC-19, UC-20 | `StockService, ConteoAbcService, StockAlmacen` | `StockServiceTest, ConteoAbcServiceTest` |
| RF-INV-03 | Ajustes y conteos cíclicos | UC-21, UC-22 | `StockService, ConteoAbcService, StockAlmacen` | `StockServiceTest, ConteoAbcServiceTest` |
| RF-INV-04 | Alertas de stock | UC-24 | `StockService, ConteoAbcService, StockAlmacen` | `StockServiceTest, ConteoAbcServiceTest` |
| RF-INV-05 | Integración con código de barras | UC-23 | `StockService, ConteoAbcService, StockAlmacen` | `StockServiceTest, ConteoAbcServiceTest` |
| RF-INV-06 | Rotación y análisis ABC | UC-25, UC-26 | `StockService, ConteoAbcService, StockAlmacen` | `StockServiceTest, ConteoAbcServiceTest` |
| RF-VEN-01 | Portal de clientes | UC-27 | `OrdenVentaService, DespachoFacturacionService, FlujoComercialService` | `OrdenVentaServiceTest, DespachoFacturacionServiceTest, NexusFlowIntegrationTest` |
| RF-VEN-02 | Cotizaciones y órdenes de venta | UC-28, UC-29 | `OrdenVentaService, DespachoFacturacionService, FlujoComercialService` | `OrdenVentaServiceTest, DespachoFacturacionServiceTest, NexusFlowIntegrationTest` |
| RF-VEN-03 | Cálculo fiscal y comercial | UC-30 | `OrdenVentaService, DespachoFacturacionService, FlujoComercialService` | `OrdenVentaServiceTest, DespachoFacturacionServiceTest, NexusFlowIntegrationTest` |
| RF-VEN-04 | Documentación automática | UC-32 | `OrdenVentaService, DespachoFacturacionService, FlujoComercialService` | `OrdenVentaServiceTest, DespachoFacturacionServiceTest, NexusFlowIntegrationTest` |
| RF-VEN-05 | Crédito, cobranza e historial | UC-31, UC-33, UC-34 | `OrdenVentaService, DespachoFacturacionService, FlujoComercialService` | `OrdenVentaServiceTest, DespachoFacturacionServiceTest, NexusFlowIntegrationTest` |
| RF-VEN-06 | Seguimiento de envíos | UC-35 | `OrdenVentaService, DespachoFacturacionService, FlujoComercialService` | `OrdenVentaServiceTest, DespachoFacturacionServiceTest, NexusFlowIntegrationTest` |
| RF-CON-01 | Plan de cuentas y pólizas manuales | UC-36, UC-38 | `AsientoContableService, ContabilidadIntegracionService, ReporteFinancieroService` | `AsientoContableServiceTest, ContabilidadIntegracionServiceTest, ReporteFinancieroServiceTest` |
| RF-CON-02 | Asientos contables automáticos | UC-37 | `AsientoContableService, ContabilidadIntegracionService, ReporteFinancieroService` | `AsientoContableServiceTest, ContabilidadIntegracionServiceTest, ReporteFinancieroServiceTest` |
| RF-CON-03 | Mayor general y balance de prueba | UC-39, UC-40 | `AsientoContableService, ContabilidadIntegracionService, ReporteFinancieroService` | `AsientoContableServiceTest, ContabilidadIntegracionServiceTest, ReporteFinancieroServiceTest` |
| RF-CON-04 | Control presupuestario | UC-43 | `AsientoContableService, ContabilidadIntegracionService, ReporteFinancieroService` | `AsientoContableServiceTest, ContabilidadIntegracionServiceTest, ReporteFinancieroServiceTest` |
| RF-CON-05 | Conciliación, auditoría y estados financieros | UC-41, UC-42, UC-44 | `AsientoContableService, ContabilidadIntegracionService, ReporteFinancieroService` | `AsientoContableServiceTest, ContabilidadIntegracionServiceTest, ReporteFinancieroServiceTest` |
| RF-CON-06 | Cumplimiento fiscal (SAT) | UC-45 | `AsientoContableService, ContabilidadIntegracionService, ReporteFinancieroService` | `AsientoContableServiceTest, ContabilidadIntegracionServiceTest, ReporteFinancieroServiceTest` |
| RF-RHH-01 | Historial de empleados | UC-46 | `NominaService, AsistenciaVacacionesService, EmpleadoService, JpaNominaLock` | `NominaServiceTest, AsistenciaVacacionesServiceTest, NexusFlowIntegrationTest` |
| RF-RHH-02 | Control de asistencia | UC-47 | `NominaService, AsistenciaVacacionesService, EmpleadoService, JpaNominaLock` | `NominaServiceTest, AsistenciaVacacionesServiceTest, NexusFlowIntegrationTest` |
| RF-RHH-03 | Gestión de vacaciones | UC-48 | `NominaService, AsistenciaVacacionesService, EmpleadoService, JpaNominaLock` | `NominaServiceTest, AsistenciaVacacionesServiceTest, NexusFlowIntegrationTest` |
| RF-RHH-04 | Nómina y costos por departamento | UC-49, UC-50 | `NominaService, AsistenciaVacacionesService, EmpleadoService, JpaNominaLock` | `NominaServiceTest, AsistenciaVacacionesServiceTest, NexusFlowIntegrationTest` |
| RF-REP-01 | Dashboards en tiempo real | UC-51 | `ReporteOperativoService, ReporteFinancieroService, PdfExportService` | `ReporteOperativoServiceTest, ReporteFinancieroServiceTest, PdfExportServiceTest` |
| RF-REP-02 | Reportes parametrizables | UC-52 | `ReporteOperativoService, ReporteFinancieroService, PdfExportService` | `ReporteOperativoServiceTest, ReporteFinancieroServiceTest, PdfExportServiceTest` |
| RF-REP-03 | Rentabilidad y margen operativo | UC-53, UC-54 | `ReporteOperativoService, ReporteFinancieroService, PdfExportService` | `ReporteOperativoServiceTest, ReporteFinancieroServiceTest, PdfExportServiceTest` |
| RF-REP-04 | Reportes de desempeño comercial | UC-25, UC-52 | `ReporteOperativoService, ReporteFinancieroService, PdfExportService` | `ReporteOperativoServiceTest, ReporteFinancieroServiceTest, PdfExportServiceTest` |

## Requisitos específicos de Nexus

| Requisito | Caso / UML | Implementación | Evidencia |
|---|---|---|---|
| NX-VEN-02 | NX-01 / secuencia 04 | DespachoCompletoUseCase → FlujoComercialService | despachoFacturaReintentoNoDuplica; falloContableRevierteDespachoCompleto |
| NX-VEN-03 | Estado de orden / clase 09 | Lock de orden y recuperación de remisión/factura | despachoFacturaReintentoNoDuplica |
| NX-VEN-04 | UC-27,34 / secuencia 08 | ContextoComercialService | clienteSoloVeSuContextoYNoDespacha |
| NX-RHH-02 | UC-49 / secuencia 06 | NominaService + NominaLockPort / JpaNominaLock | nominaCalculadaConfirmadaYPagadaEnDatosLocales |
| NX-LOC-01 | Despliegue 01 | application-local.yml, LocalDemoData, LocalPermissions | contextLoads; consultasDeTodosLosModulosYReportesSinErrores |
| NX-UI-01 | Implementación 02 | Layout, DashboardPage, OperacionesPage, rutas RRHH/reportes | build TypeScript/Vite y revisión visual |

## Límites conservados

Devoluciones: modelo y diseño, sin endpoint completo. Notificaciones: cola persistente sin canal externo operativo. Automatismos: algunos disparados por movimientos, sin temporizador general. Transportista: seguimiento local. Fiscal: reportes académicos. Autoservicio de empleados: diseño objetivo. La matriz no certifica metas de disponibilidad, carga ni validez fiscal.
