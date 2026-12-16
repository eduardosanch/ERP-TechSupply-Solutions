import api from './client';
import { type PageResponse, type ListParams } from './maestra';

export interface CuentaContable {
  id: string;
  codigo: string;
  nombre: string;
  tipo: 'ACTIVO' | 'PASIVO' | 'CAPITAL' | 'INGRESO' | 'EGRESO';
  naturaleza: 'DEUDORA' | 'ACREEDORA';
  nivel: number;
  cuentaPadreId: string | null;
  activo: boolean;
}

export interface CuentaContableRequest {
  codigo: string;
  nombre: string;
  tipo: 'ACTIVO' | 'PASIVO' | 'CAPITAL' | 'INGRESO' | 'EGRESO';
  naturaleza: 'DEUDORA' | 'ACREEDORA';
  nivel: number;
  cuentaPadreId?: string | null;
}

export interface PeriodoContable {
  id: string;
  anio: number;
  mes: number;
  estado: 'ABIERTO' | 'CERRADO';
}

export interface PeriodoContableRequest {
  anio: number;
  mes: number;
}

export interface Presupuesto {
  id: string;
  departamentoId: string;
  anio: number;
  mes: number;
  montoAsignado: number;
  montoComprometido: number;
  montoEjercido: number;
  disponible: number;
}

export interface PresupuestoRequest {
  departamentoId: string;
  anio: number;
  mes: number;
  montoAsignado: number;
}

export interface DetalleAsiento {
  id: string;
  cuentaId: string;
  debe: number;
  haber: number;
  descripcion: string | null;
}

export interface AsientoContable {
  id: string;
  numeroPoliza: string;
  periodoId: string;
  documentoOrigenId: string;
  usuarioId: string | null;
  fecha: string;
  concepto: string;
  esAutomatico: boolean;
  detalles: DetalleAsiento[];
}

export interface AsientoContableRequest {
  periodoId: string;
  concepto: string;
  detalles: { cuentaId: string; debe: number; haber: number; descripcion?: string }[];
}

export interface BalanzaLinea {
  cuentaId: string;
  codigo: string;
  nombre: string;
  tipo: string;
  naturaleza: string;
  totalDebe: number;
  totalHaber: number;
  saldo: number;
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

export interface PagoProveedor {
  id: string;
  cuentaPorPagarId: string;
  usuarioId: string;
  monto: number;
  metodoPago: string;
  referencia: string | null;
  fechaPago: string;
}

export interface PagoProveedorRequest {
  cuentaPorPagarId: string;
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

export const getCuentasContables = (params?: ListParams & { tipo?: string }) =>
  api.get('/contabilidad/cuentas', { params: withPage({ size: 50, ...params }) }).then((r) => r.data as PageResponse<CuentaContable>);

export const createCuentaContable = (data: CuentaContableRequest) =>
  api.post('/contabilidad/cuentas', data).then((r) => r.data as CuentaContable);

export const getPeriodosContables = (params?: ListParams) =>
  api.get('/contabilidad/periodos', { params: withPage(params) }).then((r) => r.data as PageResponse<PeriodoContable>);

export const abrirPeriodoContable = (data: PeriodoContableRequest) =>
  api.post('/contabilidad/periodos', data).then((r) => r.data as PeriodoContable);

export const cerrarPeriodoContable = (id: string) =>
  api.post(`/contabilidad/periodos/${id}/cerrar`).then((r) => r.data as PeriodoContable);

export const getPresupuestos = (params?: ListParams & { anio?: number; mes?: number }) =>
  api.get('/contabilidad/presupuestos', { params: withPage(params) }).then((r) => r.data as PageResponse<Presupuesto>);

export const asignarPresupuesto = (data: PresupuestoRequest) =>
  api.post('/contabilidad/presupuestos', data).then((r) => r.data as Presupuesto);

export const getAsientos = (params?: ListParams & { periodoId?: string }) =>
  api.get('/contabilidad/asientos', { params: withPage(params) }).then((r) => r.data as PageResponse<AsientoContable>);

export const createAsiento = (data: AsientoContableRequest) =>
  api.post('/contabilidad/asientos', data).then((r) => r.data as AsientoContable);

export const getBalanza = (periodoId?: string) =>
  api.get('/contabilidad/balanza', { params: periodoId ? { periodoId } : {} }).then((r) => r.data as BalanzaLinea[]);

export const getCuentasPorPagar = (params?: ListParams & { estado?: string }) =>
  api.get('/contabilidad/cxp', { params: withPage(params) }).then((r) => r.data as PageResponse<CuentaPorPagar>);

export const getPagosProveedor = (params?: ListParams & { cuentaPorPagarId?: string }) =>
  api.get('/contabilidad/pagos-proveedor', { params: withPage(params) }).then((r) => r.data as PageResponse<PagoProveedor>);

export const pagarProveedor = (data: PagoProveedorRequest) =>
  api.post('/contabilidad/pagos-proveedor', data).then((r) => r.data as PagoProveedor);
