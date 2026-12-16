import api from './client';

export interface DashboardKpi {
  ventasTotales: number;
  comprasTotales: number;
  valorInventario: number;
  cxcPendiente: number;
  cxpPendiente: number;
  nominaPagada: number;
  ordenesVentaActivas: number;
  ordenesCompraActivas: number;
}

export interface ReporteOperativo {
  totalRequisiciones: number;
  totalOrdenesCompra: number;
  totalRecepciones: number;
  totalOrdenesVenta: number;
  totalFacturas: number;
  totalEmpleadosActivos: number;
  totalNominasPagadas: number;
}

export interface CuentaSaldoItem {
  codigo: string;
  nombre: string;
  saldo: number;
}

export interface BalanceGeneral {
  activos: CuentaSaldoItem[];
  pasivos: CuentaSaldoItem[];
  capital: CuentaSaldoItem[];
  utilidadPeriodo: number;
  totalActivos: number;
  totalPasivos: number;
  totalCapital: number;
  cuadrado: boolean;
}

export interface EstadoResultados {
  ingresos: CuentaSaldoItem[];
  egresos: CuentaSaldoItem[];
  totalIngresos: number;
  totalEgresos: number;
  utilidadNeta: number;
}

export interface LibroMayorMovimiento {
  asientoId: string;
  numeroPoliza: string;
  fecha: string | null;
  concepto: string;
  debe: number;
  haber: number;
  saldoAcumulado: number;
}

export interface LibroMayorCuenta {
  cuentaId: string;
  codigo: string;
  nombre: string;
  tipo: string;
  naturaleza: string;
  saldoInicial: number;
  totalDebe: number;
  totalHaber: number;
  saldoFinal: number;
  movimientos: LibroMayorMovimiento[];
}

export interface ConciliacionBancaria {
  tipoConciliacion: string;
  saldoContableBancos: number;
  totalCobrosClientes: number;
  totalPagosProveedores: number;
  totalPagosNomina: number;
  flujoNetoTesorerias: number;
  saldoEstadoCuentaExterno: number | null;
  diferenciaInterna: number;
  diferenciaExterna: number | null;
  conciliado: boolean;
}

export interface ReporteFiscal {
  anio: number | null;
  mes: number | null;
  ingresosGravados: number;
  ivaTrasladado: number;
  retencionesNomina: number;
  totalObligacionesFiscales: number;
}

export interface RentabilidadItem {
  id: string | null;
  clave: string;
  nombre: string;
  volumen: number;
  ingresos: number;
  costo: number;
  utilidadBruta: number;
  margenPorcentaje: number;
}

export interface RentabilidadComercial {
  porProducto: RentabilidadItem[];
  porCategoria: RentabilidadItem[];
  porCliente: RentabilidadItem[];
}

export const getDashboardKpis = () => api.get<DashboardKpi>('/reportes/dashboard');
export const getReporteOperativo = () => api.get<ReporteOperativo>('/reportes/operativo');
export const getBalanceGeneral = (periodoId?: string) =>
  api.get<BalanceGeneral>('/reportes/balance-general', { params: periodoId ? { periodoId } : undefined });
export const getEstadoResultados = (periodoId?: string) =>
  api.get<EstadoResultados>('/reportes/estado-resultados', { params: periodoId ? { periodoId } : undefined });
export const getLibroMayor = (params?: { cuentaId?: string; periodoId?: string }) =>
  api.get<LibroMayorCuenta[]>('/reportes/libro-mayor', { params });
export const getConciliacionBancaria = (periodoId?: string, saldoEstadoCuentaExterno?: number) =>
  api.get<ConciliacionBancaria>('/reportes/conciliacion-bancaria', {
    params: {
      ...(periodoId ? { periodoId } : {}),
      ...(saldoEstadoCuentaExterno !== undefined ? { saldoEstadoCuentaExterno } : {}),
    },
  });
export const getReporteFiscal = (params?: { anio?: number; mes?: number }) =>
  api.get<ReporteFiscal>('/reportes/fiscal', { params });
export const getRentabilidad = () => api.get<RentabilidadComercial>('/reportes/rentabilidad');

export const downloadArchivoReporte = async (url: string, filename: string) => {
  const res = await api.get<Blob>(url, { responseType: 'blob' });
  const href = URL.createObjectURL(res.data);
  const a = document.createElement('a');
  a.href = href;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(href);
};
