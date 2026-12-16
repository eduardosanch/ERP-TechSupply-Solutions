# Catálogo de código Java

Clases del sistema agrupadas por responsabilidad. Complementa los diagramas y la matriz de trazabilidad.

| Responsabilidad | Fuente Java |
|---|---|
| Infraestructura y soporte | [ErpApplication.java](../backend/src/main/java/com/techsupply/erp/ErpApplication.java) |
| API | [ComprasController.java](../backend/src/main/java/com/techsupply/erp/compras/api/ComprasController.java) |
| Contrato de datos | [CuentaPorPagarResponse.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/CuentaPorPagarResponse.java) |
| Contrato de datos | [DetalleOrdenCompraRequest.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/DetalleOrdenCompraRequest.java) |
| Contrato de datos | [DetalleOrdenCompraResponse.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/DetalleOrdenCompraResponse.java) |
| Contrato de datos | [DetalleRecepcionRequest.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/DetalleRecepcionRequest.java) |
| Contrato de datos | [DetalleRecepcionResponse.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/DetalleRecepcionResponse.java) |
| Contrato de datos | [DetalleRequisicionRequest.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/DetalleRequisicionRequest.java) |
| Contrato de datos | [DetalleRequisicionResponse.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/DetalleRequisicionResponse.java) |
| Contrato de datos | [OrdenCompraRequest.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/OrdenCompraRequest.java) |
| Contrato de datos | [OrdenCompraResponse.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/OrdenCompraResponse.java) |
| Contrato de datos | [RecepcionRequest.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/RecepcionRequest.java) |
| Contrato de datos | [RecepcionResponse.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/RecepcionResponse.java) |
| Contrato de datos | [RechazarRequisicionRequest.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/RechazarRequisicionRequest.java) |
| Contrato de datos | [RequisicionRequest.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/RequisicionRequest.java) |
| Contrato de datos | [RequisicionResponse.java](../backend/src/main/java/com/techsupply/erp/compras/api/dto/RequisicionResponse.java) |
| Dominio | [CuentaPorPagar.java](../backend/src/main/java/com/techsupply/erp/compras/domain/CuentaPorPagar.java) |
| Dominio | [DetalleDevolucion.java](../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleDevolucion.java) |
| Dominio | [DetalleOrdenCompra.java](../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleOrdenCompra.java) |
| Dominio | [DetalleRecepcion.java](../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleRecepcion.java) |
| Dominio | [DetalleRequisicion.java](../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleRequisicion.java) |
| Dominio | [DevolucionProveedor.java](../backend/src/main/java/com/techsupply/erp/compras/domain/DevolucionProveedor.java) |
| Dominio | [HistorialPrecioProveedor.java](../backend/src/main/java/com/techsupply/erp/compras/domain/HistorialPrecioProveedor.java) |
| Dominio | [OrdenCompra.java](../backend/src/main/java/com/techsupply/erp/compras/domain/OrdenCompra.java) |
| Dominio | [RecepcionBienes.java](../backend/src/main/java/com/techsupply/erp/compras/domain/RecepcionBienes.java) |
| Dominio | [RequisicionAutomaticaActiva.java](../backend/src/main/java/com/techsupply/erp/compras/domain/RequisicionAutomaticaActiva.java) |
| Dominio | [RequisicionAutomaticaActivaId.java](../backend/src/main/java/com/techsupply/erp/compras/domain/RequisicionAutomaticaActivaId.java) |
| Dominio | [RequisicionCompra.java](../backend/src/main/java/com/techsupply/erp/compras/domain/RequisicionCompra.java) |
| Acceso a datos | [CuentaPorPagarRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/CuentaPorPagarRepository.java) |
| Acceso a datos | [DetalleDevolucionRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/DetalleDevolucionRepository.java) |
| Acceso a datos | [DetalleOrdenCompraRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/DetalleOrdenCompraRepository.java) |
| Acceso a datos | [DetalleRecepcionRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/DetalleRecepcionRepository.java) |
| Acceso a datos | [DetalleRequisicionRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/DetalleRequisicionRepository.java) |
| Acceso a datos | [DevolucionProveedorRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/DevolucionProveedorRepository.java) |
| Acceso a datos | [HistorialPrecioProveedorRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/HistorialPrecioProveedorRepository.java) |
| Acceso a datos | [OrdenCompraRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/OrdenCompraRepository.java) |
| Acceso a datos | [RecepcionBienesRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/RecepcionBienesRepository.java) |
| Acceso a datos | [RequisicionAutomaticaActivaRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/RequisicionAutomaticaActivaRepository.java) |
| Acceso a datos | [RequisicionCompraRepository.java](../backend/src/main/java/com/techsupply/erp/compras/repository/RequisicionCompraRepository.java) |
| Servicio | [OrdenCompraService.java](../backend/src/main/java/com/techsupply/erp/compras/service/OrdenCompraService.java) |
| Servicio | [RecepcionService.java](../backend/src/main/java/com/techsupply/erp/compras/service/RecepcionService.java) |
| Servicio | [RequisicionService.java](../backend/src/main/java/com/techsupply/erp/compras/service/RequisicionService.java) |
| API | [ContabilidadController.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/ContabilidadController.java) |
| Contrato de datos | [AsientoContableRequest.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/AsientoContableRequest.java) |
| Contrato de datos | [AsientoContableResponse.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/AsientoContableResponse.java) |
| Contrato de datos | [BalanzaLineaResponse.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/BalanzaLineaResponse.java) |
| Contrato de datos | [CuentaContableRequest.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/CuentaContableRequest.java) |
| Contrato de datos | [CuentaContableResponse.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/CuentaContableResponse.java) |
| Contrato de datos | [DetalleAsientoRequest.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/DetalleAsientoRequest.java) |
| Contrato de datos | [DetalleAsientoResponse.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/DetalleAsientoResponse.java) |
| Contrato de datos | [PagoProveedorRequest.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/PagoProveedorRequest.java) |
| Contrato de datos | [PagoProveedorResponse.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/PagoProveedorResponse.java) |
| Contrato de datos | [PeriodoContableRequest.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/PeriodoContableRequest.java) |
| Contrato de datos | [PeriodoContableResponse.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/PeriodoContableResponse.java) |
| Contrato de datos | [PresupuestoRequest.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/PresupuestoRequest.java) |
| Contrato de datos | [PresupuestoResponse.java](../backend/src/main/java/com/techsupply/erp/contabilidad/api/dto/PresupuestoResponse.java) |
| Dominio | [AsientoContable.java](../backend/src/main/java/com/techsupply/erp/contabilidad/domain/AsientoContable.java) |
| Dominio | [CuentaContable.java](../backend/src/main/java/com/techsupply/erp/contabilidad/domain/CuentaContable.java) |
| Dominio | [DetalleAsiento.java](../backend/src/main/java/com/techsupply/erp/contabilidad/domain/DetalleAsiento.java) |
| Dominio | [PagoProveedor.java](../backend/src/main/java/com/techsupply/erp/contabilidad/domain/PagoProveedor.java) |
| Dominio | [PeriodoContable.java](../backend/src/main/java/com/techsupply/erp/contabilidad/domain/PeriodoContable.java) |
| Dominio | [PresupuestoDepartamento.java](../backend/src/main/java/com/techsupply/erp/contabilidad/domain/PresupuestoDepartamento.java) |
| Acceso a datos | [AsientoContableRepository.java](../backend/src/main/java/com/techsupply/erp/contabilidad/repository/AsientoContableRepository.java) |
| Acceso a datos | [CuentaContableRepository.java](../backend/src/main/java/com/techsupply/erp/contabilidad/repository/CuentaContableRepository.java) |
| Acceso a datos | [DetalleAsientoRepository.java](../backend/src/main/java/com/techsupply/erp/contabilidad/repository/DetalleAsientoRepository.java) |
| Acceso a datos | [PagoProveedorRepository.java](../backend/src/main/java/com/techsupply/erp/contabilidad/repository/PagoProveedorRepository.java) |
| Acceso a datos | [PeriodoContableRepository.java](../backend/src/main/java/com/techsupply/erp/contabilidad/repository/PeriodoContableRepository.java) |
| Acceso a datos | [PresupuestoDepartamentoRepository.java](../backend/src/main/java/com/techsupply/erp/contabilidad/repository/PresupuestoDepartamentoRepository.java) |
| Servicio | [AsientoContableService.java](../backend/src/main/java/com/techsupply/erp/contabilidad/service/AsientoContableService.java) |
| Servicio | [CatalogoContableService.java](../backend/src/main/java/com/techsupply/erp/contabilidad/service/CatalogoContableService.java) |
| Servicio | [ContabilidadIntegracionService.java](../backend/src/main/java/com/techsupply/erp/contabilidad/service/ContabilidadIntegracionService.java) |
| Servicio | [TesoreriaContableService.java](../backend/src/main/java/com/techsupply/erp/contabilidad/service/TesoreriaContableService.java) |
| API | [InventarioController.java](../backend/src/main/java/com/techsupply/erp/inventario/api/InventarioController.java) |
| Contrato de datos | [AlertaStockResponse.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/AlertaStockResponse.java) |
| Contrato de datos | [ClasificacionAbcResponse.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/ClasificacionAbcResponse.java) |
| Contrato de datos | [ConteoRequest.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/ConteoRequest.java) |
| Contrato de datos | [ConteoResponse.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/ConteoResponse.java) |
| Contrato de datos | [DetalleConteoRequest.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/DetalleConteoRequest.java) |
| Contrato de datos | [DetalleConteoResponse.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/DetalleConteoResponse.java) |
| Contrato de datos | [MovimientoRequest.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/MovimientoRequest.java) |
| Contrato de datos | [MovimientoResponse.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/MovimientoResponse.java) |
| Contrato de datos | [StockResponse.java](../backend/src/main/java/com/techsupply/erp/inventario/api/dto/StockResponse.java) |
| Dominio | [AlertaStock.java](../backend/src/main/java/com/techsupply/erp/inventario/domain/AlertaStock.java) |
| Dominio | [ClasificacionAbc.java](../backend/src/main/java/com/techsupply/erp/inventario/domain/ClasificacionAbc.java) |
| Dominio | [ConteoCiclico.java](../backend/src/main/java/com/techsupply/erp/inventario/domain/ConteoCiclico.java) |
| Dominio | [DetalleConteo.java](../backend/src/main/java/com/techsupply/erp/inventario/domain/DetalleConteo.java) |
| Dominio | [MovimientoInventario.java](../backend/src/main/java/com/techsupply/erp/inventario/domain/MovimientoInventario.java) |
| Dominio | [StockAlmacen.java](../backend/src/main/java/com/techsupply/erp/inventario/domain/StockAlmacen.java) |
| Acceso a datos | [AlertaStockRepository.java](../backend/src/main/java/com/techsupply/erp/inventario/repository/AlertaStockRepository.java) |
| Acceso a datos | [ClasificacionAbcRepository.java](../backend/src/main/java/com/techsupply/erp/inventario/repository/ClasificacionAbcRepository.java) |
| Acceso a datos | [ConteoCiclicoRepository.java](../backend/src/main/java/com/techsupply/erp/inventario/repository/ConteoCiclicoRepository.java) |
| Acceso a datos | [DetalleConteoRepository.java](../backend/src/main/java/com/techsupply/erp/inventario/repository/DetalleConteoRepository.java) |
| Acceso a datos | [MovimientoInventarioRepository.java](../backend/src/main/java/com/techsupply/erp/inventario/repository/MovimientoInventarioRepository.java) |
| Acceso a datos | [StockAlmacenRepository.java](../backend/src/main/java/com/techsupply/erp/inventario/repository/StockAlmacenRepository.java) |
| Servicio | [ConteoAbcService.java](../backend/src/main/java/com/techsupply/erp/inventario/service/ConteoAbcService.java) |
| Servicio | [StockService.java](../backend/src/main/java/com/techsupply/erp/inventario/service/StockService.java) |
| API | [CatalogoController.java](../backend/src/main/java/com/techsupply/erp/maestra/api/CatalogoController.java) |
| API | [OrganizacionController.java](../backend/src/main/java/com/techsupply/erp/maestra/api/OrganizacionController.java) |
| Contrato de datos | [AlmacenRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/AlmacenRequest.java) |
| Contrato de datos | [AlmacenResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/AlmacenResponse.java) |
| Contrato de datos | [CategoriaRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/CategoriaRequest.java) |
| Contrato de datos | [CategoriaResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/CategoriaResponse.java) |
| Contrato de datos | [ClienteRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/ClienteRequest.java) |
| Contrato de datos | [ClienteResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/ClienteResponse.java) |
| Contrato de datos | [DepartamentoRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/DepartamentoRequest.java) |
| Contrato de datos | [DepartamentoResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/DepartamentoResponse.java) |
| Contrato de datos | [ProductoRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/ProductoRequest.java) |
| Contrato de datos | [ProductoResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/ProductoResponse.java) |
| Contrato de datos | [ProveedorRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/ProveedorRequest.java) |
| Contrato de datos | [ProveedorResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/ProveedorResponse.java) |
| Contrato de datos | [RutaEntregaRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/RutaEntregaRequest.java) |
| Contrato de datos | [RutaEntregaResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/RutaEntregaResponse.java) |
| Contrato de datos | [SedeRequest.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/SedeRequest.java) |
| Contrato de datos | [SedeResponse.java](../backend/src/main/java/com/techsupply/erp/maestra/api/dto/SedeResponse.java) |
| Dominio | [Almacen.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/Almacen.java) |
| Dominio | [CategoriaProducto.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/CategoriaProducto.java) |
| Dominio | [Cliente.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/Cliente.java) |
| Dominio | [Departamento.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/Departamento.java) |
| Dominio | [Producto.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/Producto.java) |
| Dominio | [Proveedor.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/Proveedor.java) |
| Dominio | [RutaEntrega.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/RutaEntrega.java) |
| Dominio | [Sede.java](../backend/src/main/java/com/techsupply/erp/maestra/domain/Sede.java) |
| Acceso a datos | [AlmacenRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/AlmacenRepository.java) |
| Acceso a datos | [CategoriaProductoRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/CategoriaProductoRepository.java) |
| Acceso a datos | [ClienteRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/ClienteRepository.java) |
| Acceso a datos | [DepartamentoRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/DepartamentoRepository.java) |
| Acceso a datos | [ProductoRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/ProductoRepository.java) |
| Acceso a datos | [ProveedorRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/ProveedorRepository.java) |
| Acceso a datos | [RutaEntregaRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/RutaEntregaRepository.java) |
| Acceso a datos | [SedeRepository.java](../backend/src/main/java/com/techsupply/erp/maestra/repository/SedeRepository.java) |
| Servicio | [CatalogoService.java](../backend/src/main/java/com/techsupply/erp/maestra/service/CatalogoService.java) |
| Servicio | [OrganizacionService.java](../backend/src/main/java/com/techsupply/erp/maestra/service/OrganizacionService.java) |
| API | [FlujoComercialController.java](../backend/src/main/java/com/techsupply/erp/nexus/api/FlujoComercialController.java) |
| Servicio | [ContextoComercialService.java](../backend/src/main/java/com/techsupply/erp/nexus/application/ContextoComercialService.java) |
| Servicio | [DespachoCompletoResult.java](../backend/src/main/java/com/techsupply/erp/nexus/application/DespachoCompletoResult.java) |
| Servicio | [DespachoCompletoUseCase.java](../backend/src/main/java/com/techsupply/erp/nexus/application/DespachoCompletoUseCase.java) |
| Servicio | [FlujoComercialService.java](../backend/src/main/java/com/techsupply/erp/nexus/application/FlujoComercialService.java) |
| Infraestructura y soporte | [LocalDemoData.java](../backend/src/main/java/com/techsupply/erp/nexus/local/LocalDemoData.java) |
| Infraestructura y soporte | [LocalPermissions.java](../backend/src/main/java/com/techsupply/erp/nexus/local/LocalPermissions.java) |
| API | [OutboxReporteController.java](../backend/src/main/java/com/techsupply/erp/reportes/api/OutboxReporteController.java) |
| API | [ReporteController.java](../backend/src/main/java/com/techsupply/erp/reportes/api/ReporteController.java) |
| Contrato de datos | [BalanceGeneralResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/BalanceGeneralResponse.java) |
| Contrato de datos | [ConciliacionBancariaResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/ConciliacionBancariaResponse.java) |
| Contrato de datos | [CuentaSaldoItem.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/CuentaSaldoItem.java) |
| Contrato de datos | [DashboardKpiResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/DashboardKpiResponse.java) |
| Contrato de datos | [EstadoResultadosResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/EstadoResultadosResponse.java) |
| Contrato de datos | [LibroMayorCuentaResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/LibroMayorCuentaResponse.java) |
| Contrato de datos | [LibroMayorMovimiento.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/LibroMayorMovimiento.java) |
| Contrato de datos | [RentabilidadComercialResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/RentabilidadComercialResponse.java) |
| Contrato de datos | [RentabilidadItemResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/RentabilidadItemResponse.java) |
| Contrato de datos | [ReporteFiscalResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/ReporteFiscalResponse.java) |
| Contrato de datos | [ReporteOperativoResponse.java](../backend/src/main/java/com/techsupply/erp/reportes/api/dto/ReporteOperativoResponse.java) |
| Servicio | [PdfExportService.java](../backend/src/main/java/com/techsupply/erp/reportes/service/PdfExportService.java) |
| Servicio | [ReporteFinancieroService.java](../backend/src/main/java/com/techsupply/erp/reportes/service/ReporteFinancieroService.java) |
| Servicio | [ReporteOperativoService.java](../backend/src/main/java/com/techsupply/erp/reportes/service/ReporteOperativoService.java) |
| API | [RrhhController.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/RrhhController.java) |
| Contrato de datos | [AsistenciaRequest.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/AsistenciaRequest.java) |
| Contrato de datos | [AsistenciaResponse.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/AsistenciaResponse.java) |
| Contrato de datos | [DetalleNominaResponse.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/DetalleNominaResponse.java) |
| Contrato de datos | [EmpleadoRequest.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/EmpleadoRequest.java) |
| Contrato de datos | [EmpleadoResponse.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/EmpleadoResponse.java) |
| Contrato de datos | [EmpleadoUpdateRequest.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/EmpleadoUpdateRequest.java) |
| Contrato de datos | [GenerarNominaRequest.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/GenerarNominaRequest.java) |
| Contrato de datos | [HistorialLaboralResponse.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/HistorialLaboralResponse.java) |
| Contrato de datos | [NominaResponse.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/NominaResponse.java) |
| Contrato de datos | [PagarNominaRequest.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/PagarNominaRequest.java) |
| Contrato de datos | [PagoNominaResponse.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/PagoNominaResponse.java) |
| Contrato de datos | [VacacionesRequest.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/VacacionesRequest.java) |
| Contrato de datos | [VacacionesResponse.java](../backend/src/main/java/com/techsupply/erp/rrhh/api/dto/VacacionesResponse.java) |
| Dominio | [DetalleNomina.java](../backend/src/main/java/com/techsupply/erp/rrhh/domain/DetalleNomina.java) |
| Dominio | [Empleado.java](../backend/src/main/java/com/techsupply/erp/rrhh/domain/Empleado.java) |
| Dominio | [HistorialLaboral.java](../backend/src/main/java/com/techsupply/erp/rrhh/domain/HistorialLaboral.java) |
| Dominio | [Nomina.java](../backend/src/main/java/com/techsupply/erp/rrhh/domain/Nomina.java) |
| Dominio | [PagoNomina.java](../backend/src/main/java/com/techsupply/erp/rrhh/domain/PagoNomina.java) |
| Dominio | [RegistroAsistencia.java](../backend/src/main/java/com/techsupply/erp/rrhh/domain/RegistroAsistencia.java) |
| Dominio | [SolicitudVacaciones.java](../backend/src/main/java/com/techsupply/erp/rrhh/domain/SolicitudVacaciones.java) |
| Acceso a datos | [DetalleNominaRepository.java](../backend/src/main/java/com/techsupply/erp/rrhh/repository/DetalleNominaRepository.java) |
| Acceso a datos | [EmpleadoRepository.java](../backend/src/main/java/com/techsupply/erp/rrhh/repository/EmpleadoRepository.java) |
| Acceso a datos | [HistorialLaboralRepository.java](../backend/src/main/java/com/techsupply/erp/rrhh/repository/HistorialLaboralRepository.java) |
| Acceso a datos | [NominaRepository.java](../backend/src/main/java/com/techsupply/erp/rrhh/repository/NominaRepository.java) |
| Acceso a datos | [PagoNominaRepository.java](../backend/src/main/java/com/techsupply/erp/rrhh/repository/PagoNominaRepository.java) |
| Acceso a datos | [RegistroAsistenciaRepository.java](../backend/src/main/java/com/techsupply/erp/rrhh/repository/RegistroAsistenciaRepository.java) |
| Acceso a datos | [SolicitudVacacionesRepository.java](../backend/src/main/java/com/techsupply/erp/rrhh/repository/SolicitudVacacionesRepository.java) |
| Servicio | [AsistenciaVacacionesService.java](../backend/src/main/java/com/techsupply/erp/rrhh/service/AsistenciaVacacionesService.java) |
| Servicio | [EmpleadoService.java](../backend/src/main/java/com/techsupply/erp/rrhh/service/EmpleadoService.java) |
| Servicio | [NominaService.java](../backend/src/main/java/com/techsupply/erp/rrhh/service/NominaService.java) |
| API | [AuthController.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/AuthController.java) |
| API | [BitacoraController.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/BitacoraController.java) |
| API | [RolController.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/RolController.java) |
| API | [UsuarioController.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/UsuarioController.java) |
| Contrato de datos | [BitacoraResponse.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/BitacoraResponse.java) |
| Contrato de datos | [CreateUsuarioRequest.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/CreateUsuarioRequest.java) |
| Contrato de datos | [LoginRequest.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/LoginRequest.java) |
| Contrato de datos | [LoginResponse.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/LoginResponse.java) |
| Contrato de datos | [PermisoResponse.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/PermisoResponse.java) |
| Contrato de datos | [RolResponse.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/RolResponse.java) |
| Contrato de datos | [UpdateRolPermisosRequest.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/UpdateRolPermisosRequest.java) |
| Contrato de datos | [UpdateUsuarioRequest.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/UpdateUsuarioRequest.java) |
| Contrato de datos | [UserInfoResponse.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/UserInfoResponse.java) |
| Contrato de datos | [UsuarioResponse.java](../backend/src/main/java/com/techsupply/erp/seguridad/api/dto/UsuarioResponse.java) |
| Dominio | [Permiso.java](../backend/src/main/java/com/techsupply/erp/seguridad/domain/Permiso.java) |
| Dominio | [Rol.java](../backend/src/main/java/com/techsupply/erp/seguridad/domain/Rol.java) |
| Dominio | [Usuario.java](../backend/src/main/java/com/techsupply/erp/seguridad/domain/Usuario.java) |
| Acceso a datos | [PermisoRepository.java](../backend/src/main/java/com/techsupply/erp/seguridad/repository/PermisoRepository.java) |
| Acceso a datos | [RolRepository.java](../backend/src/main/java/com/techsupply/erp/seguridad/repository/RolRepository.java) |
| Acceso a datos | [UsuarioRepository.java](../backend/src/main/java/com/techsupply/erp/seguridad/repository/UsuarioRepository.java) |
| Servicio | [AuthService.java](../backend/src/main/java/com/techsupply/erp/seguridad/service/AuthService.java) |
| Servicio | [BitacoraService.java](../backend/src/main/java/com/techsupply/erp/seguridad/service/BitacoraService.java) |
| Servicio | [RolService.java](../backend/src/main/java/com/techsupply/erp/seguridad/service/RolService.java) |
| Servicio | [UsuarioService.java](../backend/src/main/java/com/techsupply/erp/seguridad/service/UsuarioService.java) |
| Infraestructura y soporte | [AuditLoggerPort.java](../backend/src/main/java/com/techsupply/erp/shared/audit/AuditLoggerPort.java) |
| Infraestructura y soporte | [AuditLoggerService.java](../backend/src/main/java/com/techsupply/erp/shared/audit/AuditLoggerService.java) |
| Infraestructura y soporte | [BitacoraAuditoria.java](../backend/src/main/java/com/techsupply/erp/shared/audit/BitacoraAuditoria.java) |
| Infraestructura y soporte | [BitacoraAuditoriaRepository.java](../backend/src/main/java/com/techsupply/erp/shared/audit/BitacoraAuditoriaRepository.java) |
| Infraestructura y soporte | [BloqueoProceso.java](../backend/src/main/java/com/techsupply/erp/shared/concurrency/BloqueoProceso.java) |
| Infraestructura y soporte | [JpaNominaLock.java](../backend/src/main/java/com/techsupply/erp/shared/concurrency/JpaNominaLock.java) |
| Infraestructura y soporte | [NominaLockPort.java](../backend/src/main/java/com/techsupply/erp/shared/concurrency/NominaLockPort.java) |
| Infraestructura y soporte | [OpenApiConfig.java](../backend/src/main/java/com/techsupply/erp/shared/config/OpenApiConfig.java) |
| Infraestructura y soporte | [CrudSupport.java](../backend/src/main/java/com/techsupply/erp/shared/crud/CrudSupport.java) |
| Infraestructura y soporte | [DocumentoOrigen.java](../backend/src/main/java/com/techsupply/erp/shared/document/DocumentoOrigen.java) |
| Infraestructura y soporte | [DocumentoOrigenRepository.java](../backend/src/main/java/com/techsupply/erp/shared/document/DocumentoOrigenRepository.java) |
| Infraestructura y soporte | [DocumentoOrigenService.java](../backend/src/main/java/com/techsupply/erp/shared/document/DocumentoOrigenService.java) |
| Infraestructura y soporte | [BusinessException.java](../backend/src/main/java/com/techsupply/erp/shared/exception/BusinessException.java) |
| Infraestructura y soporte | [ForbiddenException.java](../backend/src/main/java/com/techsupply/erp/shared/exception/ForbiddenException.java) |
| Infraestructura y soporte | [GlobalExceptionHandler.java](../backend/src/main/java/com/techsupply/erp/shared/exception/GlobalExceptionHandler.java) |
| Infraestructura y soporte | [ResourceNotFoundException.java](../backend/src/main/java/com/techsupply/erp/shared/exception/ResourceNotFoundException.java) |
| Infraestructura y soporte | [UnauthorizedException.java](../backend/src/main/java/com/techsupply/erp/shared/exception/UnauthorizedException.java) |
| Dominio | [DocumentoGenerado.java](../backend/src/main/java/com/techsupply/erp/shared/outbox/domain/DocumentoGenerado.java) |
| Dominio | [TareaPersistente.java](../backend/src/main/java/com/techsupply/erp/shared/outbox/domain/TareaPersistente.java) |
| Acceso a datos | [DocumentoGeneradoRepository.java](../backend/src/main/java/com/techsupply/erp/shared/outbox/repository/DocumentoGeneradoRepository.java) |
| Acceso a datos | [TareaPersistenteRepository.java](../backend/src/main/java/com/techsupply/erp/shared/outbox/repository/TareaPersistenteRepository.java) |
| Servicio | [OutboxService.java](../backend/src/main/java/com/techsupply/erp/shared/outbox/service/OutboxService.java) |
| Infraestructura y soporte | [JdbcValues.java](../backend/src/main/java/com/techsupply/erp/shared/persistence/JdbcValues.java) |
| Infraestructura y soporte | [AuthPort.java](../backend/src/main/java/com/techsupply/erp/shared/security/AuthPort.java) |
| Infraestructura y soporte | [AuthPortAdapter.java](../backend/src/main/java/com/techsupply/erp/shared/security/AuthPortAdapter.java) |
| Infraestructura y soporte | [AuthenticatedUser.java](../backend/src/main/java/com/techsupply/erp/shared/security/AuthenticatedUser.java) |
| Infraestructura y soporte | [JwtAuthenticationFilter.java](../backend/src/main/java/com/techsupply/erp/shared/security/JwtAuthenticationFilter.java) |
| Infraestructura y soporte | [JwtProvider.java](../backend/src/main/java/com/techsupply/erp/shared/security/JwtProvider.java) |
| Infraestructura y soporte | [SecurityConfig.java](../backend/src/main/java/com/techsupply/erp/shared/security/SecurityConfig.java) |
| Infraestructura y soporte | [RfcValidator.java](../backend/src/main/java/com/techsupply/erp/shared/validation/RfcValidator.java) |
| Infraestructura y soporte | [ValidRfc.java](../backend/src/main/java/com/techsupply/erp/shared/validation/ValidRfc.java) |
| Infraestructura y soporte | [PageResponse.java](../backend/src/main/java/com/techsupply/erp/shared/web/PageResponse.java) |
| Infraestructura y soporte | [SearchSpecification.java](../backend/src/main/java/com/techsupply/erp/shared/web/SearchSpecification.java) |
| API | [VentasController.java](../backend/src/main/java/com/techsupply/erp/ventas/api/VentasController.java) |
| Contrato de datos | [CotizacionRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/CotizacionRequest.java) |
| Contrato de datos | [CotizacionResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/CotizacionResponse.java) |
| Contrato de datos | [DetalleCotizacionRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/DetalleCotizacionRequest.java) |
| Contrato de datos | [DetalleCotizacionResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/DetalleCotizacionResponse.java) |
| Contrato de datos | [DetalleOrdenVentaRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/DetalleOrdenVentaRequest.java) |
| Contrato de datos | [DetalleOrdenVentaResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/DetalleOrdenVentaResponse.java) |
| Contrato de datos | [EnvioResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/EnvioResponse.java) |
| Contrato de datos | [EnvioUpdateRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/EnvioUpdateRequest.java) |
| Contrato de datos | [FacturaRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/FacturaRequest.java) |
| Contrato de datos | [FacturaResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/FacturaResponse.java) |
| Contrato de datos | [OrdenVentaRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/OrdenVentaRequest.java) |
| Contrato de datos | [OrdenVentaResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/OrdenVentaResponse.java) |
| Contrato de datos | [PagoClienteRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/PagoClienteRequest.java) |
| Contrato de datos | [PagoClienteResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/PagoClienteResponse.java) |
| Contrato de datos | [RemisionRequest.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/RemisionRequest.java) |
| Contrato de datos | [RemisionResponse.java](../backend/src/main/java/com/techsupply/erp/ventas/api/dto/RemisionResponse.java) |
| Dominio | [Cotizacion.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/Cotizacion.java) |
| Dominio | [DetalleCotizacion.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/DetalleCotizacion.java) |
| Dominio | [DetalleOrdenVenta.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/DetalleOrdenVenta.java) |
| Dominio | [EnvioTransportista.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/EnvioTransportista.java) |
| Dominio | [Factura.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/Factura.java) |
| Dominio | [OrdenVenta.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/OrdenVenta.java) |
| Dominio | [PagoCliente.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/PagoCliente.java) |
| Dominio | [Remision.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/Remision.java) |
| Dominio | [ReservaInventario.java](../backend/src/main/java/com/techsupply/erp/ventas/domain/ReservaInventario.java) |
| Acceso a datos | [CotizacionRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/CotizacionRepository.java) |
| Acceso a datos | [DetalleCotizacionRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/DetalleCotizacionRepository.java) |
| Acceso a datos | [DetalleOrdenVentaRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/DetalleOrdenVentaRepository.java) |
| Acceso a datos | [EnvioTransportistaRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/EnvioTransportistaRepository.java) |
| Acceso a datos | [FacturaRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/FacturaRepository.java) |
| Acceso a datos | [OrdenVentaRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/OrdenVentaRepository.java) |
| Acceso a datos | [PagoClienteRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/PagoClienteRepository.java) |
| Acceso a datos | [RemisionRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/RemisionRepository.java) |
| Acceso a datos | [ReservaInventarioRepository.java](../backend/src/main/java/com/techsupply/erp/ventas/repository/ReservaInventarioRepository.java) |
| Servicio | [CotizacionService.java](../backend/src/main/java/com/techsupply/erp/ventas/service/CotizacionService.java) |
| Servicio | [DespachoFacturacionService.java](../backend/src/main/java/com/techsupply/erp/ventas/service/DespachoFacturacionService.java) |
| Servicio | [OrdenVentaService.java](../backend/src/main/java/com/techsupply/erp/ventas/service/OrdenVentaService.java) |
