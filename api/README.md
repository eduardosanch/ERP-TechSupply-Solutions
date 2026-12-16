# API de TechSupply Nexus

Contrato completo: [openapi.json](openapi.json), generado desde la aplicación Java. Con el backend activo: [Swagger](http://127.0.0.1:8082/swagger-ui/index.html) y [OpenAPI vivo](http://127.0.0.1:8082/v3/api-docs).

Base: `http://127.0.0.1:8082/api/v1`. Los importes del contrato Java se expresan en pesos decimales, no centavos. Los identificadores son UUID. El frontend usa `/api/v1` a través del proxy Vite.

## Sesión

`POST /auth/login`:

```json
{"username":"admin","password":"Nexus2026!"}
```

La respuesta contiene `accessToken`, `tokenType`, `expiresIn` y `user`. En solicitudes posteriores: `Authorization: Bearer <accessToken>`. La demo no proporciona revocación anticipada de un JWT individual; cerrar sesión borra el token del navegador y su validez temporal termina por expiración.

## Contexto del formulario comercial

`GET /nexus/contexto-comercial`: clientes autorizados con saldo y crédito, productos activos con precio y almacenes permitidos. Un principal B2B recibe únicamente el cliente asociado a su cuenta. La proyección no permite administrar esos datos.

## Crear un pedido

Obtener IDs reales desde el contexto; reemplazar los UUID de este ejemplo:

```json
{
  "clienteId":"11111111-1111-1111-1111-111111111111",
  "almacenId":"22222222-2222-2222-2222-222222222222",
  "canal":"OFICINA_COMERCIAL",
  "condicionPago":"CREDITO",
  "descuentoTotal":0,
  "idempotencyKey":"demo-pedido-001",
  "detalles":[{"productoId":"33333333-3333-3333-3333-333333333333","cantidad":2}]
}
```

Enviar a `POST /ventas/ordenes`. El servidor calcula precios e IVA y reserva stock/crédito. Mantener la misma clave y cuerpo para reintentar; una intención diferente debe usar una clave nueva.

## Despachar y facturar

`POST /nexus/despachos`:

```json
{
  "ordenVentaId":"44444444-4444-4444-4444-444444444444",
  "transportista":"Logística local Nexus",
  "numeroGuia":"DEMO-001"
}
```

Respuesta: `remision`, `factura`, `recuperado`. El despacho nuevo y la factura comparten una transacción. Al repetir la operación sobre la misma orden devuelve los documentos existentes con `recuperado=true`. El reintento no cambia los datos de transporte registrados. Los endpoints operativos individuales siguen disponibles como interfaces de bajo nivel; el frontend dirige la entrega a la operación compuesta.

## Grupos de rutas

| Grupo | Recursos |
|---|---|
| Seguridad | `/auth`, `/usuarios`, `/roles`, `/permisos`, `/bitacora` |
| Maestra | `/productos`, `/categorias`, `/proveedores`, `/clientes`, `/sedes`, `/departamentos`, `/almacenes`, `/rutas` |
| Compras | `/compras/requisiciones`, `/compras/ordenes`, `/compras/recepciones`, `/compras/cxp` |
| Inventario | `/inventario/stock`, `/inventario/movimientos`, `/inventario/conteos`, `/inventario/alertas`, `/inventario/abc` |
| Ventas | `/ventas/cotizaciones`, `/ventas/ordenes`, `/ventas/remisiones`, `/ventas/facturas`, `/ventas/pagos`, `/ventas/envios` |
| Finanzas | `/contabilidad/cuentas`, `/contabilidad/periodos`, `/contabilidad/presupuestos`, `/contabilidad/asientos`, `/contabilidad/balanza`, `/contabilidad/pagos-proveedor` |
| Personas | `/rrhh/empleados`, `/rrhh/asistencias`, `/rrhh/vacaciones`, `/rrhh/nominas` |
| Reportes | `/reportes/dashboard`, `/reportes/operativo`, `/reportes/rentabilidad`, `/reportes/libro-mayor`, `/reportes/balance-general`, `/reportes/estado-resultados`, `/reportes/conciliacion-bancaria`, `/reportes/fiscal`, `/reportes/pdf/*`, `/reportes/csv/*` |

Las listas paginadas devuelven `content`, `page`, `size`, `totalElements`, `totalPages`; tamaño máximo 100. Parámetros concretos, campos y permisos se consultan en OpenAPI y los servicios. Los UUID del ejemplo son marcadores y no pertenecen al fixture real.

## Errores

400: contrato inválido; 401: sesión ausente o no válida; 403: permiso/alcance insuficiente; 404: recurso inexistente; 422: regla de negocio rechazada. Un fallo interno o de almacenamiento no se considera operación confirmada. Conservar el resultado y la clave idempotente en integraciones para poder reintentar de forma segura.
