import api from './client';
import { type PageResponse, type ListParams } from './maestra';

export interface DetalleRequisicion {
  id: string;
  productoId: string;
  cantidadSolicitada: number;
}

export interface RequisicionCompra {
  id: string;
  folio: string;
  departamentoId: string;
  solicitanteId: string | null;
  almacenId: string | null;
  origen: 'MANUAL' | 'AUTOMATICA';
  estado: 'PENDIENTE' | 'APROBADA' | 'RECHAZADA' | 'CONVERTIDA';
  justificacion: string;
  motivoRechazo: string | null;
  fecha: string;
  detalles: DetalleRequisicion[];
}

export interface RequisicionRequest {
  departamentoId: string;
  almacenId?: string | null;
  origen: 'MANUAL' | 'AUTOMATICA';
  justificacion: string;
  detalles: { productoId: string; cantidadSolicitada: number }[];
}

export interface DetalleOrdenCompra {
  id: string;
  productoId: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface OrdenCompra {
  id: string;
  folio: string;
  requisicionId: string | null;
  proveedorId: string;
  compradorId: string;
  fechaEmision: string;
  fechaEntregaEsperada: string;
  total: number;
  estado: 'EMITIDA' | 'PARCIALMENTE_RECIBIDA' | 'RECIBIDA' | 'CANCELADA';
  detalles: DetalleOrdenCompra[];
}

export interface OrdenCompraRequest {
  requisicionId: string;
  proveedorId: string;
  fechaEntregaEsperada: string;
  detalles: { productoId: string; cantidad: number; precioUnitario: number }[];
}

export interface HistorialPrecioProveedor {
  id: string;
  proveedorId: string;
  productoId: string;
  precio: number;
  fechaVigencia: string;
}

export interface DetalleRecepcion {
  id: string;
  detalleOrdenCompraId: string;
  cantidadRecibida: number;
  cantidadAceptada: number;
  cantidadRechazada: number;
  precioVerificado: number;
  estadoCalidad: string;
}

export interface RecepcionBienes {
  id: string;
  folio: string;
  ordenCompraId: string;
  almacenId: string;
  usuarioId: string;
  idempotencyKey: string;
  estadoCalidad: 'ACEPTADA' | 'PARCIAL' | 'RECHAZADA_MUELLE';
  observaciones: string | null;
  fechaRecepcion: string;
  detalles: DetalleRecepcion[];
}

export interface RecepcionRequest {
  ordenCompraId: string;
  almacenId: string;
  idempotencyKey: string;
  observaciones?: string;
  detalles: {
    detalleOrdenCompraId: string;
    cantidadAceptada: number;
    cantidadRechazada: number;
    precioVerificado: number;
  }[];
}

export interface CuentaPorPagar {
  id: string;
  recepcionId: string;
  proveedorId: string;
  monto: number;
  saldoPendiente: number;
  fechaVencimiento: string;
  estado: 'PENDIENTE' | 'PARCIAL' | 'PAGADA';
}

const withDefaults = (params?: ListParams & { estado?: string }) => ({
  page: params?.page ?? 0,
  size: params?.size ?? 10,
  ...(params?.search ? { search: params.search } : {}),
  ...(params?.estado ? { estado: params.estado } : {}),
});

export const getRequisiciones = (params?: ListParams & { estado?: string }) =>
  api.get('/compras/requisiciones', { params: withDefaults(params) }).then((r) => r.data as PageResponse<RequisicionCompra>);
export const createRequisicion = (data: RequisicionRequest) =>
  api.post('/compras/requisiciones', data).then((r) => r.data as RequisicionCompra);
export const aprobarRequisicion = (id: string) =>
  api.post(`/compras/requisiciones/${id}/aprobar`).then((r) => r.data as RequisicionCompra);
export const rechazarRequisicion = (id: string, motivoRechazo: string) =>
  api.post(`/compras/requisiciones/${id}/rechazar`, { motivoRechazo }).then((r) => r.data as RequisicionCompra);

export const getOrdenesCompra = (params?: ListParams & { estado?: string }) =>
  api.get('/compras/ordenes', { params: withDefaults(params) }).then((r) => r.data as PageResponse<OrdenCompra>);
export const createOrdenCompra = (data: OrdenCompraRequest) =>
  api.post('/compras/ordenes', data).then((r) => r.data as OrdenCompra);
export const cancelarOrdenCompra = (id: string) =>
  api.delete(`/compras/ordenes/${id}`);
export const getHistorialPrecios = (proveedorId: string, productoId: string) =>
  api.get('/compras/historial-precios', { params: { proveedorId, productoId } }).then((r) => r.data as HistorialPrecioProveedor[]);

export const getRecepciones = (params?: ListParams) =>
  api.get('/compras/recepciones', { params: withDefaults(params) }).then((r) => r.data as PageResponse<RecepcionBienes>);
export const createRecepcion = (data: RecepcionRequest) =>
  api.post('/compras/recepciones', data).then((r) => r.data as RecepcionBienes);

export const getCuentasPorPagar = (params?: ListParams & { estado?: string }) =>
  api.get('/compras/cxp', { params: withDefaults(params) }).then((r) => r.data as PageResponse<CuentaPorPagar>);
