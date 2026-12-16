# Casos de uso de TechSupply Nexus (+1)

Los identificadores UC-01..54 organizan los escenarios funcionales del sistema. **Implementado** significa que existe código; la validación ejecutada se documenta por separado en `../pruebas.md`. **Parcial** identifica límites reales. **Diseñado** no se presenta como disponible.

Actores: Administrador, Compras, Almacén, Ventas, Contador, RRHH, Empleado (autoservicio objetivo), Dirección y Cliente B2B. Transportista y SAT son destinatarios externos propuestos; la demostración no los invoca.

| ID | Escenario | Módulo | Estado |
|---|---|---|---|
| [UC-01](#uc-01) | Autenticar usuario con sesión JWT | Seguridad y acceso | Implementado |
| [UC-02](#uc-02) | Gestionar usuarios | Seguridad y acceso | Implementado |
| [UC-03](#uc-03) | Gestionar roles y permisos (RBAC) | Seguridad y acceso | Parcial |
| [UC-04](#uc-04) | Consultar bitácora de auditoría de cambios | Seguridad y acceso | Implementado |
| [UC-05](#uc-05) | Gestionar catálogo de productos (SKU único y categorización multinivel) | Datos maestros | Implementado |
| [UC-06](#uc-06) | Gestionar catálogo de proveedores | Datos maestros | Implementado |
| [UC-07](#uc-07) | Gestionar catálogo de clientes | Datos maestros | Implementado |
| [UC-08](#uc-08) | Gestionar almacenes y sedes | Datos maestros | Parcial |
| [UC-09](#uc-09) | Gestionar rutas de entrega | Datos maestros | Implementado |
| [UC-10](#uc-10) | Generar requisición de compra manual | Abastecimiento | Implementado |
| [UC-11](#uc-11) | Generar requisición automática por umbral mínimo | Abastecimiento | Parcial |
| [UC-12](#uc-12) | Aprobar requisición de compra (validando presupuesto) | Abastecimiento | Implementado |
| [UC-13](#uc-13) | Generar orden de compra con trazabilidad | Abastecimiento | Implementado |
| [UC-14](#uc-14) | Consultar histórico de precios y rendimiento de proveedor | Abastecimiento | Parcial |
| [UC-15](#uc-15) | Verificar y recibir bienes contra orden (cantidad, calidad, precio) | Abastecimiento | Implementado |
| [UC-16](#uc-16) | Gestionar devoluciones a proveedores | Abastecimiento | Diseñado |
| [UC-17](#uc-17) | Registrar cuenta por pagar automática | Abastecimiento | Implementado |
| [UC-18](#uc-18) | Consultar disponibilidad de stock en tiempo real | Control de existencias | Implementado |
| [UC-19](#uc-19) | Registrar entrada de bienes en inventario | Control de existencias | Implementado |
| [UC-20](#uc-20) | Registrar salida de bienes de inventario | Control de existencias | Implementado |
| [UC-21](#uc-21) | Realizar ajustes de inventario auditados | Control de existencias | Implementado |
| [UC-22](#uc-22) | Realizar conteos cíclicos de inventario | Control de existencias | Implementado |
| [UC-23](#uc-23) | Escanear códigos de barras en almacén | Control de existencias | Parcial |
| [UC-24](#uc-24) | Generar alertas de stock bajo y stock obsoleto | Control de existencias | Parcial |
| [UC-25](#uc-25) | Generar clasificación y análisis ABC de inventario | Control de existencias | Implementado |
| [UC-26](#uc-26) | Generar reporte de rotación de inventario | Control de existencias | Implementado |
| [UC-27](#uc-27) | Realizar pedido en línea (Portal de clientes) | Operación comercial | Parcial |
| [UC-28](#uc-28) | Gestionar cotizaciones | Operación comercial | Implementado |
| [UC-29](#uc-29) | Crear orden de venta | Operación comercial | Implementado |
| [UC-30](#uc-30) | Calcular impuestos, descuentos y comisiones automáticamente | Operación comercial | Implementado |
| [UC-31](#uc-31) | Validar límite de crédito y gestión de cobranza | Operación comercial | Implementado |
| [UC-32](#uc-32) | Generar documentos de venta (orden, remisión, factura) | Operación comercial | Parcial |
| [UC-33](#uc-33) | Registrar pago de cliente (cuentas por cobrar) | Operación comercial | Implementado |
| [UC-34](#uc-34) | Consultar historial completo de cliente y crédito disponible | Operación comercial | Implementado |
| [UC-35](#uc-35) | Gestionar y rastrear envíos con transportista | Operación comercial | Parcial |
| [UC-36](#uc-36) | Gestionar plan de cuentas | Finanzas | Implementado |
| [UC-37](#uc-37) | Generar asientos contables automáticos desde operaciones | Finanzas | Implementado |
| [UC-38](#uc-38) | Registrar asientos contables manuales | Finanzas | Implementado |
| [UC-39](#uc-39) | Consultar libro mayor general | Finanzas | Implementado |
| [UC-40](#uc-40) | Generar balance de prueba en tiempo real | Finanzas | Implementado |
| [UC-41](#uc-41) | Generar estados financieros (Resultados, Balance, Flujo de Caja) | Finanzas | Implementado |
| [UC-42](#uc-42) | Realizar conciliación operativa y contable | Finanzas | Parcial |
| [UC-43](#uc-43) | Gestionar control presupuestario por departamento | Finanzas | Implementado |
| [UC-44](#uc-44) | Auditar trazabilidad de documento fuente a asiento contable | Finanzas | Implementado |
| [UC-45](#uc-45) | Generar reportes fiscales (SAT, IVA y retenciones) | Finanzas | Parcial |
| [UC-46](#uc-46) | Gestionar historial de empleados (contrato, puesto, salario) | Personas | Parcial |
| [UC-47](#uc-47) | Registrar y controlar asistencia | Personas | Parcial |
| [UC-48](#uc-48) | Gestionar solicitudes y saldo de vacaciones | Personas | Parcial |
| [UC-49](#uc-49) | Calcular y procesar nómina automática | Personas | Implementado |
| [UC-50](#uc-50) | Generar reportes de costos de personal por departamento | Personas | Parcial |
| [UC-51](#uc-51) | Visualizar dashboards ejecutivos en tiempo real | Inteligencia operativa | Implementado |
| [UC-52](#uc-52) | Generar reportes parametrizables | Inteligencia operativa | Parcial |
| [UC-53](#uc-53) | Consultar rentabilidad por cliente | Inteligencia operativa | Implementado |
| [UC-54](#uc-54) | Consultar reporte de margen operativo | Inteligencia operativa | Implementado |

## UC-01

**Autenticar usuario con sesión JWT**

- Actor principal: Todos los usuarios.
- Requisito de origen: `RF-SEG-01`, `RNF-03`.
- Precondición: aplicación iniciada y cuenta de acceso registrada; no requiere sesión previa.
- Disparador: el actor selecciona la operación en Seguridad y acceso.
- Flujo específico: Capturar usuario y contraseña; localizar cuenta activa; verificar BCrypt; emitir JWT y datos de permisos.
- Postcondición: JWT válido con expiración; no se entregan hashes de contraseña.
- Criterio de aceptación: Una solicitud sin sesión devuelve 401; sin permiso devuelve 403; cambios permitidos quedan auditados.
- Alternativas: Credenciales incorrectas o usuario inactivo: 401, con evento de seguridad.
- API del módulo (base `/api/v1`): `/auth/login, /usuarios, /roles, /bitacora`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-02

**Gestionar usuarios**

- Actor principal: Administrador del Sistema.
- Requisito de origen: `RF-SEG-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Seguridad y acceso.
- Flujo específico: Capturar identidad y vínculos de sede/cliente/empleado; comprobar usuario y correo únicos; asignar roles; guardar y auditar.
- Postcondición: Usuario consultable y roles asociados.
- Criterio de aceptación: Una solicitud sin sesión devuelve 401; sin permiso devuelve 403; cambios permitidos quedan auditados.
- Alternativas: Identidad duplicada o referencias inválidas: rechazar sin alta parcial.
- API del módulo (base `/api/v1`): `/auth/login, /usuarios, /roles, /bitacora`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-03

**Gestionar roles y permisos (RBAC)**

- Actor principal: Administrador del Sistema.
- Requisito de origen: `RF-SEG-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Seguridad y acceso.
- Flujo específico: Consultar roles y permisos; seleccionar un rol existente; cambiar asignación de permisos autorizada; actualizar accesos.
- Postcondición: La siguiente carga de principal usa los permisos vigentes; alta de roles nuevos pendiente.
- Criterio de aceptación: Una solicitud sin sesión devuelve 401; sin permiso devuelve 403; cambios permitidos quedan auditados.
- Alternativas: Sin permiso administrativo: 403.
- API del módulo (base `/api/v1`): `/auth/login, /usuarios, /roles, /bitacora`.
- Alcance y límites: Asignación de roles existentes; alta de roles no expuesta en la API.

## UC-04

**Consultar bitácora de auditoría de cambios**

- Actor principal: Administrador del Sistema.
- Requisito de origen: `RF-SEG-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Seguridad y acceso.
- Flujo específico: Elegir filtros de bitácora; consultar registros paginados; examinar usuario, entidad, antes y después.
- Postcondición: Consulta sin modificar eventos; no existe endpoint de edición de bitácora.
- Criterio de aceptación: Una solicitud sin sesión devuelve 401; sin permiso devuelve 403; cambios permitidos quedan auditados.
- Alternativas: Acceso a bitácora restringido por permiso.
- API del módulo (base `/api/v1`): `/auth/login, /usuarios, /roles, /bitacora`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-05

**Gestionar catálogo de productos (SKU único y categorización multinivel)**

- Actor principal: Administrador, Almacén.
- Requisito de origen: `RF-MAE-01`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Datos maestros.
- Flujo específico: Elegir categoría y proveedor; capturar SKU, precios y mínimos; validar unicidad; guardar o desactivar con auditoría.
- Postcondición: Producto activo consultable; baja lógica conserva historia.
- Criterio de aceptación: Crear un registro válido lo hace consultable; un SKU o RFC duplicado debe rechazarse; bajas son lógicas.
- Alternativas: SKU o código duplicado, precio inválido o categoría inexistente: rechazar.
- API del módulo (base `/api/v1`): `/productos, /proveedores, /clientes, /sedes, /almacenes, /rutas`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-06

**Gestionar catálogo de proveedores**

- Actor principal: Gerente de Compras.
- Requisito de origen: `RF-MAE-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Datos maestros.
- Flujo específico: Capturar RFC, razón social y contacto; validar formato y duplicados; guardar datos comerciales.
- Postcondición: Proveedor disponible para nuevas órdenes.
- Criterio de aceptación: Crear un registro válido lo hace consultable; un SKU o RFC duplicado debe rechazarse; bajas son lógicas.
- Alternativas: RFC inválido o duplicado: rechazar.
- API del módulo (base `/api/v1`): `/productos, /proveedores, /clientes, /sedes, /almacenes, /rutas`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-07

**Gestionar catálogo de clientes**

- Actor principal: Vendedor.
- Requisito de origen: `RF-MAE-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Datos maestros.
- Flujo específico: Capturar RFC, entrega, crédito y días; validar límites y duplicados; guardar cliente.
- Postcondición: Cliente disponible con saldo y compromisos separados.
- Criterio de aceptación: Crear un registro válido lo hace consultable; un SKU o RFC duplicado debe rechazarse; bajas son lógicas.
- Alternativas: Datos fiscales inválidos o importes negativos: rechazar.
- API del módulo (base `/api/v1`): `/productos, /proveedores, /clientes, /sedes, /almacenes, /rutas`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-08

**Gestionar almacenes y sedes**

- Actor principal: Administrador, Almacén.
- Requisito de origen: `RF-MAE-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Datos maestros.
- Flujo específico: Crear sede; asociar departamento y almacén; asignar códigos y dirección; consultar estructura.
- Postcondición: Organización navegable; fixture inicial disponible.
- Criterio de aceptación: Crear un registro válido lo hace consultable; un SKU o RFC duplicado debe rechazarse; bajas son lógicas.
- Alternativas: Código duplicado o sede inexistente: rechazar.
- API del módulo (base `/api/v1`): `/productos, /proveedores, /clientes, /sedes, /almacenes, /rutas`.
- Alcance y límites: CRUD de sedes y almacenes; fixture crea tres sedes.

## UC-09

**Gestionar rutas de entrega**

- Actor principal: Administrador, Almacén.
- Requisito de origen: `RF-MAE-06`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Datos maestros.
- Flujo específico: Elegir almacén; definir zona y tiempo estimado; guardar ruta activa.
- Postcondición: Ruta seleccionable al generar remisión.
- Criterio de aceptación: Crear un registro válido lo hace consultable; un SKU o RFC duplicado debe rechazarse; bajas son lógicas.
- Alternativas: Almacén inexistente o tiempo no positivo: rechazar.
- API del módulo (base `/api/v1`): `/productos, /proveedores, /clientes, /sedes, /almacenes, /rutas`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-10

**Generar requisición de compra manual**

- Actor principal: Gerente de Compras.
- Requisito de origen: `RF-COM-01`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Elegir departamento y almacén; justificar necesidad; agregar cantidades; guardar requisición manual.
- Postcondición: Requisición pendiente para revisión de compras.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: Partidas vacías, cantidades inválidas o alcance de sede incorrecto: rechazar.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-11

**Generar requisición automática por umbral mínimo**

- Actor principal: Sistema / Temporizador.
- Requisito de origen: `RF-COM-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Un movimiento detecta disponible bajo mínimo; calcular cantidad sugerida; verificar propuesta activa; registrar requisición automática.
- Postcondición: Propuesta de compra persistida; temporizador general queda como evolución.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: Una propuesta activa para el SKU evita duplicar la necesidad.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Disparo desde movimientos de inventario; no hay temporizador dedicado.

## UC-12

**Aprobar requisición de compra (validando presupuesto)**

- Actor principal: Gerente de Compras.
- Requisito de origen: `RF-COM-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Bloquear requisición; validar estado pendiente; calcular importe; verificar y comprometer presupuesto; aprobar.
- Postcondición: Requisición aprobada y compromiso presupuestario actualizado.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: Presupuesto insuficiente o estado no aprobable: rollback.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-13

**Generar orden de compra con trazabilidad**

- Actor principal: Gerente de Compras.
- Requisito de origen: `RF-COM-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Seleccionar requisición y proveedor; definir entrega y precios; validar partidas y compromiso; emitir orden.
- Postcondición: Orden foliada con trazabilidad y precios pactados.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: Partidas incompatibles o compromiso adicional sin presupuesto: rechazar.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-14

**Consultar histórico de precios y rendimiento de proveedor**

- Actor principal: Gerente de Compras.
- Requisito de origen: `RF-COM-04`, `RF-MAE-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Seleccionar proveedor y producto; consultar precios históricos asociados a compras; comparar antecedentes.
- Postcondición: Histórico visible; indicadores avanzados de rendimiento pendientes.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: No hay datos: devolver lista vacía; consulta sin permisos: 403.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Histórico de precios consultable; evaluación cuantitativa de rendimiento pendiente.

## UC-15

**Verificar y recibir bienes contra orden (cantidad, calidad, precio)**

- Actor principal: Encargado de Almacén.
- Requisito de origen: `RF-COM-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Elegir orden y almacén; identificar partidas pendientes; aceptar/rechazar cantidades y verificar precio; registrar con clave de reintento.
- Postcondición: Recepción, stock, CxP, presupuesto y asiento coherentes en una transacción.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: Sobre-recepción o precio discrepante: rechazar; clave repetida compatible: recuperar resultado.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-16

**Gestionar devoluciones a proveedores**

- Actor principal: Almacén, Compras.
- Requisito de origen: `RF-COM-06`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Seleccionar recepción aceptada; indicar SKU, cantidad y motivo; verificar disponibilidad no reservada; diseñar devolución y nota de crédito.
- Postcondición: Modelo y diseño presentes; endpoint/UI completo todavía no implementado.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: Diseño: impedir devolver más de lo recibido o mercancía ya comprometida.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Modelo de devolución presente; falta endpoint operativo completo.

## UC-17

**Registrar cuenta por pagar automática**

- Actor principal: Contador / Sistema.
- Requisito de origen: `RF-COM-06`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Abastecimiento.
- Flujo específico: Tomar importe de la recepción aceptada; crear obligación a proveedor; asociar recepción y asiento.
- Postcondición: Cuenta por pagar con saldo inicial y origen identificable.
- Criterio de aceptación: Una recepción aceptada incrementa stock y genera CxP/asiento en el mismo commit; el reintento conserva el resultado.
- Alternativas: Si falla la obligación o contabilidad, revertir recepción.
- API del módulo (base `/api/v1`): `/compras/requisiciones, /compras/ordenes, /compras/recepciones, /compras/cxp`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-18

**Consultar disponibilidad de stock en tiempo real**

- Actor principal: Almacén, Vendedor.
- Requisito de origen: `RF-INV-01`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Elegir almacén o producto; consultar cantidades físicas y reservadas; calcular disponible.
- Postcondición: Consulta consistente con el último commit.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Sede fuera del alcance: impedir exposición de registros.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-19

**Registrar entrada de bienes en inventario**

- Actor principal: Encargado de Almacén.
- Requisito de origen: `RF-INV-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Seleccionar producto y almacén; definir cantidad y motivo; bloquear stock; registrar entrada y movimiento.
- Postcondición: Físico incrementado y movimiento auditado.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Producto/almacén inactivo o cantidad no válida: rechazar.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-20

**Registrar salida de bienes de inventario**

- Actor principal: Encargado de Almacén.
- Requisito de origen: `RF-INV-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Para una orden confirmada, validar reserva; liberar reservado y descontar físico; registrar salida.
- Postcondición: Salida vinculada a remisión; con Nexus acompaña factura en el mismo commit.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Reserva inconsistente o falta de permisos: rollback.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-21

**Realizar ajustes de inventario auditados**

- Actor principal: Encargado de Almacén.
- Requisito de origen: `RF-INV-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Capturar diferencia y motivo de ajuste; bloquear stock; validar que físico no quede bajo reservado; persistir.
- Postcondición: Stock y evidencia de ajuste actualizados.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Un ajuste que consume reservas se rechaza.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-22

**Realizar conteos cíclicos de inventario**

- Actor principal: Encargado de Almacén.
- Requisito de origen: `RF-INV-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Programar conteo de almacén; capturar cantidades físicas; comparar teórico y físico; aplicar diferencias autorizadas.
- Postcondición: Conteo cuadrado/ajustado con movimientos trazables.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Conteo ya ajustado o diferencias inválidas: rechazar.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-23

**Escanear códigos de barras en almacén**

- Actor principal: Almacén, Lector.
- Requisito de origen: `RF-INV-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Capturar código del producto en el formulario; resolver el SKU; incluir la partida en la operación.
- Postcondición: Entrada de datos diseñada; lector HID físico no validado.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Código desconocido: no agregar una partida válida.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Entrada de código como texto; hardware HID no validado.

## UC-24

**Generar alertas de stock bajo y stock obsoleto**

- Actor principal: Sistema, Almacén.
- Requisito de origen: `RF-INV-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Evaluar mínimos u obsolescencia al operar stock; registrar alerta; consultar y atender.
- Postcondición: Alertas consultables; barrido periódico independiente pendiente.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Evitar interpretar una alerta atendida como una nueva entrada de inventario.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Generación ligada a movimientos; no barrido periódico dedicado.

## UC-25

**Generar clasificación y análisis ABC de inventario**

- Actor principal: Almacén, Gerencia.
- Requisito de origen: `RF-INV-06`, `RF-REP-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Seleccionar recálculo ABC; reunir consumo y valor de productos; ordenar y acumular porcentajes; persistir clase.
- Postcondición: Clasificación A/B/C actualizada y consultable.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Sin consumo histórico: aplicar resultado explícito del servicio, sin inventar ventas.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-26

**Generar reporte de rotación de inventario**

- Actor principal: Almacén, Gerencia.
- Requisito de origen: `RF-INV-06`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Control de existencias.
- Flujo específico: Consultar consumo y existencias usados en clasificación; calcular índice de rotación; interpretar junto con periodo de datos.
- Postcondición: Índice de rotación en el análisis; no pronóstico de demanda.
- Criterio de aceptación: Disponible = físico − reservado; una salida nunca debe consumir reservas de otra operación; cada cambio genera movimiento.
- Alternativas: Sin movimientos suficientes: informar valores disponibles y su límite.
- API del módulo (base `/api/v1`): `/inventario/stock, /inventario/movimientos, /inventario/conteos, /inventario/abc`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-27

**Realizar pedido en línea (Portal de clientes)**

- Actor principal: Cliente.
- Requisito de origen: `RF-VEN-01`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Entrar como cliente; cargar contexto propio; elegir almacén y productos; confirmar pedido de canal portal.
- Postcondición: Orden propia confirmada con reserva y crédito; no despacho autorizado.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Cliente solicitado diferente al del principal: 403.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Flujo React de pedidos propios; sin tienda pública ni registro de clientes.

## UC-28

**Gestionar cotizaciones**

- Actor principal: Vendedor.
- Requisito de origen: `RF-VEN-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Elegir cliente y vigencia; agregar partidas y descuentos; calcular y guardar cotización.
- Postcondición: Cotización vigente disponible para convertir a orden.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Vigencia vencida o descuento inválido: rechazar.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-29

**Crear orden de venta**

- Actor principal: Vendedor.
- Requisito de origen: `RF-VEN-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Recibir partidas y clave; calcular precios; bloquear stock/cliente; validar crédito; guardar orden, detalle y reservas.
- Postcondición: Orden CONFIRMADA con físico intacto y reservas activas.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Clave reutilizada con intención distinta, stock o crédito insuficiente: rechazo sin reserva parcial.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-30

**Calcular impuestos, descuentos y comisiones automáticamente**

- Actor principal: Sistema.
- Requisito de origen: `RF-VEN-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Tomar precios de producto/cotización; sumar subtotal; aplicar descuento permitido; calcular IVA y comisión con BigDecimal.
- Postcondición: Totales definitivos calculados por servidor.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Descuento excede importe o escala no permitida: rechazar.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-31

**Validar límite de crédito y gestión de cobranza**

- Actor principal: Vendedor, Contador.
- Requisito de origen: `RF-VEN-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Leer límite, saldo y compromiso; comparar con total solicitado; comprometer crédito al reservar; convertir a saldo al facturar.
- Postcondición: Crédito disponible refleja obligaciones y pedidos confirmados.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Crédito disponible insuficiente: no confirmar venta.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-32

**Generar documentos de venta (orden, remisión, factura)**

- Actor principal: Vendedor.
- Requisito de origen: `RF-VEN-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Seleccionar pedido confirmado; validar permiso/sede; crear remisión; emitir factura y póliza en la misma transacción Nexus.
- Postcondición: Remisión y factura académicas; reintento recupera documentos existentes.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Fallo contable: rollback completo; documentos parciales previos: exigir revisión.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Remisión y factura atómicas por nueva fachada; PDF académico.

## UC-33

**Registrar pago de cliente (cuentas por cobrar)**

- Actor principal: Contador.
- Requisito de origen: `RF-VEN-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Seleccionar factura; capturar importe, método, referencia y clave; validar saldo; registrar pago y póliza.
- Postcondición: Factura y saldo de cliente actualizados; no transferencia bancaria real.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Pago mayor al saldo o clave incompatible: rechazar.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-34

**Consultar historial completo de cliente y crédito disponible**

- Actor principal: Cliente, Vendedor.
- Requisito de origen: `RF-VEN-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Resolver cliente propio desde principal; consultar órdenes, facturas y contexto de saldo/crédito.
- Postcondición: Historial y crédito autorizados sin exponer otras cuentas B2B.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Intentar acceder a otro cliente: impedir consulta o filtrar en servidor.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-35

**Gestionar y rastrear envíos con transportista**

- Actor principal: Cliente, Vendedor, Transportista.
- Requisito de origen: `RF-VEN-06`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Operación comercial.
- Flujo específico: Asociar remisión con transportista; registrar guía; consultar y actualizar estado autorizado.
- Postcondición: Seguimiento local disponible; integración con empresa externa pendiente.
- Criterio de aceptación: Confirmar reserva sin descontar físico; despachar por Nexus genera salida, remisión, factura y asiento una sola vez.
- Alternativas: Guía o transición inválida según servicio: rechazar.
- API del módulo (base `/api/v1`): `/ventas/ordenes, /ventas/cotizaciones, /nexus/despachos, /ventas/pagos, /ventas/envios`.
- Alcance y límites: Registro local de transportista y guía; sin conexión con una empresa externa.

## UC-36

**Gestionar plan de cuentas**

- Actor principal: Contador.
- Requisito de origen: `RF-CON-01`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Definir cuenta, tipo, naturaleza, nivel y padre; validar código y jerarquía; guardar catálogo.
- Postcondición: Cuenta activa utilizable en pólizas.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Código duplicado, padre incompatible o tipo inválido: rechazar.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-37

**Generar asientos contables automáticos desde operaciones**

- Actor principal: Sistema.
- Requisito de origen: `RF-CON-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Resolver documento operativo y periodo; construir líneas; validar cuentas y partida doble; guardar póliza.
- Postcondición: Asiento automático vinculado a DocumentoOrigen.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Cuenta inactiva, periodo cerrado o desbalance: rollback de operación origen.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-38

**Registrar asientos contables manuales**

- Actor principal: Contador.
- Requisito de origen: `RF-CON-01`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Capturar concepto, periodo y líneas; comprobar debe/haber por línea; validar balance total; guardar y auditar.
- Postcondición: Asiento manual trazable con detalles.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Línea sin importe exclusivo o asiento desbalanceado: 422.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-39

**Consultar libro mayor general**

- Actor principal: Contador.
- Requisito de origen: `RF-CON-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Seleccionar cuenta y periodo opcionales; calcular saldo inicial; ordenar movimientos; acumular debe/haber.
- Postcondición: Mayor consultable incluso para cuentas sin movimientos.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Sin movimientos: lista vacía con saldo; permiso corporativo requerido.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-40

**Generar balance de prueba en tiempo real**

- Actor principal: Contador.
- Requisito de origen: `RF-CON-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Agrupar movimientos por cuenta; sumar debe y haber; presentar saldos.
- Postcondición: Balanza calculada desde detalles contables reales.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Datos sin autorización corporativa: rechazar.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-41

**Generar estados financieros (Resultados, Balance, Flujo de Caja)**

- Actor principal: Contador, Gerencia.
- Requisito de origen: `RF-CON-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Agrupar cuentas por tipo; calcular resultados y balance; consultar flujo/conciliación; exportar.
- Postcondición: Estados académicos consultables y exportables.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Cuenta sin movimientos no debe causar error de colección inmutable.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-42

**Realizar conciliación operativa y contable**

- Actor principal: Contador.
- Requisito de origen: `RF-CON-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Consolidar cobros, pagos y bancos; comparar saldo contable con saldo externo opcional; mostrar diferencias.
- Postcondición: Conciliación interna y comparación manual, sin conexión bancaria.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Sin estado externo no afirmar conciliación bancaria externa completa.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Conciliación interna con saldo externo manual; no integración bancaria.

## UC-43

**Gestionar control presupuestario por departamento**

- Actor principal: Contador, Gerencia.
- Requisito de origen: `RF-CON-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Elegir departamento y periodo; asignar monto; comprometer con aprobación; ejercer con recepción.
- Postcondición: Presupuesto diferencia asignado, comprometido y ejercido.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Compromisos/ejercicio que exceden disponible: rechazar.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-44

**Auditar trazabilidad de documento fuente a asiento contable**

- Actor principal: Contador.
- Requisito de origen: `RF-CON-05`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Abrir póliza; seguir DocumentoOrigen hasta tipo e identidad operativa; revisar auditoría.
- Postcondición: Rastro entre operación y contabilidad consultable.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: Referencia inexistente debe ser detectada por servicios; no asumir FK polimórfica.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-45

**Generar reportes fiscales (SAT, IVA y retenciones)**

- Actor principal: Contador, SAT.
- Requisito de origen: `RF-CON-06`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Finanzas.
- Flujo específico: Elegir año/mes; consolidar IVA y retenciones; consultar y exportar resumen.
- Postcondición: Archivo de apoyo fiscal, sin CFDI ni envío SAT.
- Criterio de aceptación: Toda póliza tiene debe = haber; las cuentas inactivas y periodos cerrados rechazan registro; el origen es trazable.
- Alternativas: No tratar exportación académica como declaración enviada.
- API del módulo (base `/api/v1`): `/contabilidad/cuentas, /contabilidad/asientos, /contabilidad/presupuestos, /reportes/*`.
- Alcance y límites: Resumen y PDF/CSV académicos; no timbrado ni envío SAT.

## UC-46

**Gestionar historial de empleados (contrato, puesto, salario)**

- Actor principal: Gerente de RRHH.
- Requisito de origen: `RF-RHH-01`, `RF-MAE-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Personas.
- Flujo específico: Crear expediente; asignar sede/departamento; registrar puesto, contrato y salario por vigencia; conservar historial.
- Postcondición: Expediente e historial disponibles; sin gestión documental adjunta.
- Criterio de aceptación: Periodos y vacaciones superpuestos se rechazan; confirmar nómina genera obligación y pagar conserva una única transacción.
- Alternativas: Vigencias salariales incompatibles: rechazar.
- API del módulo (base `/api/v1`): `/rrhh/empleados, /rrhh/asistencias, /rrhh/vacaciones, /rrhh/nominas`.
- Alcance y límites: Expediente e historial por vigencia; sin documentos adjuntos de contratos.

## UC-47

**Registrar y controlar asistencia**

- Actor principal: Empleado, RRHH.
- Requisito de origen: `RF-RHH-02`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Personas.
- Flujo específico: RRHH selecciona empleado y fecha; registra incidencia/horario; consulta periodo.
- Postcondición: Asistencia persistida; autoservicio independiente de empleado es evolución.
- Criterio de aceptación: Periodos y vacaciones superpuestos se rechazan; confirmar nómina genera obligación y pagar conserva una única transacción.
- Alternativas: Duplicado o alcance de empleado/sede incorrecto: rechazar.
- API del módulo (base `/api/v1`): `/rrhh/empleados, /rrhh/asistencias, /rrhh/vacaciones, /rrhh/nominas`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-48

**Gestionar solicitudes y saldo de vacaciones**

- Actor principal: Empleado, RRHH.
- Requisito de origen: `RF-RHH-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Personas.
- Flujo específico: Elegir empleado y rango; calcular días; comprobar superposición; aprobar o rechazar con saldo.
- Postcondición: Solicitud y saldo actualizados; autoservicio independiente es evolución.
- Criterio de aceptación: Periodos y vacaciones superpuestos se rechazan; confirmar nómina genera obligación y pagar conserva una única transacción.
- Alternativas: Cruce con solicitud activa o saldo insuficiente: rechazar.
- API del módulo (base `/api/v1`): `/rrhh/empleados, /rrhh/asistencias, /rrhh/vacaciones, /rrhh/nominas`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-49

**Calcular y procesar nómina automática**

- Actor principal: RRHH, Contador.
- Requisito de origen: `RF-RHH-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Personas.
- Flujo específico: Bloquear generación; validar periodo no superpuesto; calcular borrador con historiales/asistencia; confirmar obligación; pagar en transacción única.
- Postcondición: Nómina y pagos íntegros; sin dispersión bancaria ni cálculo fiscal certificado.
- Criterio de aceptación: Periodos y vacaciones superpuestos se rechazan; confirmar nómina genera obligación y pagar conserva una única transacción.
- Alternativas: Pago repetido compatible recupera resultado; fallo contable revierte pago y estado.
- API del módulo (base `/api/v1`): `/rrhh/empleados, /rrhh/asistencias, /rrhh/vacaciones, /rrhh/nominas`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-50

**Generar reportes de costos de personal por departamento**

- Actor principal: RRHH, Gerencia.
- Requisito de origen: `RF-RHH-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Personas.
- Flujo específico: Tomar detalles de nóminas y departamentos; sumar percepciones/deducciones/costo; presentar consolidación.
- Postcondición: Datos de costo disponibles; proyección dedicada por departamento pendiente.
- Criterio de aceptación: Periodos y vacaciones superpuestos se rechazan; confirmar nómina genera obligación y pagar conserva una única transacción.
- Alternativas: Sin nóminas no inventar costo ejecutado.
- API del módulo (base `/api/v1`): `/rrhh/empleados, /rrhh/asistencias, /rrhh/vacaciones, /rrhh/nominas`.
- Alcance y límites: Costos derivados de nómina; proyección dedicada por departamento pendiente.

## UC-51

**Visualizar dashboards ejecutivos en tiempo real**

- Actor principal: Gerencia.
- Requisito de origen: `RF-REP-01`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Inteligencia operativa.
- Flujo específico: Cargar KPI desde operaciones; respetar sede; mostrar ventas, compras, inventario y obligaciones.
- Postcondición: Tablero conectado con datos locales.
- Criterio de aceptación: Los totales se calculan desde datos operativos persistidos respetando sede; descargar produce un archivo legible.
- Alternativas: Error de consulta se muestra con estado de error, sin reemplazarlo por éxito falso.
- API del módulo (base `/api/v1`): `/reportes/dashboard, /reportes/operativo, /reportes/rentabilidad`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-52

**Generar reportes parametrizables**

- Actor principal: Gerencia, Compras.
- Requisito de origen: `RF-REP-02`, `RF-REP-04`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Inteligencia operativa.
- Flujo específico: Elegir reporte y filtros soportados; ejecutar lectura autorizada; descargar PDF/CSV.
- Postcondición: Reportes específicos parametrizables; diseñador de reportes pendiente.
- Criterio de aceptación: Los totales se calculan desde datos operativos persistidos respetando sede; descargar produce un archivo legible.
- Alternativas: Filtros no disponibles no equivalen a diseñador libre.
- API del módulo (base `/api/v1`): `/reportes/dashboard, /reportes/operativo, /reportes/rentabilidad`.
- Alcance y límites: Filtros específicos y exportaciones existentes; sin diseñador libre de reportes.

## UC-53

**Consultar rentabilidad por cliente**

- Actor principal: Gerencia, Vendedor.
- Requisito de origen: `RF-REP-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Inteligencia operativa.
- Flujo específico: Agrupar ventas y costos por cliente; calcular utilidad y margen; ordenar resultados.
- Postcondición: Rentabilidad de operaciones registradas, sin estimaciones decorativas.
- Criterio de aceptación: Los totales se calculan desde datos operativos persistidos respetando sede; descargar produce un archivo legible.
- Alternativas: UUID binario JDBC se convierte por adaptador portable.
- API del módulo (base `/api/v1`): `/reportes/dashboard, /reportes/operativo, /reportes/rentabilidad`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## UC-54

**Consultar reporte de margen operativo**

- Actor principal: Gerencia, Contador.
- Requisito de origen: `RF-REP-03`.
- Precondición: sesión válida y permiso del módulo; para cambios, datos maestros activos.
- Disparador: el actor selecciona la operación en Inteligencia operativa.
- Flujo específico: Consolidar ingresos y egresos del periodo; calcular utilidad neta y márgenes; revisar estado de resultados.
- Postcondición: Indicadores basados en asientos; no previsión financiera.
- Criterio de aceptación: Los totales se calculan desde datos operativos persistidos respetando sede; descargar produce un archivo legible.
- Alternativas: Sin ingresos, evitar división por cero y conservar límites del reporte.
- API del módulo (base `/api/v1`): `/reportes/dashboard, /reportes/operativo, /reportes/rentabilidad`.
- Alcance y límites: Comportamiento disponible en los servicios y pantallas del módulo; ver pruebas para los escenarios efectivamente ejecutados.

## Escenario arquitectónico NX-01: despacho coordinado

Precondición: orden CONFIRMADA con reservas activas, cuentas contables y periodo abierto; permisos REMISION:CREATE y FACTURA:CREATE. El actor selecciona **Despachar y facturar** en Flujo comercial. La fachada bloquea la orden, comprueba la sede, crea la remisión y la factura dentro de una sola transacción. El resultado contiene ambos documentos. Si ya existen ambos, devuelve el mismo resultado con `recuperado=true`. Si solo existe uno, rechaza para revisión. Si falla la contabilidad, revierte también stock, reserva y documentos. La identidad de la orden determina la idempotencia del efecto; cambiar la guía en un reintento no modifica documentos ya emitidos.

Diagramas: `procesos/04-despacho-atomico.puml`, `clases/09-orquestacion-nexus.puml`, `estados/01-orden-venta.puml`. Código: `FlujoComercialService`. Pruebas: `NexusFlowIntegrationTest`.
