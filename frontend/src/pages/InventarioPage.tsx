import { useEffect, useState } from 'react';
import { Boxes, ArrowLeftRight, ClipboardCheck, AlertTriangle, BarChart3, Plus, Check, RefreshCw, ChevronLeft, ChevronRight } from 'lucide-react';
import {
  type StockAlmacen,
  type MovimientoInventario,
  type ConteoCiclico,
  type AlertaStock,
  type ClasificacionAbc,
  getStock,
  getMovimientos,
  createMovimiento,
  getConteos,
  createConteo,
  ajustarConteo,
  getAlertas,
  atenderAlerta,
  getClasificacionAbc,
  recalcularAbc,
} from '../api/inventario';
import { type Almacen, type Producto, getAlmacenes, getProductos } from '../api/maestra';
import { useAuth } from '../context/AuthContext';

type Tab = 'stock' | 'movimientos' | 'conteos' | 'alertas' | 'abc';

export default function InventarioPage() {
  const { hasPermission } = useAuth();
  const [tab, setTab] = useState<Tab>('stock');

  const [stocks, setStocks] = useState<StockAlmacen[]>([]);
  const [stockTotal, setStockTotal] = useState(0);
  const [stockPage, setStockPage] = useState(0);
  const [stockTotalPages, setStockTotalPages] = useState(1);

  const [movs, setMovs] = useState<MovimientoInventario[]>([]);
  const [movTotal, setMovTotal] = useState(0);
  const [movPage, setMovPage] = useState(0);
  const [movTotalPages, setMovTotalPages] = useState(1);

  const [conteos, setConteos] = useState<ConteoCiclico[]>([]);
  const [conteoTotal, setConteoTotal] = useState(0);
  const [conteoPage, setConteoPage] = useState(0);
  const [conteoTotalPages, setConteoTotalPages] = useState(1);

  const [alertas, setAlertas] = useState<AlertaStock[]>([]);
  const [alertaTotal, setAlertaTotal] = useState(0);
  const [alertaPage, setAlertaPage] = useState(0);
  const [alertaTotalPages, setAlertaTotalPages] = useState(1);

  const [abcs, setAbcs] = useState<ClasificacionAbc[]>([]);
  const [abcTotal, setAbcTotal] = useState(0);
  const [abcPage, setAbcPage] = useState(0);
  const [abcTotalPages, setAbcTotalPages] = useState(1);

  const [almacenes, setAlmacenes] = useState<Almacen[]>([]);
  const [productos, setProductos] = useState<Producto[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  // Form Movimiento
  const [movProdId, setMovProdId] = useState('');
  const [movAlmId, setMovAlmId] = useState('');
  const [movTipo, setMovTipo] = useState<'ENTRADA' | 'SALIDA' | 'AJUSTE' | 'SALIDA_DEVOLUCION'>('ENTRADA');
  const [movCantidad, setMovCantidad] = useState(1);
  const [movMotivo, setMovMotivo] = useState('');

  // Form Conteo
  const [cntAlmId, setCntAlmId] = useState('');
  const [cntFecha, setCntFecha] = useState(new Date().toISOString().slice(0, 10));
  const [cntProdId, setCntProdId] = useState('');
  const [cntFisico, setCntFisico] = useState(0);

  const loadAll = async () => {
    setError(null);
    const jobs: Promise<void>[] = [];

    if (hasPermission('INVENTARIO:STOCK:READ')) {
      jobs.push(
        getStock({ page: stockPage, size: 10 }).then((r) => {
          setStocks(r.content);
          setStockTotal(r.totalElements);
          setStockTotalPages(Math.max(1, r.totalPages));
        })
      );
    }
    if (hasPermission('INVENTARIO:MOVIMIENTO:READ')) {
      jobs.push(
        getMovimientos({ page: movPage, size: 10 }).then((r) => {
          setMovs(r.content);
          setMovTotal(r.totalElements);
          setMovTotalPages(Math.max(1, r.totalPages));
        })
      );
    }
    if (hasPermission('INVENTARIO:CONTEO:READ')) {
      jobs.push(
        getConteos({ page: conteoPage, size: 10 }).then((r) => {
          setConteos(r.content);
          setConteoTotal(r.totalElements);
          setConteoTotalPages(Math.max(1, r.totalPages));
        })
      );
    }
    if (hasPermission('INVENTARIO:ALERTA:READ')) {
      jobs.push(
        getAlertas({ page: alertaPage, size: 10 }).then((r) => {
          setAlertas(r.content);
          setAlertaTotal(r.totalElements);
          setAlertaTotalPages(Math.max(1, r.totalPages));
        })
      );
    }
    if (hasPermission('INVENTARIO:ABC:READ')) {
      jobs.push(
        getClasificacionAbc({ page: abcPage, size: 10 }).then((r) => {
          setAbcs(r.content);
          setAbcTotal(r.totalElements);
          setAbcTotalPages(Math.max(1, r.totalPages));
        })
      );
    }
    if (hasPermission('MAESTRA:ALMACEN:READ')) {
      jobs.push(
        getAlmacenes({ size: 100 }).then((r) => {
          const act = r.content.filter((a) => a.activo);
          setAlmacenes(act);
          if (!movAlmId && act.length > 0) setMovAlmId(act[0].id);
          if (!cntAlmId && act.length > 0) setCntAlmId(act[0].id);
        })
      );
    }
    if (hasPermission('MAESTRA:PRODUCTO:READ')) {
      jobs.push(
        getProductos({ size: 100 }).then((r) => {
          const act = r.content.filter((p) => p.activo);
          setProductos(act);
          if (!movProdId && act.length > 0) setMovProdId(act[0].id);
          if (!cntProdId && act.length > 0) setCntProdId(act[0].id);
        })
      );
    }

    const res = await Promise.allSettled(jobs);
    const failed = res.find((x) => x.status === 'rejected');
    if (failed && failed.status === 'rejected') {
      const e = failed.reason as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error parcial al cargar inventario');
    }
  };

  useEffect(() => {
    loadAll();
  }, [stockPage, movPage, conteoPage, alertaPage, abcPage]);

  const handleCrearMovimiento = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setMsg(null);
    try {
      await createMovimiento({
        productoId: movProdId,
        almacenId: movAlmId,
        tipo: movTipo,
        cantidad: Number(movCantidad),
        motivo: movMotivo.trim(),
      });
      setMovMotivo('');
      setMsg('Movimiento registrado correctamente');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al registrar movimiento');
    }
  };

  const handleCrearConteo = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setMsg(null);
    try {
      await createConteo({
        almacenId: cntAlmId,
        fechaProgramada: cntFecha,
        detalles: [{ productoId: cntProdId, stockFisico: Number(cntFisico) }],
      });
      setMsg('Conteo cíclico registrado');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al registrar conteo');
    }
  };

  const handleAjustarConteo = async (id: string) => {
    setError(null);
    try {
      await ajustarConteo(id);
      setMsg('Ajuste aplicado al stock');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al ajustar conteo');
    }
  };

  const handleAtenderAlerta = async (id: string) => {
    setError(null);
    try {
      await atenderAlerta(id);
      setMsg('Alerta marcada como atendida');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al atender alerta');
    }
  };

  const handleRecalcularAbc = async () => {
    setError(null);
    try {
      await recalcularAbc();
      setMsg('Clasificación ABC recalculada');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al recalcular ABC');
    }
  };

  const prodNombre = (id: string) => {
    const p = productos.find((x) => x.id === id);
    return p ? `${p.sku} · ${p.nombre}` : id.slice(0, 8);
  };
  const almNombre = (id: string) => almacenes.find((x) => x.id === id)?.nombre ?? id.slice(0, 8);

  const renderPagination = (page: number, totalPages: number, setPage: (p: number) => void) => (
    <div className="flex items-center justify-end gap-2 mt-3 text-xs text-slate-400">
      <button type="button" disabled={page <= 0} onClick={() => setPage(page - 1)} className="px-2 py-1 rounded bg-slate-800 hover:bg-slate-700 disabled:opacity-40 flex items-center gap-1">
        <ChevronLeft className="w-3.5 h-3.5" /> Anterior
      </button>
      <span>Página {page + 1} de {totalPages}</span>
      <button type="button" disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)} className="px-2 py-1 rounded bg-slate-800 hover:bg-slate-700 disabled:opacity-40 flex items-center gap-1">
        Siguiente <ChevronRight className="w-3.5 h-3.5" />
      </button>
    </div>
  );

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white">Gestión de Inventario</h1>
        <p className="text-sm text-slate-400">Stock por almacén, kardex de movimientos, conteos cíclicos, alertas y clasificación ABC (M4).</p>
      </div>

      {error && <div className="bg-rose-500/10 border border-rose-500/30 text-rose-300 px-4 py-2 rounded-lg text-sm">{error}</div>}
      {msg && <div className="bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 px-4 py-2 rounded-lg text-sm">{msg}</div>}

      <div className="flex flex-wrap gap-2 border-b border-slate-800 pb-3">
        {[
          { id: 'stock', label: `Stock (${stockTotal})`, icon: Boxes },
          { id: 'movimientos', label: `Movimientos (${movTotal})`, icon: ArrowLeftRight },
          { id: 'conteos', label: `Conteos (${conteoTotal})`, icon: ClipboardCheck },
          { id: 'alertas', label: `Alertas (${alertaTotal})`, icon: AlertTriangle },
          { id: 'abc', label: `Clasificación ABC (${abcTotal})`, icon: BarChart3 },
        ].map((t) => {
          const Icon = t.icon;
          const active = tab === t.id;
          return (
            <button
              key={t.id}
              onClick={() => setTab(t.id as Tab)}
              className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition ${
                active ? 'bg-indigo-600 text-white' : 'bg-slate-900 text-slate-400 hover:text-white'
              }`}
            >
              <Icon className="w-4 h-4" />
              {t.label}
            </button>
          );
        })}
      </div>

      {tab === 'stock' && (
        <div className="space-y-4">
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Producto</th>
                  <th className="p-3">Almacén</th>
                  <th className="p-3">Físico</th>
                  <th className="p-3">Reservado</th>
                  <th className="p-3">Disponible</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {stocks.map((s) => (
                  <tr key={s.id} className="hover:bg-slate-800/40">
                    <td className="p-3 text-slate-200">{prodNombre(s.productoId)}</td>
                    <td className="p-3 text-slate-300">{almNombre(s.almacenId)}</td>
                    <td className="p-3 font-medium text-white">{s.cantidadFisica}</td>
                    <td className="p-3 text-amber-300">{s.cantidadReservada}</td>
                    <td className="p-3 text-emerald-300 font-semibold">{s.disponible}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(stockPage, stockTotalPages, setStockPage)}
        </div>
      )}

      {tab === 'movimientos' && (
        <div className="space-y-6">
          {hasPermission('INVENTARIO:MOVIMIENTO:CREATE') && (
            <form onSubmit={handleCrearMovimiento} className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 space-y-3">
              <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Producto</label>
                  <select value={movProdId} onChange={(e) => setMovProdId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    {productos.map((p) => <option key={p.id} value={p.id}>{p.sku} · {p.nombre}</option>)}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Almacén</label>
                  <select value={movAlmId} onChange={(e) => setMovAlmId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    {almacenes.map((a) => <option key={a.id} value={a.id}>{a.nombre}</option>)}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Tipo</label>
                  <select value={movTipo} onChange={(e) => setMovTipo(e.target.value as 'ENTRADA' | 'SALIDA' | 'AJUSTE' | 'SALIDA_DEVOLUCION')} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    <option value="ENTRADA">ENTRADA</option>
                    <option value="SALIDA">SALIDA</option>
                    <option value="AJUSTE">AJUSTE</option>
                    <option value="SALIDA_DEVOLUCION">SALIDA_DEVOLUCION</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Cantidad</label>
                  <input type="number" required value={movCantidad} onChange={(e) => setMovCantidad(Number(e.target.value))} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" />
                </div>
              </div>
              <div className="flex gap-3">
                <input required value={movMotivo} onChange={(e) => setMovMotivo(e.target.value)} placeholder="Motivo del movimiento..." className="flex-1 bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" />
                <button type="submit" className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg text-sm font-medium">
                  <Plus className="w-4 h-4" /> Registrar
                </button>
              </div>
            </form>
          )}

          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Tipo</th>
                  <th className="p-3">Cantidad</th>
                  <th className="p-3">Motivo</th>
                  <th className="p-3">Fecha</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {movs.map((m) => (
                  <tr key={m.id} className="hover:bg-slate-800/40">
                    <td className="p-3 font-mono text-indigo-300">{m.tipo}</td>
                    <td className={`p-3 font-medium ${m.cantidad > 0 ? 'text-emerald-300' : 'text-rose-300'}`}>
                      {m.cantidad > 0 ? `+${m.cantidad}` : m.cantidad}
                    </td>
                    <td className="p-3 text-slate-300">{m.motivo}</td>
                    <td className="p-3 text-slate-400">{new Date(m.fechaMovimiento).toLocaleString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(movPage, movTotalPages, setMovPage)}
        </div>
      )}

      {tab === 'conteos' && (
        <div className="space-y-6">
          {hasPermission('INVENTARIO:CONTEO:CREATE') && (
            <form onSubmit={handleCrearConteo} className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-3 items-end">
              <div>
                <label className="block text-xs text-slate-400 mb-1">Almacén</label>
                <select value={cntAlmId} onChange={(e) => setCntAlmId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                  {almacenes.map((a) => <option key={a.id} value={a.id}>{a.nombre}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-xs text-slate-400 mb-1">Producto</label>
                <select value={cntProdId} onChange={(e) => setCntProdId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                  {productos.map((p) => <option key={p.id} value={p.id}>{p.sku} · {p.nombre}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-xs text-slate-400 mb-1">Stock físico contado</label>
                <input type="number" min={0} value={cntFisico} onChange={(e) => setCntFisico(Number(e.target.value))} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" />
              </div>
              <div className="flex gap-2">
                <input type="date" value={cntFecha} onChange={(e) => setCntFecha(e.target.value)} className="flex-1 bg-slate-950 border border-slate-800 rounded-lg px-2 py-2 text-sm text-white" />
                <button type="submit" className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg text-sm font-medium">Contar</button>
              </div>
            </form>
          )}

          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Almacén</th>
                  <th className="p-3">Fecha</th>
                  <th className="p-3">Detalles</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {conteos.map((c) => (
                  <tr key={c.id} className="hover:bg-slate-800/40">
                    <td className="p-3 text-slate-200">{almNombre(c.almacenId)}</td>
                    <td className="p-3 text-slate-400">{c.fechaProgramada}</td>
                    <td className="p-3 text-slate-300 text-xs">
                      {c.detalles.map((d) => `${prodNombre(d.productoId)}: teór ${d.stockTeorico} / fís ${d.stockFisico} (dif ${d.diferencia})`).join(', ')}
                    </td>
                    <td className="p-3"><span className="px-2 py-0.5 rounded text-xs bg-indigo-500/20 text-indigo-300">{c.estado}</span></td>
                    <td className="p-3">
                      {c.estado === 'EN_PROCESO' && hasPermission('INVENTARIO:CONTEO:UPDATE') && (
                        <button onClick={() => handleAjustarConteo(c.id)} className="px-2.5 py-1 rounded bg-emerald-500/20 text-emerald-300 hover:bg-emerald-500/30 text-xs">
                          Aplicar ajuste
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(conteoPage, conteoTotalPages, setConteoPage)}
        </div>
      )}

      {tab === 'alertas' && (
        <div className="space-y-4">
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Producto</th>
                  <th className="p-3">Almacén</th>
                  <th className="p-3">Tipo</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {alertas.map((a) => (
                  <tr key={a.id} className="hover:bg-slate-800/40">
                    <td className="p-3 text-slate-200">{prodNombre(a.productoId)}</td>
                    <td className="p-3 text-slate-300">{almNombre(a.almacenId)}</td>
                    <td className="p-3 text-amber-300">{a.tipoAlerta}</td>
                    <td className="p-3">{a.atendida ? <span className="text-emerald-400 text-xs">Atendida</span> : <span className="text-rose-400 text-xs">Pendiente</span>}</td>
                    <td className="p-3">
                      {!a.atendida && hasPermission('INVENTARIO:ALERTA:UPDATE') && (
                        <button onClick={() => handleAtenderAlerta(a.id)} className="p-1.5 rounded bg-emerald-500/20 text-emerald-300 hover:bg-emerald-500/30" title="Marcar atendida">
                          <Check className="w-4 h-4" />
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(alertaPage, alertaTotalPages, setAlertaPage)}
        </div>
      )}

      {tab === 'abc' && (
        <div className="space-y-4">
          {hasPermission('INVENTARIO:ABC:CREATE') && (
            <div className="flex justify-end">
              <button onClick={handleRecalcularAbc} className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg text-sm font-medium">
                <RefreshCw className="w-4 h-4" /> Recalcular ABC
              </button>
            </div>
          )}
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Producto</th>
                  <th className="p-3">Categoría</th>
                  <th className="p-3">Valor consumo</th>
                  <th className="p-3">Rotación</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {abcs.map((a) => (
                  <tr key={a.id} className="hover:bg-slate-800/40">
                    <td className="p-3 text-slate-200">{prodNombre(a.productoId)}</td>
                    <td className="p-3"><span className="px-2 py-0.5 rounded text-xs font-bold bg-indigo-500/20 text-indigo-300">{a.categoriaAbc}</span></td>
                    <td className="p-3 text-emerald-300">${Number(a.valorConsumoAnual).toLocaleString('es-MX', { minimumFractionDigits: 2 })}</td>
                    <td className="p-3 text-slate-400">{a.indiceRotacion}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(abcPage, abcTotalPages, setAbcPage)}
        </div>
      )}
    </div>
  );
}
