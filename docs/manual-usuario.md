# Manual de usuario

## Acceso

Abrir `http://127.0.0.1:5174` después de iniciar ambos procesos. La pantalla muestra las credenciales de demostración. Usar `admin` / `Nexus2026!` para el recorrido completo. La sesión es propia de la pestaña y de este sistema. Cerrar sesión desde el perfil al pie del menú.

## Centro de operaciones

El tablero reúne inventario valorizado, ventas facturadas, pedidos activos y cuentas por cobrar cuando el rol tiene permiso de reportes. Muestra productos bajo mínimo y pedidos recientes. Los valores cambian con las operaciones guardadas; no son cifras decorativas.

## Flujo comercial

1. Abrir **Flujo comercial → Nuevo pedido**.
2. Elegir cliente y almacén. Agregar uno o varios productos y cantidades.
3. Pulsar **Confirmar pedido**. Si no hay stock o crédito, el sistema explica el rechazo.
4. La orden queda CONFIRMADA. Esto reserva unidades; el stock físico permanece igual.
5. Con `admin` o `almacen`, pulsar **Despachar y facturar**. Capturar transportista y guía opcional.
6. Confirmar. Se crean remisión y factura académica con salida y asiento. Si falla un paso, la operación se revierte.
7. Si se repite un despacho ya completado por la API, se recuperan sus documentos existentes sin descontar nuevamente.

El usuario `cliente` utiliza el mismo flujo como portal B2B y solo dispone del cliente vinculado a su sesión. No puede despachar ni ver datos administrativos de otros clientes.

## Catálogos y organización

**Catálogos** permite administrar categorías, proveedores, clientes y productos. Crea primero los registros que un producto requiere. Los formularios validan campos y el servidor comprueba permisos y duplicados. La baja conserva los registros históricos.

**Organización** administra sedes, departamentos, almacenes y rutas. El conjunto inicial incluye tres sedes y un almacén para poder recorrer los flujos sin preparación adicional.

## Abastecimiento

Crear requisición para un departamento, agregar partidas y aprobarla. Se verifica presupuesto del periodo. Emitir la orden vinculada y registrar recepción en el almacén, indicando las cantidades efectivamente aceptadas. La recepción puede ser parcial y genera stock y CxP. Para reintentar una solicitud desde una integración, conservar su clave de idempotencia.

Las devoluciones completas a proveedor no tienen todavía un flujo de API/UI terminado; el caso de uso y el modelo están documentados para evolución.

## Inventario

Consultar físico, reservado y disponible. Registrar movimientos autorizados con motivo. Para un conteo, seleccionar almacén, capturar cantidades físicas y aplicar ajuste. No se deben retirar existencias comprometidas en reservas activas. Consultar alertas y recalcular ABC desde las vistas disponibles.

Los códigos de barras se capturan como datos de producto; no se verificó un lector físico. El mecanismo periódico de obsolescencia no se ejecuta como servicio independiente.

## Ventas y cobros

Las pantallas especializadas permiten cotizaciones, órdenes, remisiones, facturas, pagos y envíos. Para nuevas entregas usar **Flujo comercial**, que conserva atomicidad de remisión y factura. En Facturas registrar un pago dentro del saldo pendiente. Los registros de pago son locales y no realizan movimientos bancarios.

## Finanzas

Consultar plan de cuentas, periodos, presupuestos, asientos, balanza y obligaciones. Un asiento manual requiere líneas balanceadas en debe y haber. Las cuentas deben estar activas y el periodo abierto. Los datos iniciales incluyen cuentas operativas y apertura del inventario.

## Personas

Consultar y crear empleados; mantener historial laboral de puesto, salario y vigencia. Registrar asistencias y solicitudes de vacaciones. Calcular nómina en BORRADOR, revisar, confirmar y después pagar. Cada cambio de estado tiene reglas y permiso propio; no se puede pagar una nómina sin confirmar. Los cálculos son académicos.

## Inteligencia

Consultar tableros, rentabilidad, libro mayor, estados, conciliación y resumen fiscal según permisos. Los controles de descarga producen PDF/CSV desde datos locales. Un PDF académico no sustituye un CFDI ni se envía al SAT.

## Administración

Administrar usuarios y asignar roles existentes; revisar la matriz de permisos y la bitácora. El fixture configura roles específicos para cada área. La autorización real se comprueba en backend; ocultar un menú por sí solo no habilita ni protege datos.

## Problemas frecuentes

| Mensaje o síntoma | Qué revisar |
|---|---|
| No conecta / error de red | Backend en 8082 y frontend en 5174; ambos procesos activos |
| Sesión no válida | Volver a iniciar sesión en esta pestaña |
| Permiso insuficiente | Usar el rol que corresponde a la operación; `admin` para demo completa |
| Stock o crédito insuficiente | Cantidades disponibles y saldo/compromisos del cliente |
| Presupuesto no configurado | Periodo y presupuesto del departamento en Finanzas |
| Cuenta requerida no activa | Plan de cuentas y cuenta mencionada en el mensaje |
| Archivo local bloqueado | Cerrar la segunda instancia del backend |
| Documentos parciales previos | Revisar remisión/factura creadas por endpoints individuales antes de repetir la fachada |

## Glosario

**SKU:** código único del producto. **Disponible:** físico menos reservado. **Requisición:** solicitud interna de compra. **CxP/CxC:** cuentas por pagar/cobrar. **Remisión:** documento de salida. **Póliza:** asiento con partida doble. **Idempotencia:** repetir una intención sin duplicar su efecto. **Vigencia:** periodo durante el que un salario o condición aplica.

## Capturas del recorrido verificado

![Centro de operaciones con datos locales](capturas/01-centro-operaciones.jpg)

1. La barra lateral reúne flujo transversal y módulos especializados.
2. Los indicadores reflejan la venta académica de demostración y el nuevo valor del inventario.
3. El foco de inventario identifica productos bajo su mínimo configurado.

![Pedido despachado y factura emitida](capturas/02-flujo-comercial.jpg)

1. El aviso muestra los folios de remisión y factura de la misma operación.
2. La orden pasó a DESPACHADA y su siguiente paso figura Completado.
3. El crédito disponible conserva el saldo facturado del cliente; no se restituye hasta registrar cobro.
