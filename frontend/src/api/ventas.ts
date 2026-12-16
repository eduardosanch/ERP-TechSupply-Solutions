import api from './client';
import { type PageResponse, type ListParams } from './maestra';

export interface DetalleCotizacion {
  id: string;
  productoId: string;
  cantidad: number;
  precioUnitario: number;
  descuento: number;
}

export interface Cotizacion {
  id: string;
  folio: string;
  clienteId: string;
  vendedorId: string;
  fecha: string;
  vigencia: string;
  total: number;
  estado: 'VIGENTE' | 'CONVERTIDA' | 'VENCIDA' | 'CANCELADA';
  detalles: DetalleCotizacion[];
}

export interface CotizacionRequest {
  clienteId: string;
  vigencia: string;
  detalles: { productoId: string; cantidad: number; descuento: number }[];
}

export interface DetalleOrdenVenta {
  id: string;
  productoId: string;
  cantidad: number;
  precioUnitario: number;
}

export interface OrdenVenta {
  id: string;
  folio: string;
  cotizacionId: string | null;
  clienteId: string;
  almacenId: string;
  vendedorId: string | null;
  canal: 'PORTAL_WEB' | 'OFICINA_COMERCIAL';
  fecha: string;
  subtotal: number;
  impuestosIva: number;
  descuentoTotal: number;
  comisionVendedor: number;
  total: number;
  estado: 'CONFIRMADA' | 'DESPACHADA' | 'CANCELADA';
  condicionPago: 'CONTADO' | 'CREDITO';
  detalles: DetalleOrdenVenta[];
}

export interface OrdenVentaRequest {
  cotizacionId?: string | null;
  clienteId: string;
  almacenId: string;
  canal: 'PORTAL_WEB' | 'OFICINA_COMERCIAL';
  condicionPago: 'CONTADO' | 'CREDITO';
  descuentoTotal: number;
  idempotencyKey: string;
  detalles: { productoId: string; cantidad: number }[];
}

export interface Remision {
  id: string;
  folio: string;
  ordenVentaId: string;
  rutaEntregaId: string | null;
  fechaDespacho: string;
}

export interface RemisionRequest {
  ordenVentaId: string;
  rutaEntregaId?: string | null;
  transportista: string;
  numeroGuia?: string;
}

export interface EnvioTransportista {
  id: string;
  remisionId: string;
  numeroGuia: string | null;
  transportista: string;
  estatus: string;
  ultimaActualizacion: string;
}

export interface EnvioUpdateRequest {
  numeroGuia?: string;
  estatus: string;
}

export interface Factura {
  id: string;
  folioInterno: string;
  ordenVentaId: string;
  clienteId: string;
  fechaEmision: string;
  subtotal: number;
  iva: number;
  total: number;
  estadoPago: 'PENDIENTE' | 'PARCIAL' | 'PAGADA';
}

export interface FacturaRequest {
  ordenVentaId: string;
}

export interface PagoCliente {
  id: string;
  facturaId: string;
  usuarioId: string;
  fechaPago: string;
  monto: number;
  metodoPago: string;
  referencia: string | null;
}

export interface PagoClienteRequest {
  facturaId: string;
  monto: number;
  metodoPago: string;
  referencia?: string;
  idempotencyKey: string;
}

const withPage = <T extends ListParams>(params?: T) => ({
  page: params?.page ?? 0,
  size: params?.size ?? 10,
  ...params,
});

export const getCotizaciones = (params?: ListParams & { clienteId?: string; estado?: string }) =>
  api.get('/ventas/cotizaciones', { params: withPage(params) }).then((r) => r.data as PageResponse<Cotizacion>);

export const createCotizacion = (data: CotizacionRequest) =>
  api.post('/ventas/cotizaciones', data).then((r) => r.data as Cotizacion);

export const cancelarCotizacion = (id: string) =>
  api.post(`/ventas/cotizaciones/${id}/cancelar`).then((r) => r.data as Cotizacion);

export const getOrdenesVenta = (params?: ListParams & { clienteId?: string; estado?: string }) =>
  api.get('/ventas/ordenes', { params: withPage(params) }).then((r) => r.data as PageResponse<OrdenVenta>);

export const createOrdenVenta = (data: OrdenVentaRequest) =>
  api.post('/ventas/ordenes', data).then((r) => r.data as OrdenVenta);

export const cancelarOrdenVenta = (id: string) =>
  api.post(`/ventas/ordenes/${id}/cancelar`).then((r) => r.data as OrdenVenta);

export const getRemisiones = (params?: ListParams) =>
  api.get('/ventas/remisiones', { params: withPage(params) }).then((r) => r.data as PageResponse<Remision>);

export const createRemision = (data: RemisionRequest) =>
  api.post('/ventas/remisiones', data).then((r) => r.data as Remision);

export const getEnvios = (params?: ListParams & { estatus?: string }) =>
  api.get('/ventas/envios', { params: withPage(params) }).then((r) => r.data as PageResponse<EnvioTransportista>);

export const updateEnvio = (id: string, data: EnvioUpdateRequest) =>
  api.patch(`/ventas/envios/${id}`, data).then((r) => r.data as EnvioTransportista);

export const getFacturas = (params?: ListParams & { clienteId?: string; estadoPago?: string }) =>
  api.get('/ventas/facturas', { params: withPage(params) }).then((r) => r.data as PageResponse<Factura>);

export const emitirFactura = (data: FacturaRequest) =>
  api.post('/ventas/facturas', data).then((r) => r.data as Factura);

export const getPagosCliente = (params?: ListParams & { facturaId?: string }) =>
  api.get('/ventas/pagos', { params: withPage(params) }).then((r) => r.data as PageResponse<PagoCliente>);

export const registrarPagoCliente = (data: PagoClienteRequest) =>
  api.post('/ventas/pagos', data).then((r) => r.data as PagoCliente);
