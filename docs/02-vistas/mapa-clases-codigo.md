# Correspondencia entre diagramas y clases Java

Los diagramas `clases/01..08` reflejan atributos de las clases reales; el 09 explica la nueva orquestación. Los vínculos por UUID son conceptuales.

| Clase | Módulo | Código |
|---|---|---|
| Permiso | Seguridad y acceso | [Permiso.java](../../backend/src/main/java/com/techsupply/erp/seguridad/domain/Permiso.java) |
| Rol | Seguridad y acceso | [Rol.java](../../backend/src/main/java/com/techsupply/erp/seguridad/domain/Rol.java) |
| Usuario | Seguridad y acceso | [Usuario.java](../../backend/src/main/java/com/techsupply/erp/seguridad/domain/Usuario.java) |
| Almacen | Datos maestros | [Almacen.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/Almacen.java) |
| CategoriaProducto | Datos maestros | [CategoriaProducto.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/CategoriaProducto.java) |
| Cliente | Datos maestros | [Cliente.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/Cliente.java) |
| Departamento | Datos maestros | [Departamento.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/Departamento.java) |
| Producto | Datos maestros | [Producto.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/Producto.java) |
| Proveedor | Datos maestros | [Proveedor.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/Proveedor.java) |
| RutaEntrega | Datos maestros | [RutaEntrega.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/RutaEntrega.java) |
| Sede | Datos maestros | [Sede.java](../../backend/src/main/java/com/techsupply/erp/maestra/domain/Sede.java) |
| CuentaPorPagar | Abastecimiento | [CuentaPorPagar.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/CuentaPorPagar.java) |
| DetalleDevolucion | Abastecimiento | [DetalleDevolucion.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleDevolucion.java) |
| DetalleOrdenCompra | Abastecimiento | [DetalleOrdenCompra.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleOrdenCompra.java) |
| DetalleRecepcion | Abastecimiento | [DetalleRecepcion.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleRecepcion.java) |
| DetalleRequisicion | Abastecimiento | [DetalleRequisicion.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/DetalleRequisicion.java) |
| DevolucionProveedor | Abastecimiento | [DevolucionProveedor.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/DevolucionProveedor.java) |
| HistorialPrecioProveedor | Abastecimiento | [HistorialPrecioProveedor.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/HistorialPrecioProveedor.java) |
| OrdenCompra | Abastecimiento | [OrdenCompra.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/OrdenCompra.java) |
| RecepcionBienes | Abastecimiento | [RecepcionBienes.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/RecepcionBienes.java) |
| RequisicionAutomaticaActiva | Abastecimiento | [RequisicionAutomaticaActiva.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/RequisicionAutomaticaActiva.java) |
| RequisicionAutomaticaActivaId | Abastecimiento | [RequisicionAutomaticaActivaId.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/RequisicionAutomaticaActivaId.java) |
| RequisicionCompra | Abastecimiento | [RequisicionCompra.java](../../backend/src/main/java/com/techsupply/erp/compras/domain/RequisicionCompra.java) |
| AlertaStock | Control de existencias | [AlertaStock.java](../../backend/src/main/java/com/techsupply/erp/inventario/domain/AlertaStock.java) |
| ClasificacionAbc | Control de existencias | [ClasificacionAbc.java](../../backend/src/main/java/com/techsupply/erp/inventario/domain/ClasificacionAbc.java) |
| ConteoCiclico | Control de existencias | [ConteoCiclico.java](../../backend/src/main/java/com/techsupply/erp/inventario/domain/ConteoCiclico.java) |
| DetalleConteo | Control de existencias | [DetalleConteo.java](../../backend/src/main/java/com/techsupply/erp/inventario/domain/DetalleConteo.java) |
| MovimientoInventario | Control de existencias | [MovimientoInventario.java](../../backend/src/main/java/com/techsupply/erp/inventario/domain/MovimientoInventario.java) |
| StockAlmacen | Control de existencias | [StockAlmacen.java](../../backend/src/main/java/com/techsupply/erp/inventario/domain/StockAlmacen.java) |
| Cotizacion | Operación comercial | [Cotizacion.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/Cotizacion.java) |
| DetalleCotizacion | Operación comercial | [DetalleCotizacion.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/DetalleCotizacion.java) |
| DetalleOrdenVenta | Operación comercial | [DetalleOrdenVenta.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/DetalleOrdenVenta.java) |
| EnvioTransportista | Operación comercial | [EnvioTransportista.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/EnvioTransportista.java) |
| Factura | Operación comercial | [Factura.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/Factura.java) |
| OrdenVenta | Operación comercial | [OrdenVenta.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/OrdenVenta.java) |
| PagoCliente | Operación comercial | [PagoCliente.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/PagoCliente.java) |
| Remision | Operación comercial | [Remision.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/Remision.java) |
| ReservaInventario | Operación comercial | [ReservaInventario.java](../../backend/src/main/java/com/techsupply/erp/ventas/domain/ReservaInventario.java) |
| AsientoContable | Finanzas | [AsientoContable.java](../../backend/src/main/java/com/techsupply/erp/contabilidad/domain/AsientoContable.java) |
| CuentaContable | Finanzas | [CuentaContable.java](../../backend/src/main/java/com/techsupply/erp/contabilidad/domain/CuentaContable.java) |
| DetalleAsiento | Finanzas | [DetalleAsiento.java](../../backend/src/main/java/com/techsupply/erp/contabilidad/domain/DetalleAsiento.java) |
| PagoProveedor | Finanzas | [PagoProveedor.java](../../backend/src/main/java/com/techsupply/erp/contabilidad/domain/PagoProveedor.java) |
| PeriodoContable | Finanzas | [PeriodoContable.java](../../backend/src/main/java/com/techsupply/erp/contabilidad/domain/PeriodoContable.java) |
| PresupuestoDepartamento | Finanzas | [PresupuestoDepartamento.java](../../backend/src/main/java/com/techsupply/erp/contabilidad/domain/PresupuestoDepartamento.java) |
| DetalleNomina | Personas | [DetalleNomina.java](../../backend/src/main/java/com/techsupply/erp/rrhh/domain/DetalleNomina.java) |
| Empleado | Personas | [Empleado.java](../../backend/src/main/java/com/techsupply/erp/rrhh/domain/Empleado.java) |
| HistorialLaboral | Personas | [HistorialLaboral.java](../../backend/src/main/java/com/techsupply/erp/rrhh/domain/HistorialLaboral.java) |
| Nomina | Personas | [Nomina.java](../../backend/src/main/java/com/techsupply/erp/rrhh/domain/Nomina.java) |
| PagoNomina | Personas | [PagoNomina.java](../../backend/src/main/java/com/techsupply/erp/rrhh/domain/PagoNomina.java) |
| RegistroAsistencia | Personas | [RegistroAsistencia.java](../../backend/src/main/java/com/techsupply/erp/rrhh/domain/RegistroAsistencia.java) |
| SolicitudVacaciones | Personas | [SolicitudVacaciones.java](../../backend/src/main/java/com/techsupply/erp/rrhh/domain/SolicitudVacaciones.java) |
| FlujoComercialController | Orquestación / local | [FlujoComercialController.java](../../backend/src/main/java/com/techsupply/erp/nexus/api/FlujoComercialController.java) |
| ContextoComercialService | Orquestación / local | [ContextoComercialService.java](../../backend/src/main/java/com/techsupply/erp/nexus/application/ContextoComercialService.java) |
| DespachoCompletoResult | Orquestación / local | [DespachoCompletoResult.java](../../backend/src/main/java/com/techsupply/erp/nexus/application/DespachoCompletoResult.java) |
| DespachoCompletoUseCase | Orquestación / local | [DespachoCompletoUseCase.java](../../backend/src/main/java/com/techsupply/erp/nexus/application/DespachoCompletoUseCase.java) |
| FlujoComercialService | Orquestación / local | [FlujoComercialService.java](../../backend/src/main/java/com/techsupply/erp/nexus/application/FlujoComercialService.java) |
| LocalDemoData | Orquestación / local | [LocalDemoData.java](../../backend/src/main/java/com/techsupply/erp/nexus/local/LocalDemoData.java) |
| LocalPermissions | Orquestación / local | [LocalPermissions.java](../../backend/src/main/java/com/techsupply/erp/nexus/local/LocalPermissions.java) |
| NominaLockPort | Concurrencia portable | [NominaLockPort.java](../../backend/src/main/java/com/techsupply/erp/shared/concurrency/NominaLockPort.java) |
| BloqueoProceso | Concurrencia portable | [BloqueoProceso.java](../../backend/src/main/java/com/techsupply/erp/shared/concurrency/BloqueoProceso.java) |
| JpaNominaLock | Concurrencia portable | [JpaNominaLock.java](../../backend/src/main/java/com/techsupply/erp/shared/concurrency/JpaNominaLock.java) |
