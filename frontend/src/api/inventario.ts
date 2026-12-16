import api from './client';
import { type PageResponse, type ListParams } from './maestra';

export interface StockAlmacen {
  id: string;
  productoId: string;
  almacenId: string;
  cantidadFisica: number;
  cantidadReservada: number;
  disponible: number;
  ultimaActualizacion: string;
}

export interface MovimientoInventario {
  id: string;
  stockAlmacenId: string;
  tipo: 'ENTRADA' | 'SALIDA' | 'AJUSTE' | 'SALIDA_DEVOLUCION';
  cantidad: number;
  motivo: string;
  documentoOrigenId: string | null;
  usuarioId: string;
  fechaMovimiento: string;
}

export interface MovimientoRequest {
  productoId: string;
  almacenId: string;
  tipo: 'ENTRADA' | 'SALIDA' | 'AJUSTE' | 'SALIDA_DEVOLUCION';
  cantidad: number;
  motivo: string;
}

export interface DetalleConteo {
  id: string;
  productoId: string;
  stockTeorico: number;
  stockFisico: number;
  diferencia: number;
}

export interface ConteoCiclico {
  id: string;
  almacenId: string;
  usuarioId: string;
  fechaProgramada: string;
  estado: 'EN_PROCESO' | 'CUADRADO' | 'AJUSTADO';
  creadoEn: string;
  detalles: DetalleConteo[];
}

export interface ConteoRequest {
  almacenId: string;
  fechaProgramada: string;
  detalles: { productoId: string; stockFisico: number }[];
}

export interface AlertaStock {
  id: string;
  productoId: string;
  almacenId: string;
  tipoAlerta: 'STOCK_BAJO' | 'OBSOLESCENCIA';
  fechaGeneracion: string;
  atendida: boolean;
}

export interface ClasificacionAbc {
  id: string;
  productoId: string;
  categoriaAbc: 'A' | 'B' | 'C';
  valorConsumoAnual: number;
  indiceRotacion: number;
  actualizadoEn: string;
}

const withPage = <T extends ListParams>(params?: T) => ({
  page: params?.page ?? 0,
  size: params?.size ?? 10,
  ...params,
});

export const getStock = (params?: ListParams & { almacenId?: string; productoId?: string }) =>
  api.get('/inventario/stock', { params: withPage(params) }).then((r) => r.data as PageResponse<StockAlmacen>);

export const getMovimientos = (params?: ListParams & { stockAlmacenId?: string; tipo?: string }) =>
  api.get('/inventario/movimientos', { params: withPage(params) }).then((r) => r.data as PageResponse<MovimientoInventario>);

export const createMovimiento = (data: MovimientoRequest) =>
  api.post('/inventario/movimientos', data).then((r) => r.data as MovimientoInventario);

export const getConteos = (params?: ListParams & { almacenId?: string; estado?: string }) =>
  api.get('/inventario/conteos', { params: withPage(params) }).then((r) => r.data as PageResponse<ConteoCiclico>);

export const createConteo = (data: ConteoRequest) =>
  api.post('/inventario/conteos', data).then((r) => r.data as ConteoCiclico);

export const ajustarConteo = (id: string) =>
  api.post(`/inventario/conteos/${id}/ajustar`).then((r) => r.data as ConteoCiclico);

export const getAlertas = (params?: ListParams & { atendida?: boolean }) =>
  api.get('/inventario/alertas', { params: withPage(params) }).then((r) => r.data as PageResponse<AlertaStock>);

export const atenderAlerta = (id: string) =>
  api.patch(`/inventario/alertas/${id}/atender`).then((r) => r.data as AlertaStock);

export const getClasificacionAbc = (params?: ListParams & { categoria?: string }) =>
  api.get('/inventario/abc', { params: withPage(params) }).then((r) => r.data as PageResponse<ClasificacionAbc>);

export const recalcularAbc = () =>
  api.post('/inventario/abc/recalcular').then((r) => r.data as ClasificacionAbc[]);
