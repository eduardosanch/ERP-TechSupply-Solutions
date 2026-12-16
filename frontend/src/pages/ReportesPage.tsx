import { useEffect, useState } from 'react';
import {
  getDashboardKpis, getReporteOperativo, getBalanceGeneral, getEstadoResultados,
  getLibroMayor, getConciliacionBancaria, getReporteFiscal, getRentabilidad, downloadArchivoReporte,
  type DashboardKpi, type ReporteOperativo, type BalanceGeneral, type EstadoResultados,
  type LibroMayorCuenta, type ConciliacionBancaria, type ReporteFiscal, type RentabilidadComercial, type RentabilidadItem,
} from '../api/reportes';
import { getPeriodosContables, type PeriodoContable } from '../api/contabilidad';

type Tab = 'dashboard' | 'rentabilidad' | 'financieros' | 'mayor' | 'conciliacion' | 'fiscal';

export default function ReportesPage() {
  const [tab, setTab] = useState<Tab>('dashboard');
  const [periodos, setPeriodos] = useState<PeriodoContable[]>([]);
  const [periodoId, setPeriodoId] = useState<string>('');
  const [saldoExternoInput, setSaldoExternoInput] = useState<string>('');
  const [kpi, setKpi] = useState<DashboardKpi | null>(null);
  const [operativo, setOperativo] = useState<ReporteOperativo | null>(null);
  const [balance, setBalance] = useState<BalanceGeneral | null>(null);
  const [resultados, setResultados] = useState<EstadoResultados | null>(null);
  const [mayor, setMayor] = useState<LibroMayorCuenta[]>([]);
  const [conciliacion, setConciliacion] = useState<ConciliacionBancaria | null>(null);
  const [fiscal, setFiscal] = useState<ReporteFiscal | null>(null);
  const [rentabilidad, setRentabilidad] = useState<RentabilidadComercial | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const cargarTodo = async (pid?: string, saldoExterno?: number) => {
    setErr(null);
    const cleanPid = pid || undefined;
    try {
      const [perRes, kpiRes, opRes, bgRes, erRes, mayRes, conRes, fisRes, renRes] = await Promise.all([
        getPeriodosContables({ page: 0, size: 24 }),
        getDashboardKpis(),
        getReporteOperativo(),
        getBalanceGeneral(cleanPid),
        getEstadoResultados(cleanPid),
        getLibroMayor(cleanPid ? { periodoId: cleanPid } : undefined),
        getConciliacionBancaria(cleanPid, saldoExterno),
        getReporteFiscal(),
        getRentabilidad(),
      ]);
      setPeriodos(perRes.content);
      setKpi(kpiRes.data);
      setOperativo(opRes.data);
      setBalance(bgRes.data);
      setResultados(erRes.data);
      setMayor(mayRes.data);
      setConciliacion(conRes.data);
      setFiscal(fisRes.data);
      setRentabilidad(renRes.data);
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Error al cargar reportes');
    }
  };

  useEffect(() => {
    void cargarTodo();
  }, []);

  const handlePeriodoChange = (val: string) => {
    setPeriodoId(val);
    const ext = saldoExternoInput.trim() !== '' ? Number(saldoExternoInput) : undefined;
    void cargarTodo(val, ext);
  };

  const handleRecalcularConciliacion = () => {
    const ext = saldoExternoInput.trim() !== '' ? Number(saldoExternoInput) : undefined;
    void cargarTodo(periodoId, ext);
  };

  const money = (v: number | undefined | null) =>
    `$${(v ?? 0).toLocaleString('es-MX', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;

  const renderRentabilidadTabla = (titulo: string, items: RentabilidadItem[]) => (
    <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-3">
      <h2 className="text-base font-semibold text-white">{titulo}</h2>
      {items.length === 0 ? (
        <p className="text-sm text-slate-400">Sin datos registrados aún.</p>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full text-xs text-left">
            <thead className="bg-slate-950 text-slate-400">
              <tr>
                <th className="p-2">Clave</th>
                <th className="p-2">Nombre</th>
                <th className="p-2 text-right">Volumen</th>
                <th className="p-2 text-right">Ingresos</th>
                <th className="p-2 text-right">Costo</th>
                <th className="p-2 text-right">Utilidad Bruta</th>
                <th className="p-2 text-right">Margen %</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {items.map((item, idx) => (
                <tr key={`${item.clave}-${idx}`}>
                  <td className="p-2 font-mono text-slate-300">{item.clave}</td>
                  <td className="p-2 text-white">{item.nombre}</td>
                  <td className="p-2 text-right">{item.volumen}</td>
                  <td className="p-2 text-right">{money(item.ingresos)}</td>
                  <td className="p-2 text-right">{money(item.costo)}</td>
                  <td className="p-2 text-right font-medium text-emerald-300">{money(item.utilidadBruta)}</td>
                  <td className="p-2 text-right">{item.margenPorcentaje.toFixed(2)}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Reportes y Estados Financieros</h1>
          <p className="text-sm text-slate-400">KPIs ejecutivos, rentabilidad comercial, libro mayor, balance, conciliación, fiscal y exportación PDF/CSV</p>
        </div>
        <select
          className="bg-slate-900 border border-slate-700 rounded-lg px-3 py-2 text-sm text-slate-200"
          value={periodoId}
          onChange={(e) => handlePeriodoChange(e.target.value)}
        >
          <option value="">Acumulado histórico</option>
          {periodos.map((p) => (
            <option key={p.id} value={p.id}>{p.anio}-{String(p.mes).padStart(2, '0')} ({p.estado})</option>
          ))}
        </select>
      </div>

      {err && <div className="p-3 rounded-lg bg-red-500/20 border border-red-500/40 text-red-200 text-sm">{err}</div>}

      <div className="flex flex-wrap gap-2 border-b border-slate-800 pb-2">
        {([
          ['dashboard', 'Dashboard'],
          ['rentabilidad', 'Rentabilidad'],
          ['financieros', 'Estados Financieros'],
          ['mayor', 'Libro Mayor'],
          ['conciliacion', 'Conciliación Bancaria'],
          ['fiscal', 'Reporte Fiscal'],
        ] as [Tab, string][]).map(([key, label]) => (
          <button
            key={key}
            onClick={() => setTab(key)}
            className={`px-4 py-2 rounded-lg text-sm font-medium cursor-pointer ${
              tab === key ? 'bg-indigo-600 text-white' : 'bg-slate-900 text-slate-300 hover:bg-slate-800'
            }`}
          >
            {label}
          </button>
        ))}
      </div>

      {tab === 'dashboard' && kpi && operativo && (
        <div className="space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {[
              ['Ventas Facturadas', money(kpi.ventasTotales)],
              ['Compras Totales', money(kpi.comprasTotales)],
              ['Valor Inventario', money(kpi.valorInventario)],
              ['CxC Pendiente', money(kpi.cxcPendiente)],
              ['CxP Pendiente', money(kpi.cxpPendiente)],
              ['Nómina Pagada', money(kpi.nominaPagada)],
            ].map(([label, val]) => (
              <div key={label} className="bg-slate-900 border border-slate-800 rounded-xl p-5">
                <p className="text-xs uppercase tracking-wider text-slate-400">{label}</p>
                <p className="text-2xl font-bold text-white mt-1">{val}</p>
              </div>
            ))}
          </div>

          <div className="bg-slate-900 border border-slate-800 rounded-xl p-5">
            <h2 className="text-sm font-semibold text-slate-300 mb-3">Resumen Operativo</h2>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
              <div><span className="text-slate-400">Requisiciones:</span> <strong className="text-white">{operativo.totalRequisiciones}</strong></div>
              <div><span className="text-slate-400">Órdenes de Compra:</span> <strong className="text-white">{operativo.totalOrdenesCompra}</strong></div>
              <div><span className="text-slate-400">Recepciones:</span> <strong className="text-white">{operativo.totalRecepciones}</strong></div>
              <div><span className="text-slate-400">Órdenes de Venta:</span> <strong className="text-white">{operativo.totalOrdenesVenta}</strong></div>
              <div><span className="text-slate-400">Facturas:</span> <strong className="text-white">{operativo.totalFacturas}</strong></div>
              <div><span className="text-slate-400">Empleados Activos:</span> <strong className="text-white">{operativo.totalEmpleadosActivos}</strong></div>
              <div><span className="text-slate-400">Nóminas Pagadas:</span> <strong className="text-white">{operativo.totalNominasPagadas}</strong></div>
            </div>
          </div>
        </div>
      )}

      {tab === 'rentabilidad' && rentabilidad && (
        <div className="space-y-6">
          {renderRentabilidadTabla('Rentabilidad por Producto', rentabilidad.porProducto)}
          {renderRentabilidadTabla('Rentabilidad por Categoría', rentabilidad.porCategoria)}
          {renderRentabilidadTabla('Rentabilidad por Cliente', rentabilidad.porCliente)}
        </div>
      )}

      {tab === 'financieros' && balance && resultados && (
        <div className="space-y-6">
          <div className="flex flex-wrap gap-3">
            <button
              onClick={() => void downloadArchivoReporte(`/reportes/pdf/balance-general${periodoId ? `?periodoId=${periodoId}` : ''}`, 'balance-general.pdf')}
              className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-sm text-white font-medium cursor-pointer"
            >
              Descargar Balance General (PDF)
            </button>
            <button
              onClick={() => void downloadArchivoReporte(`/reportes/pdf/estado-resultados${periodoId ? `?periodoId=${periodoId}` : ''}`, 'estado-resultados.pdf')}
              className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-sm text-white font-medium cursor-pointer"
            >
              Descargar Estado de Resultados (PDF)
            </button>
            <button
              onClick={() => void downloadArchivoReporte(`/reportes/csv/estado-resultados${periodoId ? `?periodoId=${periodoId}` : ''}`, 'estado-resultados.csv')}
              className="px-4 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-sm text-slate-200 font-medium cursor-pointer"
            >
              Exportar Estado de Resultados (CSV)
            </button>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-4">
              <div className="flex items-center justify-between">
                <h2 className="text-lg font-semibold text-white">Balance General</h2>
                <span className={`text-xs px-2 py-1 rounded ${balance.cuadrado ? 'bg-emerald-500/20 text-emerald-300' : 'bg-red-500/20 text-red-300'}`}>
                  {balance.cuadrado ? 'Cuadrado' : 'Descuadrado'}
                </span>
              </div>
              <div className="space-y-2 text-sm">
                <p className="font-semibold text-slate-300">Activos</p>
                {balance.activos.map((a) => <div key={a.codigo} className="flex justify-between"><span>{a.codigo} · {a.nombre}</span><span>{money(a.saldo)}</span></div>)}
                <div className="flex justify-between font-bold text-white border-t border-slate-800 pt-1"><span>Total Activos</span><span>{money(balance.totalActivos)}</span></div>

                <p className="font-semibold text-slate-300 pt-2">Pasivos</p>
                {balance.pasivos.map((p) => <div key={p.codigo} className="flex justify-between"><span>{p.codigo} · {p.nombre}</span><span>{money(p.saldo)}</span></div>)}
                <div className="flex justify-between font-bold text-white border-t border-slate-800 pt-1"><span>Total Pasivos</span><span>{money(balance.totalPasivos)}</span></div>

                <p className="font-semibold text-slate-300 pt-2">Capital + Utilidad del Periodo</p>
                {balance.capital.map((c) => <div key={c.codigo} className="flex justify-between"><span>{c.codigo} · {c.nombre}</span><span>{money(c.saldo)}</span></div>)}
                <div className="flex justify-between"><span>Utilidad del Periodo</span><span>{money(balance.utilidadPeriodo)}</span></div>
                <div className="flex justify-between font-bold text-white border-t border-slate-800 pt-1"><span>Total Capital</span><span>{money(balance.totalCapital)}</span></div>
              </div>
            </div>

            <div className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-4">
              <h2 className="text-lg font-semibold text-white">Estado de Resultados</h2>
              <div className="space-y-2 text-sm">
                <p className="font-semibold text-slate-300">Ingresos</p>
                {resultados.ingresos.map((i) => <div key={i.codigo} className="flex justify-between"><span>{i.codigo} · {i.nombre}</span><span>{money(i.saldo)}</span></div>)}
                <div className="flex justify-between font-bold text-white border-t border-slate-800 pt-1"><span>Total Ingresos</span><span>{money(resultados.totalIngresos)}</span></div>

                <p className="font-semibold text-slate-300 pt-2">Egresos</p>
                {resultados.egresos.map((e) => <div key={e.codigo} className="flex justify-between"><span>{e.codigo} · {e.nombre}</span><span>{money(e.saldo)}</span></div>)}
                <div className="flex justify-between font-bold text-white border-t border-slate-800 pt-1"><span>Total Egresos</span><span>{money(resultados.totalEgresos)}</span></div>

                <div className="flex justify-between text-base font-bold text-emerald-300 border-t border-slate-700 pt-3">
                  <span>Utilidad Neta</span>
                  <span>{money(resultados.utilidadNeta)}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {tab === 'mayor' && (
        <div className="space-y-4">
          {mayor.length === 0 ? (
            <div className="bg-slate-900 border border-slate-800 rounded-xl p-6 text-slate-400 text-sm">Sin movimientos contables en el periodo seleccionado.</div>
          ) : (
            mayor.map((cta) => (
              <div key={cta.cuentaId} className="bg-slate-900 border border-slate-800 rounded-xl p-5 space-y-3">
                <div className="flex flex-wrap justify-between items-center gap-2">
                  <h3 className="font-semibold text-white">{cta.codigo} · {cta.nombre} <span className="text-xs text-slate-400">({cta.tipo} / {cta.naturaleza})</span></h3>
                  <div className="flex gap-4 text-sm">
                    <span className="text-slate-300">Saldo Inicial: <strong>{money(cta.saldoInicial)}</strong></span>
                    <span className="font-bold text-indigo-300">Saldo Final: {money(cta.saldoFinal)}</span>
                  </div>
                </div>
                <table className="w-full text-xs text-left">
                  <thead className="bg-slate-950 text-slate-400">
                    <tr>
                      <th className="p-2">Póliza</th>
                      <th className="p-2">Concepto</th>
                      <th className="p-2">Debe</th>
                      <th className="p-2">Haber</th>
                      <th className="p-2">Saldo Acum.</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {cta.movimientos.map((m, idx) => (
                      <tr key={`${m.asientoId}-${idx}`}>
                        <td className="p-2 font-mono">{m.numeroPoliza}</td>
                        <td className="p-2">{m.concepto}</td>
                        <td className="p-2">{money(m.debe)}</td>
                        <td className="p-2">{money(m.haber)}</td>
                        <td className="p-2 font-medium text-white">{money(m.saldoAcumulado)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ))
          )}
        </div>
      )}

      {tab === 'conciliacion' && conciliacion && (
        <div className="bg-slate-900 border border-slate-800 rounded-xl p-6 space-y-4 max-w-xl text-sm">
          <div className="flex flex-wrap justify-between items-center gap-2">
            <div>
              <h2 className="text-lg font-semibold text-white">Conciliación Bancaria (1101 Bancos)</h2>
              <p className="text-xs text-slate-400">{conciliacion.tipoConciliacion}</p>
            </div>
            <span className={`text-xs px-2 py-1 rounded ${conciliacion.conciliado ? 'bg-emerald-500/20 text-emerald-300' : 'bg-amber-500/20 text-amber-300'}`}>
              {conciliacion.conciliado ? 'Conciliado' : 'Con diferencia'}
            </span>
          </div>

          <div className="flex gap-2 items-center">
            <input
              type="number"
              step="0.01"
              placeholder="Saldo estado de cuenta externo (opcional)"
              value={saldoExternoInput}
              onChange={(e) => setSaldoExternoInput(e.target.value)}
              className="flex-1 bg-slate-950 border border-slate-700 rounded-lg px-3 py-1.5 text-sm text-white"
            />
            <button
              onClick={handleRecalcularConciliacion}
              className="px-3 py-1.5 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-xs text-white font-medium cursor-pointer"
            >
              Comparar
            </button>
          </div>

          <div className="space-y-2">
            <div className="flex justify-between"><span>Saldo Contable Bancos (1101)</span><strong className="text-white">{money(conciliacion.saldoContableBancos)}</strong></div>
            <div className="flex justify-between"><span>(+) Cobros de Clientes</span><span>{money(conciliacion.totalCobrosClientes)}</span></div>
            <div className="flex justify-between"><span>(-) Pagos a Proveedores</span><span>{money(conciliacion.totalPagosProveedores)}</span></div>
            <div className="flex justify-between"><span>(-) Pagos de Nómina</span><span>{money(conciliacion.totalPagosNomina)}</span></div>
            <div className="flex justify-between border-t border-slate-800 pt-2"><span>Flujo Neto de Tesorerías</span><strong className="text-white">{money(conciliacion.flujoNetoTesorerias)}</strong></div>
            <div className="flex justify-between font-bold text-indigo-300"><span>Diferencia Interna</span><span>{money(conciliacion.diferenciaInterna)}</span></div>
            {conciliacion.saldoEstadoCuentaExterno !== null && (
              <>
                <div className="flex justify-between border-t border-slate-800 pt-2"><span>Saldo Estado de Cuenta Externo</span><strong className="text-white">{money(conciliacion.saldoEstadoCuentaExterno)}</strong></div>
                <div className="flex justify-between font-bold text-amber-300"><span>Diferencia Externa</span><span>{money(conciliacion.diferenciaExterna)}</span></div>
              </>
            )}
          </div>
        </div>
      )}

      {tab === 'fiscal' && fiscal && (
        <div className="bg-slate-900 border border-slate-800 rounded-xl p-6 space-y-3 max-w-xl text-sm">
          <h2 className="text-lg font-semibold text-white">Reporte Fiscal Académico</h2>
          <div className="flex justify-between"><span>Ingresos Gravados Facturados</span><strong className="text-white">{money(fiscal.ingresosGravados)}</strong></div>
          <div className="flex justify-between"><span>IVA Trasladado</span><strong className="text-white">{money(fiscal.ivaTrasladado)}</strong></div>
          <div className="flex justify-between"><span>Retenciones de Nómina (10% académico)</span><strong className="text-white">{money(fiscal.retencionesNomina)}</strong></div>
          <div className="flex justify-between font-bold text-indigo-300 border-t border-slate-800 pt-2"><span>Total Obligaciones Fiscales</span><span>{money(fiscal.totalObligacionesFiscales)}</span></div>
        </div>
      )}
    </div>
  );
}
