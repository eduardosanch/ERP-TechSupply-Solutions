import { useEffect, useState } from 'react';
import { ClipboardList, ShoppingCart, PackageCheck, Receipt, Plus, Check, X, Ban, Trash2, Search, ChevronLeft, ChevronRight, History } from 'lucide-react';
import {
  type RequisicionCompra,
  type OrdenCompra,
  type RecepcionBienes,
  type CuentaPorPagar,
  type HistorialPrecioProveedor,
  getRequisiciones,
  createRequisicion,
  aprobarRequisicion,
  rechazarRequisicion,
  getOrdenesCompra,
  createOrdenCompra,
  cancelarOrdenCompra,
  getRecepciones,
  createRecepcion,
  getCuentasPorPagar,
  getHistorialPrecios,
} from '../api/compras';
import {
  type Departamento,
  type Almacen,
  type Proveedor,
  type Producto,
  getDepartamentos,
  getAlmacenes,
  getProveedores,
  getProductos,
} from '../api/maestra';
import { useAuth } from '../context/AuthContext';

type Tab = 'requisiciones' | 'ordenes' | 'recepciones' | 'cxp';

export default function ComprasPage() {
  const { hasPermission } = useAuth();
  const [tab, setTab] = useState<Tab>('requisiciones');

  const [requisiciones, setRequisiciones] = useState<RequisicionCompra[]>([]);
  const [reqTotal, setReqTotal] = useState(0);
  const [reqPage, setReqPage] = useState(0);
  const [reqTotalPages, setReqTotalPages] = useState(1);

  const [ordenes, setOrdenes] = useState<OrdenCompra[]>([]);
  const [ocTotal, setOcTotal] = useState(0);
  const [ocPage, setOcPage] = useState(0);
  const [ocTotalPages, setOcTotalPages] = useState(1);

  const [recepciones, setRecepciones] = useState<RecepcionBienes[]>([]);
  const [recTotal, setRecTotal] = useState(0);
  const [recPage, setRecPage] = useState(0);
  const [recTotalPages, setRecTotalPages] = useState(1);

  const [cxps, setCxps] = useState<CuentaPorPagar[]>([]);
  const [cxpTotal, setCxpTotal] = useState(0);
  const [cxpPage, setCxpPage] = useState(0);
  const [cxpTotalPages, setCxpTotalPages] = useState(1);

  const [search, setSearch] = useState('');

  const [deptos, setDeptos] = useState<Departamento[]>([]);
  const [almacenes, setAlmacenes] = useState<Almacen[]>([]);
  const [proveedores, setProveedores] = useState<Proveedor[]>([]);
  const [productos, setProductos] = useState<Producto[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  // Formulario Requisición
  const [reqDeptoId, setReqDeptoId] = useState('');
  const [reqAlmacenId, setReqAlmacenId] = useState('');
  const [reqJustificacion, setReqJustificacion] = useState('');
  const [reqItems, setReqItems] = useState<{ productoId: string; cantidadSolicitada: number }[]>([
    { productoId: '', cantidadSolicitada: 1 },
  ]);

  // Formulario Orden de Compra (H06: requisicionId obligatoria)
  const [ocReqId, setOcReqId] = useState('');
  const [ocProvId, setOcProvId] = useState('');
  const [ocFechaEntrega, setOcFechaEntrega] = useState(
    new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10)
  );
  const [ocItems, setOcItems] = useState<{ productoId: string; cantidad: number; precioUnitario: number }[]>([]);
  const [historialPrecios, setHistorialPrecios] = useState<HistorialPrecioProveedor[] | null>(null);

  // Modal Recepción Idempotente (H05: key persistente entre reintentos)
  const [recOc, setRecOc] = useState<OrdenCompra | null>(null);
  const [recIdempotencyKey, setRecIdempotencyKey] = useState('');
  const [recAlmacenId, setRecAlmacenId] = useState('');
  const [recObs, setRecObs] = useState('');
  const [recDetalles, setRecDetalles] = useState<
    { detalleOrdenCompraId: string; productoId: string; max: number; aceptada: number; rechazada: number; precio: number }[]
  >([]);

  const loadAll = async () => {
    setError(null);
    const jobs: Promise<void>[] = [];

    if (hasPermission('COMPRAS:REQUISICION:READ')) {
      jobs.push(
        getRequisiciones({ page: reqPage, size: 10, search }).then((res) => {
          setRequisiciones(res.content);
          setReqTotal(res.totalElements);
          setReqTotalPages(Math.max(1, res.totalPages));
        })
      );
    }
    if (hasPermission('COMPRAS:ORDEN:READ')) {
      jobs.push(
        getOrdenesCompra({ page: ocPage, size: 10, search }).then((res) => {
          setOrdenes(res.content);
          setOcTotal(res.totalElements);
          setOcTotalPages(Math.max(1, res.totalPages));
        })
      );
    }
    if (hasPermission('COMPRAS:RECEPCION:READ')) {
      jobs.push(
        getRecepciones({ page: recPage, size: 10, search }).then((res) => {
          setRecepciones(res.content);
          setRecTotal(res.totalElements);
          setRecTotalPages(Math.max(1, res.totalPages));
        })
      );
    }
    if (hasPermission('COMPRAS:CXP:READ')) {
      jobs.push(
        getCuentasPorPagar({ page: cxpPage, size: 10 }).then((res) => {
          setCxps(res.content);
          setCxpTotal(res.totalElements);
          setCxpTotalPages(Math.max(1, res.totalPages));
        })
      );
    }
    if (hasPermission('MAESTRA:ORGANIZACION:READ')) {
      jobs.push(
        getDepartamentos({ size: 100 }).then((res) => {
          setDeptos(res.content.filter((d) => d.activo));
          if (!reqDeptoId && res.content.length > 0) setReqDeptoId(res.content[0].id);
        }),
        getAlmacenes({ size: 100 }).then((res) => {
          setAlmacenes(res.content.filter((a) => a.activo));
          if (!recAlmacenId && res.content.length > 0) setRecAlmacenId(res.content[0].id);
        })
      );
    }
    if (hasPermission('MAESTRA:CATALOGO:READ')) {
      jobs.push(
        getProveedores({ size: 100 }).then((res) => {
          setProveedores(res.content.filter((p) => p.activo));
          if (!ocProvId && res.content.length > 0) setOcProvId(res.content[0].id);
        }),
        getProductos({ size: 100 }).then((res) => {
          const activos = res.content.filter((p) => p.activo);
          setProductos(activos);
          if (activos.length > 0 && reqItems[0]?.productoId === '') {
            setReqItems([{ productoId: activos[0].id, cantidadSolicitada: 1 }]);
          }
        })
      );
    }

    const results = await Promise.allSettled(jobs);
    const failed = results.find((r) => r.status === 'rejected');
    if (failed && failed.status === 'rejected') {
      const e = failed.reason as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error parcial al cargar datos de compras');
    }
  };

  useEffect(() => {
    loadAll();
  }, [reqPage, ocPage, recPage, cxpPage]);

  const handleSelectRequisicionParaOc = (id: string) => {
    setOcReqId(id);
    setHistorialPrecios(null);
    const rq = requisiciones.find((r) => r.id === id);
    if (!rq) {
      setOcItems([]);
      return;
    }
    setOcItems(
      rq.detalles.map((d) => {
        const prod = productos.find((p) => p.id === d.productoId);
        return {
          productoId: d.productoId,
          cantidad: d.cantidadSolicitada,
          precioUnitario: prod?.precioCompraBase ?? 100,
        };
      })
    );
  };

  const handleCrearRequisicion = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setMsg(null);
    try {
      await createRequisicion({
        departamentoId: reqDeptoId,
        almacenId: reqAlmacenId || null,
        origen: 'MANUAL',
        justificacion: reqJustificacion.trim(),
        detalles: reqItems,
      });
      setReqJustificacion('');
      setMsg('Requisición creada correctamente');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al crear requisición');
    }
  };

  const handleAprobar = async (id: string) => {
    setError(null);
    try {
      await aprobarRequisicion(id);
      setMsg('Requisición aprobada');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al aprobar');
    }
  };

  const handleRechazar = async (id: string) => {
    const motivo = window.prompt('Motivo de rechazo:');
    if (!motivo || !motivo.trim()) return;
    setError(null);
    try {
      await rechazarRequisicion(id, motivo.trim());
      setMsg('Requisición rechazada');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al rechazar');
    }
  };

  const handleCrearOrden = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setMsg(null);
    if (!ocReqId) {
      setError('Debes seleccionar una requisición aprobada');
      return;
    }
    try {
      await createOrdenCompra({
        requisicionId: ocReqId,
        proveedorId: ocProvId,
        fechaEntregaEsperada: ocFechaEntrega,
        detalles: ocItems,
      });
      setOcReqId('');
      setOcItems([]);
      setMsg('Orden de compra emitida');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al emitir orden de compra');
    }
  };

  const handleConsultarHistorial = async (productoId: string) => {
    if (!ocProvId || !productoId) return;
    setError(null);
    try {
      const data = await getHistorialPrecios(ocProvId, productoId);
      setHistorialPrecios(data);
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al consultar historial de precios');
    }
  };

  const handleCancelarOrden = async (id: string) => {
    if (!window.confirm('¿Cancelar esta orden de compra?')) return;
    setError(null);
    try {
      await cancelarOrdenCompra(id);
      setMsg('Orden cancelada');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al cancelar orden');
    }
  };

  const abrirRecepcion = (oc: OrdenCompra) => {
    setRecOc(oc);
    setRecIdempotencyKey(crypto.randomUUID());
    setRecObs('');
    setRecDetalles(
      oc.detalles.map((d) => ({
        detalleOrdenCompraId: d.id,
        productoId: d.productoId,
        max: d.cantidad,
        aceptada: d.cantidad,
        rechazada: 0,
        precio: d.precioUnitario,
      }))
    );
  };

  const handleRegistrarRecepcion = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!recOc) return;
    setError(null);
    setMsg(null);
    try {
      await createRecepcion({
        ordenCompraId: recOc.id,
        almacenId: recAlmacenId,
        idempotencyKey: recIdempotencyKey,
        observaciones: recObs || undefined,
        detalles: recDetalles.map((d) => ({
          detalleOrdenCompraId: d.detalleOrdenCompraId,
          cantidadAceptada: d.aceptada,
          cantidadRechazada: d.rechazada,
          precioVerificado: d.precio,
        })),
      });
      setRecOc(null);
      setRecIdempotencyKey('');
      setMsg('Recepción registrada y Cuenta por Pagar generada');
      await loadAll();
    } catch (err: unknown) {
      const e = err as { response?: { data?: { message?: string } } };
      setError(e?.response?.data?.message || 'Error al registrar recepción (puedes reintentar con la misma clave)');
    }
  };

  const prodNombre = (id: string) => {
    const p = productos.find((x) => x.id === id);
    return p ? `${p.sku} · ${p.nombre}` : id.slice(0, 8);
  };
  const provNombre = (id: string) => proveedores.find((x) => x.id === id)?.razonSocial ?? id.slice(0, 8);
  const deptoNombre = (id: string) => deptos.find((x) => x.id === id)?.nombre ?? id.slice(0, 8);
  const almNombre = (id: string) => almacenes.find((x) => x.id === id)?.nombre ?? id.slice(0, 8);

  const badge = (estado: string) => {
    const map: Record<string, string> = {
      PENDIENTE: 'bg-amber-500/20 text-amber-300',
      APROBADA: 'bg-emerald-500/20 text-emerald-300',
      RECHAZADA: 'bg-rose-500/20 text-rose-300',
      CONVERTIDA: 'bg-indigo-500/20 text-indigo-300',
      EMITIDA: 'bg-sky-500/20 text-sky-300',
      PARCIALMENTE_RECIBIDA: 'bg-amber-500/20 text-amber-300',
      RECIBIDA: 'bg-emerald-500/20 text-emerald-300',
      CANCELADA: 'bg-rose-500/20 text-rose-300',
      ACEPTADA: 'bg-emerald-500/20 text-emerald-300',
      PARCIAL: 'bg-amber-500/20 text-amber-300',
      RECHAZADA_MUELLE: 'bg-rose-500/20 text-rose-300',
      PAGADA: 'bg-emerald-500/20 text-emerald-300',
    };
    return `px-2 py-0.5 rounded text-xs font-medium ${map[estado] || 'bg-slate-700 text-slate-300'}`;
  };

  const renderPagination = (page: number, totalPages: number, setPage: (p: number) => void) => (
    <div className="flex items-center justify-end gap-2 mt-3 text-xs text-slate-400">
      <button
        type="button"
        disabled={page <= 0}
        onClick={() => setPage(page - 1)}
        className="px-2 py-1 rounded bg-slate-800 hover:bg-slate-700 disabled:opacity-40 flex items-center gap-1"
      >
        <ChevronLeft className="w-3.5 h-3.5" /> Anterior
      </button>
      <span>
        Página {page + 1} de {totalPages}
      </span>
      <button
        type="button"
        disabled={page + 1 >= totalPages}
        onClick={() => setPage(page + 1)}
        className="px-2 py-1 rounded bg-slate-800 hover:bg-slate-700 disabled:opacity-40 flex items-center gap-1"
      >
        Siguiente <ChevronRight className="w-3.5 h-3.5" />
      </button>
    </div>
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Gestión de Compras</h1>
          <p className="text-sm text-slate-400">Requisiciones, órdenes de compra, recepciones idempotentes y cuentas por pagar (M3).</p>
        </div>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            setReqPage(0);
            setOcPage(0);
            setRecPage(0);
            setCxpPage(0);
            loadAll();
          }}
          className="flex items-center gap-2"
        >
          <div className="relative">
            <Search className="w-4 h-4 text-slate-400 absolute left-2.5 top-2.5" />
            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Buscar por folio o estado..."
              className="bg-slate-900 border border-slate-700 rounded-lg pl-8 pr-3 py-1.5 text-sm text-white"
            />
          </div>
          <button type="submit" className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-200 text-sm">
            Filtrar
          </button>
        </form>
      </div>

      {error && <div className="bg-rose-500/10 border border-rose-500/30 text-rose-300 px-4 py-2 rounded-lg text-sm">{error}</div>}
      {msg && <div className="bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 px-4 py-2 rounded-lg text-sm">{msg}</div>}

      <div className="flex flex-wrap gap-2 border-b border-slate-800 pb-3">
        {[
          { id: 'requisiciones', label: `Requisiciones (${reqTotal})`, icon: ClipboardList },
          { id: 'ordenes', label: `Órdenes (${ocTotal})`, icon: ShoppingCart },
          { id: 'recepciones', label: `Recepciones (${recTotal})`, icon: PackageCheck },
          { id: 'cxp', label: `Cuentas por Pagar (${cxpTotal})`, icon: Receipt },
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

      {tab === 'requisiciones' && (
        <div className="space-y-6">
          {hasPermission('COMPRAS:REQUISICION:CREATE') && (
            <form onSubmit={handleCrearRequisicion} className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 space-y-3">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Departamento</label>
                  <select value={reqDeptoId} onChange={(e) => setReqDeptoId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    {deptos.map((d) => <option key={d.id} value={d.id}>{d.nombre}</option>)}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Almacén destino (opcional)</label>
                  <select value={reqAlmacenId} onChange={(e) => setReqAlmacenId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    <option value="">Sin especificar</option>
                    {almacenes.map((a) => <option key={a.id} value={a.id}>{a.nombre}</option>)}
                  </select>
                </div>
                <div className="flex items-end">
                  <button type="button" onClick={() => setReqItems([...reqItems, { productoId: productos[0]?.id || '', cantidadSolicitada: 1 }])} className="px-3 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 rounded-lg text-xs">
                    + Agregar línea
                  </button>
                </div>
              </div>

              <div>
                <label className="block text-xs text-slate-400 mb-1">Justificación</label>
                <input
                  required
                  value={reqJustificacion}
                  onChange={(e) => setReqJustificacion(e.target.value)}
                  placeholder="Motivo operativo o proyecto que requiere el material..."
                  className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white"
                />
              </div>

              {reqItems.map((it, idx) => (
                <div key={idx} className="flex gap-2 items-center">
                  <select value={it.productoId} onChange={(e) => setReqItems(reqItems.map((x, i) => i === idx ? { ...x, productoId: e.target.value } : x))} className="flex-1 bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    {productos.map((p) => <option key={p.id} value={p.id}>{p.sku} · {p.nombre}</option>)}
                  </select>
                  <input type="number" min={1} value={it.cantidadSolicitada} onChange={(e) => setReqItems(reqItems.map((x, i) => i === idx ? { ...x, cantidadSolicitada: Number(e.target.value) } : x))} className="w-28 bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" />
                  {reqItems.length > 1 && (
                    <button type="button" onClick={() => setReqItems(reqItems.filter((_, i) => i !== idx))} className="p-2 text-rose-400 hover:bg-rose-500/10 rounded-lg">
                      <Trash2 className="w-4 h-4" />
                    </button>
                  )}
                </div>
              ))}
              <button type="submit" className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg text-sm font-medium">
                <Plus className="w-4 h-4" /> Crear requisición
              </button>
            </form>
          )}

          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Folio</th>
                  <th className="p-3">Departamento</th>
                  <th className="p-3">Justificación</th>
                  <th className="p-3">Partidas</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {requisiciones.map((r) => (
                  <tr key={r.id} className="hover:bg-slate-800/40">
                    <td className="p-3 font-mono text-indigo-300">{r.folio}</td>
                    <td className="p-3 text-slate-200">{deptoNombre(r.departamentoId)}</td>
                    <td className="p-3 text-slate-400 max-w-xs truncate" title={r.justificacion || ''}>{r.justificacion || '—'}</td>
                    <td className="p-3 text-slate-300">{r.detalles.length} prod.</td>
                    <td className="p-3"><span className={badge(r.estado)}>{r.estado}</span></td>
                    <td className="p-3 flex gap-2">
                      {r.estado === 'PENDIENTE' && hasPermission('COMPRAS:REQUISICION:APPROVE') && (
                        <>
                          <button onClick={() => handleAprobar(r.id)} title="Aprobar" className="p-1.5 rounded bg-emerald-500/20 text-emerald-300 hover:bg-emerald-500/30"><Check className="w-4 h-4" /></button>
                          <button onClick={() => handleRechazar(r.id)} title="Rechazar" className="p-1.5 rounded bg-rose-500/20 text-rose-300 hover:bg-rose-500/30"><X className="w-4 h-4" /></button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(reqPage, reqTotalPages, setReqPage)}
        </div>
      )}

      {tab === 'ordenes' && (
        <div className="space-y-6">
          {hasPermission('COMPRAS:ORDEN:CREATE') && (
            <form onSubmit={handleCrearOrden} className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 space-y-3">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Requisición aprobada (obligatoria)</label>
                  <select required value={ocReqId} onChange={(e) => handleSelectRequisicionParaOc(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    <option value="">Selecciona una requisición aprobada...</option>
                    {requisiciones.filter((r) => r.estado === 'APROBADA').map((r) => <option key={r.id} value={r.id}>{r.folio}</option>)}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Proveedor</label>
                  <select value={ocProvId} onChange={(e) => setOcProvId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                    {proveedores.map((p) => <option key={p.id} value={p.id}>{p.razonSocial}</option>)}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Entrega esperada</label>
                  <input type="date" value={ocFechaEntrega} onChange={(e) => setOcFechaEntrega(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" />
                </div>
              </div>
              {ocItems.map((it, idx) => (
                <div key={idx} className="flex flex-wrap gap-2 items-center">
                  <div className="flex-1 bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-slate-200">
                    {prodNombre(it.productoId)}
                  </div>
                  <input type="number" min={1} value={it.cantidad} onChange={(e) => setOcItems(ocItems.map((x, i) => i === idx ? { ...x, cantidad: Number(e.target.value) } : x))} className="w-24 bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" title="Cantidad" />
                  <input type="number" step="0.01" min={0.01} value={it.precioUnitario} onChange={(e) => setOcItems(ocItems.map((x, i) => i === idx ? { ...x, precioUnitario: Number(e.target.value) } : x))} className="w-32 bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" title="Precio unitario" />
                  <button type="button" onClick={() => handleConsultarHistorial(it.productoId)} className="px-2.5 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 rounded-lg text-xs inline-flex items-center gap-1" title="Consultar historial de precios">
                    <History className="w-3.5 h-3.5" /> Historial
                  </button>
                </div>
              ))}
              {historialPrecios && (
                <div className="bg-slate-950 border border-slate-800 rounded-lg p-3 text-xs text-slate-300">
                  <div className="font-semibold text-indigo-300 mb-1">Historial de precios con este proveedor:</div>
                  {historialPrecios.length === 0 ? (
                    <span className="text-slate-500">Sin registros previos para este producto y proveedor.</span>
                  ) : (
                    <ul className="space-y-0.5">
                      {historialPrecios.slice(0, 5).map((h) => (
                        <li key={h.id}>{h.fechaVigencia}: ${Number(h.precio).toFixed(2)}</li>
                      ))}
                    </ul>
                  )}
                </div>
              )}
              <button type="submit" disabled={!ocReqId || ocItems.length === 0} className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-40 text-white rounded-lg text-sm font-medium">
                <Plus className="w-4 h-4" /> Emitir orden de compra
              </button>
            </form>
          )}

          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Folio</th>
                  <th className="p-3">Proveedor</th>
                  <th className="p-3">Entrega esp.</th>
                  <th className="p-3">Total</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {ordenes.map((o) => (
                  <tr key={o.id} className="hover:bg-slate-800/40">
                    <td className="p-3 font-mono text-indigo-300">{o.folio}</td>
                    <td className="p-3 text-slate-200">{provNombre(o.proveedorId)}</td>
                    <td className="p-3 text-slate-400">{o.fechaEntregaEsperada}</td>
                    <td className="p-3 text-emerald-300 font-medium">${o.total.toLocaleString('es-MX', { minimumFractionDigits: 2 })}</td>
                    <td className="p-3"><span className={badge(o.estado)}>{o.estado}</span></td>
                    <td className="p-3 flex gap-2">
                      {(o.estado === 'EMITIDA' || o.estado === 'PARCIALMENTE_RECIBIDA') && hasPermission('COMPRAS:RECEPCION:CREATE') && (
                        <button onClick={() => abrirRecepcion(o)} className="px-2.5 py-1 rounded bg-indigo-500/20 text-indigo-300 hover:bg-indigo-500/30 text-xs">Recibir</button>
                      )}
                      {o.estado === 'EMITIDA' && hasPermission('COMPRAS:ORDEN:DELETE') && (
                        <button onClick={() => handleCancelarOrden(o.id)} title="Cancelar OC" className="p-1.5 rounded bg-rose-500/20 text-rose-300 hover:bg-rose-500/30"><Ban className="w-3.5 h-3.5" /></button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(ocPage, ocTotalPages, setOcPage)}
        </div>
      )}

      {tab === 'recepciones' && (
        <div className="space-y-4">
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Folio</th>
                  <th className="p-3">Orden de compra</th>
                  <th className="p-3">Almacén</th>
                  <th className="p-3">Calidad</th>
                  <th className="p-3">Fecha</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {recepciones.map((r) => (
                  <tr key={r.id} className="hover:bg-slate-800/40">
                    <td className="p-3 font-mono text-indigo-300">{r.folio}</td>
                    <td className="p-3 text-slate-200">{ordenes.find((o) => o.id === r.ordenCompraId)?.folio ?? r.ordenCompraId.slice(0, 8)}</td>
                    <td className="p-3 text-slate-300">{almNombre(r.almacenId)}</td>
                    <td className="p-3"><span className={badge(r.estadoCalidad)}>{r.estadoCalidad}</span></td>
                    <td className="p-3 text-slate-400">{new Date(r.fechaRecepcion).toLocaleString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(recPage, recTotalPages, setRecPage)}
        </div>
      )}

      {tab === 'cxp' && (
        <div className="space-y-4">
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-900 text-slate-400 border-b border-slate-800">
                <tr>
                  <th className="p-3">Proveedor</th>
                  <th className="p-3">Monto</th>
                  <th className="p-3">Saldo pendiente</th>
                  <th className="p-3">Vencimiento</th>
                  <th className="p-3">Estado</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {cxps.map((c) => (
                  <tr key={c.id} className="hover:bg-slate-800/40">
                    <td className="p-3 text-slate-200">{provNombre(c.proveedorId)}</td>
                    <td className="p-3 text-slate-200">${c.monto.toLocaleString('es-MX', { minimumFractionDigits: 2 })}</td>
                    <td className="p-3 text-amber-300 font-medium">${c.saldoPendiente.toLocaleString('es-MX', { minimumFractionDigits: 2 })}</td>
                    <td className="p-3 text-slate-400">{c.fechaVencimiento}</td>
                    <td className="p-3"><span className={badge(c.estado)}>{c.estado}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {renderPagination(cxpPage, cxpTotalPages, setCxpPage)}
        </div>
      )}

      {recOc && (
        <div className="fixed inset-0 bg-black/70 flex items-center justify-center p-4 z-50">
          <form onSubmit={handleRegistrarRecepcion} className="bg-slate-900 border border-slate-700 rounded-xl p-6 max-w-2xl w-full space-y-4">
            <h2 className="text-lg font-semibold text-white">Registrar recepción · {recOc.folio}</h2>
            <div className="text-[11px] font-mono text-slate-500">Idempotency-Key: {recIdempotencyKey}</div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <div>
                <label className="block text-xs text-slate-400 mb-1">Almacén</label>
                <select value={recAlmacenId} onChange={(e) => setRecAlmacenId(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white">
                  {almacenes.map((a) => <option key={a.id} value={a.id}>{a.nombre}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-xs text-slate-400 mb-1">Observaciones</label>
                <input value={recObs} onChange={(e) => setRecObs(e.target.value)} className="w-full bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white" placeholder="Opcional" />
              </div>
            </div>
            <div className="space-y-2 max-h-60 overflow-y-auto">
              {recDetalles.map((d, idx) => (
                <div key={d.detalleOrdenCompraId} className="grid grid-cols-4 gap-2 items-center bg-slate-950 p-2 rounded-lg text-xs">
                  <div className="text-slate-300 truncate">{prodNombre(d.productoId)}</div>
                  <div>
                    <span className="text-slate-500 block">Aceptada</span>
                    <input type="number" min={0} max={d.max} value={d.aceptada} onChange={(e) => setRecDetalles(recDetalles.map((x, i) => i === idx ? { ...x, aceptada: Number(e.target.value) } : x))} className="w-full bg-slate-900 border border-slate-800 rounded px-2 py-1 text-white" />
                  </div>
                  <div>
                    <span className="text-slate-500 block">Rechazada</span>
                    <input type="number" min={0} max={d.max} value={d.rechazada} onChange={(e) => setRecDetalles(recDetalles.map((x, i) => i === idx ? { ...x, rechazada: Number(e.target.value) } : x))} className="w-full bg-slate-900 border border-slate-800 rounded px-2 py-1 text-white" />
                  </div>
                  <div>
                    <span className="text-slate-500 block">Precio verif.</span>
                    <input type="number" step="0.01" value={d.precio} onChange={(e) => setRecDetalles(recDetalles.map((x, i) => i === idx ? { ...x, precio: Number(e.target.value) } : x))} className="w-full bg-slate-900 border border-slate-800 rounded px-2 py-1 text-white" />
                  </div>
                </div>
              ))}
            </div>
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => {
                  setRecOc(null);
                  setRecIdempotencyKey('');
                }}
                className="px-4 py-2 bg-slate-800 text-slate-300 rounded-lg text-sm"
              >
                Cancelar
              </button>
              <button type="submit" className="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium">Confirmar recepción</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
