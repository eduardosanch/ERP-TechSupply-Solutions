-- ============================================================================
-- Sistema ERP Integral — TechSupply Solutions
-- Migración Flyway V1: Esquema Normalizado (3FN) en PostgreSQL 14+ (Supabase)
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================================
-- 1. ESTRUCTURA ORGANIZACIONAL Y CATÁLOGOS MAESTROS (M2)
-- ============================================================================

CREATE TABLE sede (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre      VARCHAR(120) NOT NULL UNIQUE,
    tipo        VARCHAR(40)  NOT NULL CHECK (tipo IN ('ADMINISTRATIVA', 'ALMACEN', 'COMERCIAL')),
    direccion   TEXT         NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE departamento (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sede_id     UUID         NOT NULL REFERENCES sede(id),
    nombre      VARCHAR(100) NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (sede_id, nombre),
    UNIQUE (id, sede_id)
);

CREATE TABLE almacen (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sede_id     UUID         NOT NULL REFERENCES sede(id),
    codigo      VARCHAR(30)  NOT NULL UNIQUE,
    nombre      VARCHAR(120) NOT NULL,
    direccion   TEXT         NOT NULL,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE ruta_entrega (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    almacen_id          UUID         NOT NULL REFERENCES almacen(id),
    nombre              VARCHAR(120) NOT NULL,
    zona                VARCHAR(100) NOT NULL,
    tiempo_estimado_hrs INTEGER      NOT NULL CHECK (tiempo_estimado_hrs > 0),
    activa              BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE categoria_producto (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre              VARCHAR(100) NOT NULL,
    nivel               INTEGER      NOT NULL CHECK (nivel BETWEEN 1 AND 5),
    categoria_padre_id  UUID         REFERENCES categoria_producto(id),
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    UNIQUE (nombre, categoria_padre_id),
    CHECK (categoria_padre_id IS NULL OR categoria_padre_id <> id)
);

CREATE TABLE proveedor (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rfc                     VARCHAR(13)  NOT NULL UNIQUE,
    razon_social            VARCHAR(180) NOT NULL,
    contacto                VARCHAR(120),
    telefono                VARCHAR(30),
    email                   VARCHAR(150),
    calificacion            NUMERIC(3,2) NOT NULL DEFAULT 5.00 CHECK (calificacion BETWEEN 0 AND 5),
    tiempo_entrega_prom_dias INTEGER     NOT NULL DEFAULT 3 CHECK (tiempo_entrega_prom_dias >= 0),
    activo                  BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en               TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE producto (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    categoria_id        UUID           NOT NULL REFERENCES categoria_producto(id),
    proveedor_id        UUID           NOT NULL REFERENCES proveedor(id),
    sku                 VARCHAR(60)    NOT NULL UNIQUE,
    codigo_barras       VARCHAR(80)    UNIQUE,
    nombre              VARCHAR(180)   NOT NULL,
    precio_compra_base  NUMERIC(14,2)  NOT NULL CHECK (precio_compra_base >= 0),
    precio_venta        NUMERIC(14,2)  NOT NULL CHECK (precio_venta >= 0),
    stock_minimo        INTEGER        NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0),
    dias_obsolescencia  INTEGER        NOT NULL DEFAULT 180 CHECK (dias_obsolescencia > 0),
    activo              BOOLEAN        NOT NULL DEFAULT TRUE,
    creado_en           TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE cliente (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rfc                     VARCHAR(13)   NOT NULL UNIQUE,
    razon_social            VARCHAR(180)  NOT NULL,
    email                   VARCHAR(150)  NOT NULL,
    direccion_entrega       TEXT          NOT NULL,
    limite_credito          NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (limite_credito >= 0),
    saldo_actual            NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (saldo_actual >= 0),
    credito_comprometido    NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (credito_comprometido >= 0),
    dias_credito            INTEGER       NOT NULL DEFAULT 0 CHECK (dias_credito >= 0),
    activo                  BOOLEAN       NOT NULL DEFAULT TRUE,
    creado_en               TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 2. RECURSOS HUMANOS (BASE) Y SEGURIDAD / AUDITORÍA (M7, M1)
-- ============================================================================

CREATE TABLE empleado (
    id                          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    numero_empleado             VARCHAR(30)  NOT NULL UNIQUE,
    nombre_completo             VARCHAR(160) NOT NULL,
    sede_id                     UUID         NOT NULL REFERENCES sede(id),
    departamento_id             UUID         NOT NULL REFERENCES departamento(id),
    fecha_ingreso               DATE         NOT NULL,
    dias_vacaciones_disponibles INTEGER      NOT NULL DEFAULT 12 CHECK (dias_vacaciones_disponibles >= 0),
    activo                      BOOLEAN      NOT NULL DEFAULT TRUE,
    FOREIGN KEY (departamento_id, sede_id) REFERENCES departamento(id, sede_id)
);

CREATE TABLE usuario (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username        VARCHAR(60)  NOT NULL UNIQUE,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    empleado_id     UUID         UNIQUE REFERENCES empleado(id),
    cliente_id      UUID         REFERENCES cliente(id),
    sede_id         UUID         REFERENCES sede(id),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    ultimo_acceso   TIMESTAMPTZ,
    creado_en       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CHECK (NOT (empleado_id IS NOT NULL AND cliente_id IS NOT NULL))
);

CREATE TABLE rol (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre      VARCHAR(40)  NOT NULL UNIQUE,
    descripcion VARCHAR(200),
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE permiso (
    id      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    modulo  VARCHAR(50) NOT NULL,
    recurso VARCHAR(60) NOT NULL,
    accion  VARCHAR(30) NOT NULL CHECK (accion IN ('READ', 'CREATE', 'UPDATE', 'DELETE', 'APPROVE', 'EXPORT')),
    UNIQUE (modulo, recurso, accion)
);

CREATE TABLE usuario_rol (
    usuario_id  UUID NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    rol_id      UUID NOT NULL REFERENCES rol(id) ON DELETE CASCADE,
    PRIMARY KEY (usuario_id, rol_id)
);

CREATE TABLE rol_permiso (
    rol_id      UUID NOT NULL REFERENCES rol(id) ON DELETE CASCADE,
    permiso_id  UUID NOT NULL REFERENCES permiso(id) ON DELETE CASCADE,
    PRIMARY KEY (rol_id, permiso_id)
);

-- Tabla inmutable (append-only para el rol de aplicación)
CREATE TABLE bitacora_auditoria (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id      UUID         REFERENCES usuario(id),
    entidad         VARCHAR(80)  NOT NULL,
    entidad_id      UUID,
    accion          VARCHAR(40)  NOT NULL,
    valor_anterior  JSONB,
    valor_nuevo     JSONB,
    ip_origen       VARCHAR(45),
    fecha_hora      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 3. COMPONENTES TRANSVERSALES: NOTIFICACIONES, OUTBOX Y SHEDLOCK
-- ============================================================================

CREATE TABLE notificacion (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_destinatario_id UUID         NOT NULL REFERENCES usuario(id),
    titulo                  VARCHAR(150) NOT NULL,
    mensaje                 TEXT         NOT NULL,
    severidad               VARCHAR(20)  NOT NULL CHECK (severidad IN ('INFO', 'WARNING', 'CRITICAL')),
    referencia_url          VARCHAR(255),
    leida                   BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_creacion          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    clave_evento VARCHAR(140) UNIQUE
);

CREATE TABLE tarea_persistente (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clave_evento        VARCHAR(140) NOT NULL UNIQUE,
    tipo_tarea          VARCHAR(60)  NOT NULL,
    payload             JSONB        NOT NULL,
    estado              VARCHAR(30)  NOT NULL DEFAULT 'PENDIENTE'
                        CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'COMPLETADA', 'FALLIDA')),
    intentos            INTEGER      NOT NULL DEFAULT 0 CHECK (intentos >= 0),
    max_intentos        INTEGER      NOT NULL DEFAULT 5 CHECK (max_intentos > 0),
    proxima_ejecucion   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    lease_hasta         TIMESTAMPTZ,
    ultimo_error        TEXT,
    creado_en           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    actualizado_en      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    lease_token UUID,
    CHECK (intentos <= max_intentos),
    CHECK ((estado = 'EN_PROCESO' AND lease_hasta IS NOT NULL AND lease_token IS NOT NULL) OR
           (estado <> 'EN_PROCESO' AND lease_hasta IS NULL AND lease_token IS NULL))
);

CREATE TABLE shedlock (
    name       VARCHAR(64)  PRIMARY KEY,
    lock_until TIMESTAMPTZ  NOT NULL,
    locked_at  TIMESTAMPTZ  NOT NULL,
    locked_by  VARCHAR(255) NOT NULL
);

-- ============================================================================
-- 4. CONTABILIDAD BASE Y PRESUPUESTOS (M6)
-- ============================================================================

CREATE TABLE documento_origen (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tipo_documento  VARCHAR(40) NOT NULL CHECK (tipo_documento IN (
                        'RECEPCION_COMPRA', 'DEVOLUCION_PROVEEDOR', 'FACTURA_VENTA',
                        'AJUSTE_INVENTARIO', 'NOMINA', 'MANUAL',
                        'PAGO_CLIENTE', 'PAGO_PROVEEDOR', 'PAGO_NOMINA'
                    )),
    documento_id    UUID        NOT NULL,
    folio_externo   VARCHAR(60) NOT NULL,
    fecha_evento    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (tipo_documento, documento_id)
);

CREATE TABLE periodo_contable (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    anio        INTEGER     NOT NULL CHECK (anio >= 2020),
    mes         INTEGER     NOT NULL CHECK (mes BETWEEN 1 AND 12),
    estado      VARCHAR(20) NOT NULL DEFAULT 'ABIERTO' CHECK (estado IN ('ABIERTO', 'CERRADO')),
    UNIQUE (anio, mes)
);

CREATE TABLE cuenta_contable (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo          VARCHAR(30)   NOT NULL UNIQUE,
    nombre          VARCHAR(140)  NOT NULL,
    tipo            VARCHAR(30)   NOT NULL CHECK (tipo IN ('ACTIVO', 'PASIVO', 'CAPITAL', 'INGRESO', 'EGRESO')),
    naturaleza      VARCHAR(20)   NOT NULL CHECK (naturaleza IN ('DEUDORA', 'ACREEDORA')),
    nivel           INTEGER       NOT NULL CHECK (nivel BETWEEN 1 AND 5),
    cuenta_padre_id UUID          REFERENCES cuenta_contable(id),
    activo          BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE presupuesto_departamento (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    departamento_id     UUID          NOT NULL REFERENCES departamento(id),
    anio                INTEGER       NOT NULL CHECK (anio >= 2020),
    mes                 INTEGER       NOT NULL CHECK (mes BETWEEN 1 AND 12),
    monto_asignado      NUMERIC(14,2) NOT NULL CHECK (monto_asignado >= 0),
    monto_comprometido  NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (monto_comprometido >= 0),
    monto_ejercido      NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (monto_ejercido >= 0),
    UNIQUE (departamento_id, anio, mes),
    CHECK (monto_comprometido + monto_ejercido <= monto_asignado)
);

-- ============================================================================
-- 5. GESTIÓN DE COMPRAS (M3)
-- ============================================================================

CREATE TABLE requisicion_compra (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio           VARCHAR(40)  NOT NULL UNIQUE,
    departamento_id UUID         NOT NULL REFERENCES departamento(id),
    solicitante_id  UUID         REFERENCES usuario(id),
    origen          VARCHAR(20)  NOT NULL CHECK (origen IN ('MANUAL', 'AUTOMATICA')),
    estado          VARCHAR(30)  NOT NULL DEFAULT 'PENDIENTE'
                    CHECK (estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA', 'CONVERTIDA')),
    motivo_rechazo  TEXT,
    fecha           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    almacen_id UUID REFERENCES almacen(id),
    CHECK (origen <> 'AUTOMATICA' OR almacen_id IS NOT NULL)
);

CREATE TABLE detalle_requisicion (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requisicion_id      UUID    NOT NULL REFERENCES requisicion_compra(id) ON DELETE CASCADE,
    producto_id         UUID    NOT NULL REFERENCES producto(id),
    cantidad_solicitada INTEGER NOT NULL CHECK (cantidad_solicitada > 0),
    UNIQUE (requisicion_id, producto_id)
);

CREATE TABLE orden_compra (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio                   VARCHAR(40)   NOT NULL UNIQUE,
    requisicion_id          UUID          REFERENCES requisicion_compra(id),
    proveedor_id            UUID          NOT NULL REFERENCES proveedor(id),
    comprador_id            UUID          NOT NULL REFERENCES usuario(id),
    fecha_emision           TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    fecha_entrega_esperada  DATE          NOT NULL,
    total                   NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    estado                  VARCHAR(30)   NOT NULL DEFAULT 'EMITIDA'
                            CHECK (estado IN ('EMITIDA', 'PARCIALMENTE_RECIBIDA', 'RECIBIDA', 'CANCELADA'))
);

CREATE TABLE detalle_orden_compra (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    orden_compra_id UUID          NOT NULL REFERENCES orden_compra(id) ON DELETE CASCADE,
    producto_id     UUID          NOT NULL REFERENCES producto(id),
    cantidad        INTEGER       NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(14,2) NOT NULL CHECK (precio_unitario >= 0),
    subtotal        NUMERIC(14,2) NOT NULL CHECK (subtotal >= 0),
    UNIQUE (orden_compra_id, producto_id)
);

CREATE TABLE historial_precio_proveedor (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    proveedor_id    UUID          NOT NULL REFERENCES proveedor(id),
    producto_id     UUID          NOT NULL REFERENCES producto(id),
    precio          NUMERIC(14,2) NOT NULL CHECK (precio >= 0),
    fecha_vigencia  DATE          NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE recepcion_bienes (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio           VARCHAR(40)  NOT NULL UNIQUE,
    orden_compra_id UUID         NOT NULL REFERENCES orden_compra(id),
    almacen_id      UUID         NOT NULL REFERENCES almacen(id),
    usuario_id      UUID         NOT NULL REFERENCES usuario(id),
    idempotency_key VARCHAR(100) NOT NULL UNIQUE,
    estado_calidad  VARCHAR(30)  NOT NULL CHECK (estado_calidad IN ('ACEPTADA', 'PARCIAL', 'RECHAZADA_MUELLE')),
    observaciones   TEXT,
    fecha_recepcion TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    request_hash CHAR(64) NOT NULL CHECK (request_hash ~ '^[0-9a-f]{64}$')
);

CREATE TABLE detalle_recepcion (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recepcion_id            UUID          NOT NULL REFERENCES recepcion_bienes(id) ON DELETE CASCADE,
    detalle_orden_compra_id UUID          NOT NULL REFERENCES detalle_orden_compra(id),
    cantidad_recibida       INTEGER       NOT NULL CHECK (cantidad_recibida >= 0),
    cantidad_aceptada       INTEGER       NOT NULL CHECK (cantidad_aceptada >= 0),
    cantidad_rechazada      INTEGER       NOT NULL CHECK (cantidad_rechazada >= 0),
    precio_verificado       NUMERIC(14,2) NOT NULL CHECK (precio_verificado >= 0),
    estado_calidad          VARCHAR(30)   NOT NULL,
    CHECK (cantidad_recibida > 0 AND cantidad_recibida = cantidad_aceptada + cantidad_rechazada),
    CHECK (estado_calidad IN ('ACEPTADA', 'PARCIAL', 'RECHAZADA_MUELLE')),
    CHECK ((estado_calidad = 'ACEPTADA' AND cantidad_rechazada = 0) OR
           (estado_calidad = 'PARCIAL' AND cantidad_aceptada > 0 AND cantidad_rechazada > 0) OR
           (estado_calidad = 'RECHAZADA_MUELLE' AND cantidad_aceptada = 0)),
    UNIQUE (recepcion_id, detalle_orden_compra_id)
);

CREATE TABLE devolucion_proveedor (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio           VARCHAR(40)   NOT NULL UNIQUE,
    recepcion_id    UUID          NOT NULL REFERENCES recepcion_bienes(id),
    usuario_id      UUID          NOT NULL REFERENCES usuario(id),
    motivo          TEXT          NOT NULL,
    monto_total     NUMERIC(14,2) NOT NULL CHECK (monto_total >= 0),
    fecha           TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE detalle_devolucion (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    devolucion_id           UUID          NOT NULL REFERENCES devolucion_proveedor(id) ON DELETE CASCADE,
    detalle_recepcion_id    UUID          NOT NULL REFERENCES detalle_recepcion(id),
    cantidad                INTEGER       NOT NULL CHECK (cantidad > 0),
    monto                   NUMERIC(14,2) NOT NULL CHECK (monto >= 0),
    UNIQUE (devolucion_id, detalle_recepcion_id)
);

CREATE TABLE cuenta_por_pagar (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recepcion_id        UUID          NOT NULL UNIQUE REFERENCES recepcion_bienes(id),
    proveedor_id        UUID          NOT NULL REFERENCES proveedor(id),
    monto               NUMERIC(14,2) NOT NULL CHECK (monto >= 0),
    saldo_pendiente     NUMERIC(14,2) NOT NULL CHECK (saldo_pendiente >= 0),
    fecha_vencimiento   DATE          NOT NULL,
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE'
                        CHECK (estado IN ('PENDIENTE', 'PARCIAL', 'PAGADA')),
    CHECK (saldo_pendiente <= monto)
);

-- ============================================================================
-- 6. GESTIÓN DE INVENTARIO (M4)
-- ============================================================================

CREATE TABLE stock_almacen (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    producto_id             UUID        NOT NULL REFERENCES producto(id),
    almacen_id              UUID        NOT NULL REFERENCES almacen(id),
    cantidad_fisica         INTEGER     NOT NULL DEFAULT 0 CHECK (cantidad_fisica >= 0),
    cantidad_reservada      INTEGER     NOT NULL DEFAULT 0 CHECK (cantidad_reservada >= 0),
    ultima_actualizacion    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (producto_id, almacen_id),
    CHECK (cantidad_reservada <= cantidad_fisica)
);

CREATE TABLE movimiento_inventario (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    stock_almacen_id    UUID        NOT NULL REFERENCES stock_almacen(id),
    tipo                VARCHAR(30) NOT NULL CHECK (tipo IN ('ENTRADA', 'SALIDA', 'AJUSTE', 'SALIDA_DEVOLUCION')),
    cantidad            INTEGER     NOT NULL CHECK (cantidad <> 0),
    motivo              TEXT        NOT NULL,
    documento_origen_id UUID        REFERENCES documento_origen(id),
    usuario_id          UUID        NOT NULL REFERENCES usuario(id),
    fecha_movimiento    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE conteo_ciclico (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    almacen_id          UUID        NOT NULL REFERENCES almacen(id),
    usuario_id          UUID        NOT NULL REFERENCES usuario(id),
    fecha_programada    DATE        NOT NULL,
    estado              VARCHAR(25) NOT NULL DEFAULT 'EN_PROCESO'
                        CHECK (estado IN ('EN_PROCESO', 'CUADRADO', 'AJUSTADO')),
    creado_en           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE detalle_conteo (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conteo_id       UUID    NOT NULL REFERENCES conteo_ciclico(id) ON DELETE CASCADE,
    producto_id     UUID    NOT NULL REFERENCES producto(id),
    stock_teorico   INTEGER NOT NULL,
    stock_fisico    INTEGER NOT NULL CHECK (stock_fisico >= 0),
    diferencia      INTEGER NOT NULL,
    UNIQUE (conteo_id, producto_id),
    CHECK (stock_teorico >= 0 AND diferencia = stock_fisico - stock_teorico)
);

CREATE TABLE alerta_stock (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    producto_id         UUID        NOT NULL REFERENCES producto(id),
    almacen_id          UUID        NOT NULL REFERENCES almacen(id),
    tipo_alerta         VARCHAR(30) NOT NULL CHECK (tipo_alerta IN ('STOCK_BAJO', 'OBSOLESCENCIA')),
    fecha_generacion    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    atendida            BOOLEAN     NOT NULL DEFAULT FALSE
);

CREATE TABLE clasificacion_abc (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    producto_id             UUID          NOT NULL UNIQUE REFERENCES producto(id),
    categoria_abc           CHAR(1)       NOT NULL CHECK (categoria_abc IN ('A', 'B', 'C')),
    valor_consumo_anual     NUMERIC(14,2) NOT NULL CHECK (valor_consumo_anual >= 0),
    indice_rotacion         NUMERIC(8,2)  NOT NULL CHECK (indice_rotacion >= 0),
    actualizado_en          TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 7. GESTIÓN DE VENTAS Y PORTAL DE CLIENTES (M5)
-- ============================================================================

CREATE TABLE cotizacion (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio       VARCHAR(40)   NOT NULL UNIQUE,
    cliente_id  UUID          NOT NULL REFERENCES cliente(id),
    vendedor_id UUID          NOT NULL REFERENCES usuario(id),
    fecha       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    vigencia    DATE          NOT NULL,
    total       NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    estado      VARCHAR(25)   NOT NULL DEFAULT 'VIGENTE'
                CHECK (estado IN ('VIGENTE', 'CONVERTIDA', 'VENCIDA', 'CANCELADA'))
);

CREATE TABLE detalle_cotizacion (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cotizacion_id   UUID          NOT NULL REFERENCES cotizacion(id) ON DELETE CASCADE,
    producto_id     UUID          NOT NULL REFERENCES producto(id),
    cantidad        INTEGER       NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(14,2) NOT NULL CHECK (precio_unitario >= 0),
    descuento       NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (descuento >= 0),
    UNIQUE (cotizacion_id, producto_id)
);

CREATE TABLE orden_venta (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio               VARCHAR(40)   NOT NULL UNIQUE,
    cotizacion_id       UUID          REFERENCES cotizacion(id),
    cliente_id          UUID          NOT NULL REFERENCES cliente(id),
    almacen_id          UUID          NOT NULL REFERENCES almacen(id),
    vendedor_id         UUID          REFERENCES usuario(id),
    canal               VARCHAR(20)   NOT NULL CHECK (canal IN ('PORTAL_WEB', 'OFICINA_COMERCIAL')),
    idempotency_key     VARCHAR(100)  NOT NULL UNIQUE,
    fecha               TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    subtotal            NUMERIC(14,2) NOT NULL CHECK (subtotal >= 0),
    impuestos_iva       NUMERIC(14,2) NOT NULL CHECK (impuestos_iva >= 0),
    descuento_total     NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (descuento_total >= 0),
    comision_vendedor   NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (comision_vendedor >= 0),
    total               NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    estado              VARCHAR(30)   NOT NULL DEFAULT 'CONFIRMADA'
                        CHECK (estado IN ('CONFIRMADA', 'DESPACHADA', 'CANCELADA')),
    request_hash CHAR(64) NOT NULL CHECK (request_hash ~ '^[0-9a-f]{64}$'),
    condicion_pago VARCHAR(10) NOT NULL CHECK (condicion_pago IN ('CONTADO', 'CREDITO')),
    CHECK (descuento_total <= subtotal AND total = subtotal - descuento_total + impuestos_iva)
);

CREATE TABLE detalle_orden_venta (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    orden_venta_id  UUID          NOT NULL REFERENCES orden_venta(id) ON DELETE CASCADE,
    producto_id     UUID          NOT NULL REFERENCES producto(id),
    cantidad        INTEGER       NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(14,2) NOT NULL CHECK (precio_unitario >= 0),
    UNIQUE (orden_venta_id, producto_id)
);

CREATE TABLE reserva_inventario (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    stock_almacen_id        UUID        NOT NULL REFERENCES stock_almacen(id),
    detalle_orden_venta_id  UUID        NOT NULL UNIQUE REFERENCES detalle_orden_venta(id),
    cantidad                INTEGER     NOT NULL CHECK (cantidad > 0),
    estado                  VARCHAR(25) NOT NULL DEFAULT 'ACTIVA'
                            CHECK (estado IN ('ACTIVA', 'DESPACHADA', 'LIBERADA')),
    fecha_reserva           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE remision (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio           VARCHAR(40) NOT NULL UNIQUE,
    orden_venta_id  UUID        NOT NULL UNIQUE REFERENCES orden_venta(id),
    ruta_entrega_id UUID        REFERENCES ruta_entrega(id),
    fecha_despacho  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE factura (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folio_interno    VARCHAR(50)   NOT NULL UNIQUE,
    orden_venta_id  UUID          NOT NULL UNIQUE REFERENCES orden_venta(id),
    cliente_id      UUID          NOT NULL REFERENCES cliente(id),
    fecha_emision   TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    subtotal        NUMERIC(14,2) NOT NULL CHECK (subtotal >= 0),
    iva             NUMERIC(14,2) NOT NULL CHECK (iva >= 0),
    total           NUMERIC(14,2) NOT NULL CHECK (total >= 0),
    estado_pago     VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE'
                    CHECK (estado_pago IN ('PENDIENTE', 'PARCIAL', 'PAGADA'))
);

CREATE TABLE pago_cliente (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    factura_id  UUID          NOT NULL REFERENCES factura(id),
    usuario_id  UUID          NOT NULL REFERENCES usuario(id),
    fecha_pago  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    monto       NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    metodo_pago VARCHAR(40)   NOT NULL,
    referencia  VARCHAR(100),
    idempotency_key VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE envio_transportista (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    remision_id             UUID         NOT NULL UNIQUE REFERENCES remision(id),
    numero_guia             VARCHAR(80),
    transportista           VARCHAR(80)  NOT NULL,
    estatus                 VARCHAR(35)  NOT NULL DEFAULT 'PENDIENTE_GUIA',
    ultima_actualizacion    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 8. ASIENTOS CONTABLES (M6) Y DETALLE DE RECURSOS HUMANOS (M7)
-- ============================================================================

CREATE TABLE asiento_contable (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    numero_poliza       VARCHAR(40)  NOT NULL UNIQUE,
    periodo_id          UUID         NOT NULL REFERENCES periodo_contable(id),
    documento_origen_id UUID         NOT NULL REFERENCES documento_origen(id),
    usuario_id          UUID         REFERENCES usuario(id),
    fecha               TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    concepto            VARCHAR(255) NOT NULL,
    es_automatico       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE detalle_asiento (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    asiento_id  UUID          NOT NULL REFERENCES asiento_contable(id) ON DELETE CASCADE,
    cuenta_id   UUID          NOT NULL REFERENCES cuenta_contable(id),
    debe        NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (debe >= 0),
    haber       NUMERIC(14,2) NOT NULL DEFAULT 0.00 CHECK (haber >= 0),
    descripcion VARCHAR(200),
    CHECK ((debe > 0 AND haber = 0) OR (haber > 0 AND debe = 0))
);

CREATE TABLE historial_laboral (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    empleado_id             UUID          NOT NULL REFERENCES empleado(id) ON DELETE CASCADE,
    departamento_id         UUID NOT NULL REFERENCES departamento(id),
    puesto                  VARCHAR(100)  NOT NULL,
    tipo_contrato           VARCHAR(50)   NOT NULL,
    salario_base            NUMERIC(14,2) NOT NULL CHECK (salario_base > 0),
    fecha_inicio_vigencia   DATE          NOT NULL,
    fecha_fin_vigencia      DATE,
    CHECK (fecha_fin_vigencia IS NULL OR fecha_fin_vigencia >= fecha_inicio_vigencia)
);

CREATE TABLE registro_asistencia (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    empleado_id     UUID        NOT NULL REFERENCES empleado(id),
    fecha           DATE        NOT NULL,
    hora_entrada    TIME,
    hora_salida     TIME,
    tipo_incidencia VARCHAR(30) NOT NULL DEFAULT 'NORMAL'
                    CHECK (tipo_incidencia IN ('NORMAL', 'RETARDO', 'FALTA', 'INCAPACIDAD')),
    UNIQUE (empleado_id, fecha)
);

CREATE TABLE solicitud_vacaciones (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    empleado_id     UUID        NOT NULL REFERENCES empleado(id),
    aprobador_id    UUID        REFERENCES usuario(id),
    fecha_inicio    DATE        NOT NULL,
    fecha_fin       DATE        NOT NULL,
    dias_solicitados INTEGER    NOT NULL CHECK (dias_solicitados > 0),
    estado          VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
                    CHECK (estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA')),
    CHECK (fecha_fin >= fecha_inicio)
);

CREATE TABLE nomina (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    periodo_inicio      DATE          NOT NULL,
    periodo_fin         DATE          NOT NULL,
    fecha_pago_prevista DATE,
    fecha_pago          DATE,
    total_percepciones  NUMERIC(14,2) NOT NULL CHECK (total_percepciones >= 0),
    total_deducciones   NUMERIC(14,2) NOT NULL CHECK (total_deducciones >= 0),
    total_neto          NUMERIC(14,2) NOT NULL CHECK (total_neto >= 0),
    estado              VARCHAR(20)   NOT NULL DEFAULT 'BORRADOR'
                        CHECK (estado IN ('BORRADOR', 'CONFIRMADA', 'PAGADA')),
    generada_por_id     UUID          NOT NULL REFERENCES usuario(id),
    UNIQUE (periodo_inicio, periodo_fin),
    CHECK (periodo_fin >= periodo_inicio),
    CHECK (total_neto = total_percepciones - total_deducciones),
    CHECK ((estado = 'PAGADA') = (fecha_pago IS NOT NULL))
);

CREATE TABLE detalle_nomina (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nomina_id       UUID          NOT NULL REFERENCES nomina(id) ON DELETE CASCADE,
    empleado_id     UUID          NOT NULL REFERENCES empleado(id),
    departamento_id UUID NOT NULL REFERENCES departamento(id),
    sueldo_bruto    NUMERIC(14,2) NOT NULL CHECK (sueldo_bruto >= 0),
    deducciones     NUMERIC(14,2) NOT NULL CHECK (deducciones >= 0),
    neto_a_pagar    NUMERIC(14,2) NOT NULL CHECK (neto_a_pagar >= 0),
    UNIQUE (nomina_id, empleado_id),
    CHECK (neto_a_pagar = sueldo_bruto - deducciones)
);

-- ============================================================================
-- 9. ÍNDICES DE RENDIMIENTO (RNF-02 < 2s / < 5s)
-- ============================================================================

CREATE INDEX idx_producto_nombre         ON producto(nombre);
CREATE INDEX idx_producto_categoria      ON producto(categoria_id);
CREATE INDEX idx_stock_almacen_comp      ON stock_almacen(almacen_id, producto_id);
CREATE INDEX idx_mov_inv_stock_fecha     ON movimiento_inventario(stock_almacen_id, fecha_movimiento DESC);
CREATE INDEX idx_orden_venta_cliente     ON orden_venta(cliente_id, fecha DESC);
CREATE INDEX idx_factura_cliente_estado  ON factura(cliente_id, estado_pago);
CREATE INDEX idx_asiento_periodo_fecha   ON asiento_contable(periodo_id, fecha DESC);
CREATE INDEX idx_auditoria_entidad_fecha ON bitacora_auditoria(entidad, entidad_id, fecha_hora DESC);
CREATE INDEX idx_notificacion_usuario    ON notificacion(usuario_destinatario_id, leida, fecha_creacion DESC);
CREATE INDEX idx_tarea_outbox_pendiente  ON tarea_persistente(estado, proxima_ejecucion)
    WHERE estado IN ('PENDIENTE', 'EN_PROCESO');

-- ============================================================================
-- 10. EXTENSIONES DE INTEGRIDAD Y TRAZABILIDAD
-- ============================================================================
CREATE TABLE pago_proveedor (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cuenta_por_pagar_id UUID NOT NULL REFERENCES cuenta_por_pagar(id),
    usuario_id UUID NOT NULL REFERENCES usuario(id),
    monto NUMERIC(14,2) NOT NULL CHECK (monto > 0),
    metodo_pago VARCHAR(40) NOT NULL,
    referencia VARCHAR(100),
    fecha_pago TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    idempotency_key VARCHAR(100) NOT NULL UNIQUE
);

-- Alcance inicial: un pago consolidado por nómina.
CREATE TABLE pago_nomina (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nomina_id UUID NOT NULL UNIQUE REFERENCES nomina(id),
    usuario_id UUID NOT NULL REFERENCES usuario(id),
    monto NUMERIC(14,2) NOT NULL CHECK (monto >= 0),
    fecha_pago TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    referencia VARCHAR(100),
    idempotency_key VARCHAR(100) NOT NULL UNIQUE
);

-- Una reserva de deduplicación por SKU y almacén mientras la requisición
-- automática permanezca activa. Crear/liberar en la transacción del servicio.
CREATE TABLE requisicion_automatica_activa (
    producto_id UUID NOT NULL REFERENCES producto(id),
    almacen_id UUID NOT NULL REFERENCES almacen(id),
    requisicion_id UUID NOT NULL REFERENCES requisicion_compra(id),
    PRIMARY KEY (producto_id, almacen_id)
);

-- Metadatos de documentos generados. El almacenamiento de bytes se configura
-- fuera del esquema; la clave no debe ser una URL pública.
CREATE TABLE documento_generado (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tarea_id UUID NOT NULL UNIQUE REFERENCES tarea_persistente(id),
    documento_origen_id UUID REFERENCES documento_origen(id),
    clave_almacenamiento TEXT NOT NULL UNIQUE,
    formato VARCHAR(10) NOT NULL CHECK (formato IN ('PDF', 'CSV')),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_categoria_raiz ON categoria_producto(nombre)
    WHERE categoria_padre_id IS NULL;
CREATE UNIQUE INDEX uq_asiento_automatico_origen ON asiento_contable(documento_origen_id)
    WHERE es_automatico;
CREATE UNIQUE INDEX uq_historial_vigente ON historial_laboral(empleado_id)
    WHERE fecha_fin_vigencia IS NULL;
CREATE INDEX idx_oc_proveedor_estado ON orden_compra(proveedor_id, estado);
CREATE INDEX idx_recepcion_orden ON recepcion_bienes(orden_compra_id);
CREATE INDEX idx_cxp_proveedor_estado ON cuenta_por_pagar(proveedor_id, estado);
CREATE INDEX idx_pago_cliente_factura ON pago_cliente(factura_id);
CREATE INDEX idx_pago_proveedor_cxp ON pago_proveedor(cuenta_por_pagar_id);
CREATE INDEX idx_detalle_asiento_cuenta ON detalle_asiento(cuenta_id);
CREATE INDEX idx_historial_empleado_vigencia ON historial_laboral(empleado_id, fecha_inicio_vigencia);
CREATE INDEX idx_outbox_lease ON tarea_persistente(lease_hasta)
    WHERE estado = 'EN_PROCESO';

-- Las invariantes entre filas/tablas se verifican en servicios transaccionales:
-- partida doble, periodo abierto, acumulados de recepciones/devoluciones/pagos,
-- correspondencia de reservas con producto/almacén/orden, crédito y presupuesto,
-- vigencias laborales sin solapamientos, jerarquías sin ciclos y origen contable.
-- La reclamación Outbox debe ser atómica y la finalización debe comprobar
-- lease_token; los efectos externos pueden repetirse.
-- El hash de petición se calcula sobre contenido canónico y se verifica junto
-- con identidad/alcance autorizado antes de devolver un resultado idempotente.
