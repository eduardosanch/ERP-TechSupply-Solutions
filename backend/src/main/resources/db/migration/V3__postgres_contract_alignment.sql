-- Tipos de documento usados por los servicios y los datos de demostración.
ALTER TABLE documento_origen DROP CONSTRAINT documento_origen_tipo_documento_check;
ALTER TABLE documento_origen ADD CONSTRAINT documento_origen_tipo_documento_check
 CHECK (tipo_documento IN ('RECEPCION_COMPRA','RECEPCION_BIENES','DEVOLUCION_PROVEEDOR',
 'FACTURA_VENTA','AJUSTE_INVENTARIO','NOMINA','MANUAL','PAGO_CLIENTE','PAGO_PROVEEDOR','PAGO_NOMINA','APERTURA_LOCAL'));
ALTER TABLE requisicion_compra ADD COLUMN justificacion VARCHAR(255);
