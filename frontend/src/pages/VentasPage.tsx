import { useEffect, useState } from 'react';
import {
  FileText, ShoppingBag, Truck, Receipt, CreditCard, Plus, X, Ban
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import {
  getAlmacenes, getClientes, getProductos,
  type Almacen, type Cliente, type Producto
} from '../api/maestra';
import {
  getCotizaciones, createCotizacion, cancelarCotizacion,
  getOrdenesVenta, createOrdenVenta, cancelarOrdenVenta,
  getRemisiones, createRemision, getEnvios, updateEnvio,
  getFacturas, emitirFactura, getPagosCliente, registrarPagoCliente,
  type Cotizacion, type OrdenVenta, type Remision, type EnvioTransportista,
  type Factura, type PagoCliente
} from '../api/ventas';

type Tab = 'ordenes' | 'cotizaciones' | 'despachos' | 'facturas' | 'pagos';

const genKey = (prefix: string) =>
  `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;

export default function VentasPage() {
  const { hasPermission } = useAuth();
  const [tab, setTab] = useState<Tab>('ordenes');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  const [clientes, setClientes] = useState<Cliente[]>([]);
  const [almacenes, setAlmacenes] = useState<Almacen[]>([]);
  const [productos, setProductos] = useState<Producto[]>([]);

  const [ordenes, setOrdenes] = useState<OrdenVenta[]>([]);
  const [cotizaciones, setCotizaciones] = useState<Cotizacion[]>([]);
  const [remisiones, setRemisiones] = useState<Remision[]>([]);
  const [envios, setEnvios] = useState<EnvioTransportista[]>([]);
  const [facturas, setFacturas] = useState<Factura[]>([]);
  const [pagos, setPagos] = useState<PagoCliente[]>([]);

  const [error, setError] = useState('');
  const [ok, setOk] = useState('');

  // Form Orden
  const [showOrdenForm, setShowOrdenForm] = useState(false);
  const [ovClienteId, setOvClienteId] = useState('');
  const [ovAlmacenId, setOvAlmacenId] = useState('');
  const [ovCanal, setOvCanal] = useState<'OFICINA_COMERCIAL' | 'PORTAL_WEB'>('OFICINA_COMERCIAL');
  const [ovCondicion, setOvCondicion] = useState<'CONTADO' | 'CREDITO'>('CONTADO');
  const [ovProductoId, setOvProductoId] = useState('');
  const [ovCantidad, setOvCantidad] = useState(1);
  const [ovDescuento, setOvDescuento] = useState(0);
  const [ovKey, setOvKey] = useState(() => genKey('ov'));

  // Form Cotizacion
  const [showCotForm, setShowCotForm] = useState(false);
  const [cotClienteId, setCotClienteId] = useState('');
  const [cotVigencia, setCotVigencia] = useState(() =>
    new Date(Date.now() + 7 * 86400000).toISOString().slice(0, 10)
  );
  const [cotProductoId, setCotProductoId] = useState('');
  const [cotCantidad, setCotCantidad] = useState(1);
  const [cotDescuento, setCotDescuento] = useState(0);

  // Form Remision
  const [showRemForm, setShowRemForm] = useState(false);
  const [remOrdenId, setRemOrdenId] = useState('');
  const [remTransportista, setRemTransportista] = useState('DHL Express');
  const [remGuia, setRemGuia] = useState('');

  // Form Pago
  const [showPagoForm, setShowPagoForm] = useState(false);
  const [pagoFacturaId, setPagoFacturaId] = useState('');
  const [pagoMonto, setPagoMonto] = useState(0);
  const [pagoMetodo, setPagoMetodo] = useState('TRANSFERENCIA');
  const [pagoRef, setPagoRef] = useState('');
  const [pagoKey, setPagoKey] = useState(() => genKey('pago'));

  const clienteNombre = (id: string) => clientes.find((c) => c.id === id)?.razonSocial ?? id.slice(0, 8);
  const almacenNombre = (id: string) => almacenes.find((a) => a.id === id)?.nombre ?? id.slice(0, 8);
  const ordenFolio = (id: string) => ordenes.find((o) => o.id === id)?.folio ?? id.slice(0, 8);
  const facturaFolio = (id: string) => facturas.find((f) => f.id === id)?.folioInterno ?? id.slice(0, 8);

  const loadCatalogs = async () => {
    const tasks: Promise<void>[] = [];
    if (hasPermission('MAESTRA:CLIENTE:READ')) {
      tasks.push(getClientes({ page: 0, size: 100 }).then((r) => setClientes(r.content)));
    }
    if (hasPermission('MAESTRA:ALMACEN:READ')) {
      tasks.push(getAlmacenes({ page: 0, size: 100 }).then((r) => setAlmacenes(r.content)));
    }
    if (hasPermission('MAESTRA:PRODUCTO:READ')) {
      tasks.push(getProductos({ page: 0, size: 100 }).then((r) => setProductos(r.content)));
    }
    await Promise.allSettled(tasks);
  };

  const loadTabData = async (currentTab: Tab, currentPage: number) => {
    setError('');
    try {
      if (currentTab === 'ordenes' && hasPermission('VENTAS:ORDEN:READ')) {
        const res = await getOrdenesVenta({ page: currentPage, size: 10 });
        setOrdenes(res.content);
        setTotalPages(Math.max(1, res.totalPages));
      } else if (currentTab === 'cotizaciones' && hasPermission('VENTAS:COTIZACION:READ')) {
        const res = await getCotizaciones({ page: currentPage, size: 10 });
        setCotizaciones(res.content);
        setTotalPages(Math.max(1, res.totalPages));
      } else if (currentTab === 'despachos') {
        const tasks: Promise<unknown>[] = [];
        if (hasPermission('VENTAS:REMISION:READ')) {
          tasks.push(getRemisiones({ page: currentPage, size: 10 }).then((r) => {
            setRemisiones(r.content);
            setTotalPages(Math.max(1, r.totalPages));
          }));
        }
        if (hasPermission('VENTAS:ENVIO:READ')) {
          tasks.push(getEnvios({ page: 0, size: 20 }).then((r) => setEnvios(r.content)));
        }
        if (hasPermission('VENTAS:ORDEN:READ')) {
          tasks.push(getOrdenesVenta({ page: 0, size: 50 }).then((r) => setOrdenes(r.content)));
        }
        await Promise.allSettled(tasks);
      } else if (currentTab === 'facturas' && hasPermission('VENTAS:FACTURA:READ')) {
        const [facRes] = await Promise.all([
          getFacturas({ page: currentPage, size: 10 }),
          hasPermission('VENTAS:ORDEN:READ')
            ? getOrdenesVenta({ page: 0, size: 50 }).then((r) => setOrdenes(r.content))
            : Promise.resolve(),
        ]);
        setFacturas(facRes.content);
        setTotalPages(Math.max(1, facRes.totalPages));
      } else if (currentTab === 'pagos' && hasPermission('VENTAS:PAGO:READ')) {
        const [pagRes] = await Promise.all([
          getPagosCliente({ page: currentPage, size: 10 }),
          hasPermission('VENTAS:FACTURA:READ')
            ? getFacturas({ page: 0, size: 50 }).then((r) => setFacturas(r.content))
            : Promise.resolve(),
        ]);
        setPagos(pagRes.content);
        setTotalPages(Math.max(1, pagRes.totalPages));
      }
    } catch (e: unknown) {
      const msg = (e as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'Error al cargar información de ventas');
    }
  };

  useEffect(() => {
    void loadCatalogs();
  }, []);

  useEffect(() => {
    void loadTabData(tab, page);
  }, [tab, page]);

  const handleCrearOrden = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      const created = await createOrdenVenta({
        clienteId: ovClienteId,
        almacenId: ovAlmacenId,
        canal: ovCanal,
        condicionPago: ovCondicion,
        descuentoTotal: Number(ovDescuento),
        idempotencyKey: ovKey,
        detalles: [{ productoId: ovProductoId, cantidad: Number(ovCantidad) }],
      });
      setOk(`Orden ${created.folio} creada (Total: $${created.total.toFixed(2)})`);
      setOvKey(genKey('ov'));
      setShowOrdenForm(false);
      await loadTabData('ordenes', 0);
      setPage(0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo crear la orden de venta');
    }
  };

  const handleCancelarOrden = async (id: string) => {
    setError('');
    setOk('');
    try {
      const res = await cancelarOrdenVenta(id);
      setOk(`Orden ${res.folio} cancelada y stock liberado`);
      await loadTabData('ordenes', page);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo cancelar la orden');
    }
  };

  const handleCrearCotizacion = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      const created = await createCotizacion({
        clienteId: cotClienteId,
        vigencia: cotVigencia,
        detalles: [{ productoId: cotProductoId, cantidad: Number(cotCantidad), descuento: Number(cotDescuento) }],
      });
      setOk(`Cotización ${created.folio} creada`);
      setShowCotForm(false);
      await loadTabData('cotizaciones', 0);
      setPage(0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo crear la cotización');
    }
  };

  const handleCancelarCotizacion = async (id: string) => {
    setError('');
    setOk('');
    try {
      const res = await cancelarCotizacion(id);
      setOk(`Cotización ${res.folio} cancelada`);
      await loadTabData('cotizaciones', page);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo cancelar la cotización');
    }
  };

  const handleCrearRemision = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      const created = await createRemision({
        ordenVentaId: remOrdenId,
        transportista: remTransportista,
        numeroGuia: remGuia || undefined,
      });
      setOk(`Remisión ${created.folio} despachada`);
      setShowRemForm(false);
      setRemGuia('');
      await loadTabData('despachos', 0);
      setPage(0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo generar la remisión');
    }
  };

  const handleMarcarEntregado = async (env: EnvioTransportista) => {
    setError('');
    setOk('');
    try {
      await updateEnvio(env.id, { numeroGuia: env.numeroGuia ?? 'ENT-OK', estatus: 'ENTREGADO' });
      setOk('Envío marcado como ENTREGADO');
      await loadTabData('despachos', page);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo actualizar el envío');
    }
  };

  const handleEmitirFactura = async (ordenVentaId: string) => {
    setError('');
    setOk('');
    try {
      const fac = await emitirFactura({ ordenVentaId });
      setOk(`Factura ${fac.folioInterno} emitida`);
      await loadTabData('facturas', page);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo emitir la factura');
    }
  };

  const handleRegistrarPago = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      await registrarPagoCliente({
        facturaId: pagoFacturaId,
        monto: Number(pagoMonto),
        metodoPago: pagoMetodo,
        referencia: pagoRef || undefined,
        idempotencyKey: pagoKey,
      });
      setOk('Pago registrado correctamente');
      setPagoKey(genKey('pago'));
      setShowPagoForm(false);
      setPagoRef('');
      await loadTabData('pagos', 0);
      setPage(0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo registrar el pago');
    }
  };

  const tabs: { key: Tab; label: string; icon: React.ReactNode; show: boolean }[] = [
    { key: 'ordenes', label: 'Órdenes', icon: <ShoppingBag className="w-4 h-4" />, show: hasPermission('VENTAS:ORDEN:READ') },
    { key: 'cotizaciones', label: 'Cotizaciones', icon: <FileText className="w-4 h-4" />, show: hasPermission('VENTAS:COTIZACION:READ') },
    { key: 'despachos', label: 'Remisiones y Envíos', icon: <Truck className="w-4 h-4" />, show: hasPermission('VENTAS:REMISION:READ') || hasPermission('VENTAS:ENVIO:READ') },
    { key: 'facturas', label: 'Facturas', icon: <Receipt className="w-4 h-4" />, show: hasPermission('VENTAS:FACTURA:READ') },
    { key: 'pagos', label: 'Pagos', icon: <CreditCard className="w-4 h-4" />, show: hasPermission('VENTAS:PAGO:READ') },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Gestión de Ventas</h1>
          <p className="text-sm text-slate-400">Cotizaciones, órdenes con reserva, despachos, facturación y cobranza (M5).</p>
        </div>
      </div>

      {error && (
        <div className="rounded-lg border border-red-800 bg-red-950/60 px-4 py-3 text-sm text-red-300 flex items-center justify-between">
          <span>{error}</span>
          <button onClick={() => setError('')}><X className="w-4 h-4" /></button>
        </div>
      )}
      {ok && (
        <div className="rounded-lg border border-emerald-800 bg-emerald-950/60 px-4 py-3 text-sm text-emerald-300 flex items-center justify-between">
          <span>{ok}</span>
          <button onClick={() => setOk('')}><X className="w-4 h-4" /></button>
        </div>
      )}

      <div className="flex flex-wrap gap-2 border-b border-slate-800 pb-3">
        {tabs.filter((t) => t.show).map((t) => (
          <button
            key={t.key}
            onClick={() => { setTab(t.key); setPage(0); }}
            className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition ${
              tab === t.key ? 'bg-indigo-600 text-white' : 'bg-slate-900 text-slate-300 hover:bg-slate-800'
            }`}
          >
            {t.icon}
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'ordenes' && (
        <div className="space-y-4">
          {hasPermission('VENTAS:ORDEN:CREATE') && (
            <button
              onClick={() => setShowOrdenForm(!showOrdenForm)}
              className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium"
            >
              <Plus className="w-4 h-4" /> Nueva Orden de Venta
            </button>
          )}

          {showOrdenForm && (
            <form onSubmit={handleCrearOrden} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-3 gap-4">
              <select required value={ovClienteId} onChange={(e) => setOvClienteId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Cliente...</option>
                {clientes.map((c) => <option key={c.id} value={c.id}>{c.razonSocial}</option>)}
              </select>
              <select required value={ovAlmacenId} onChange={(e) => setOvAlmacenId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Almacén...</option>
                {almacenes.map((a) => <option key={a.id} value={a.id}>{a.nombre}</option>)}
              </select>
              <select required value={ovProductoId} onChange={(e) => setOvProductoId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Producto...</option>
                {productos.map((p) => <option key={p.id} value={p.id}>{p.sku} · {p.nombre}</option>)}
              </select>
              <input type="number" min={1} required value={ovCantidad} onChange={(e) => setOvCantidad(Number(e.target.value))} placeholder="Cantidad" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <select value={ovCanal} onChange={(e) => setOvCanal(e.target.value as 'OFICINA_COMERCIAL' | 'PORTAL_WEB')} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="OFICINA_COMERCIAL">OFICINA_COMERCIAL</option>
                <option value="PORTAL_WEB">PORTAL_WEB</option>
              </select>
              <select value={ovCondicion} onChange={(e) => setOvCondicion(e.target.value as 'CONTADO' | 'CREDITO')} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="CONTADO">CONTADO</option>
                <option value="CREDITO">CREDITO</option>
              </select>
              <input type="number" min={0} step="0.01" value={ovDescuento} onChange={(e) => setOvDescuento(Number(e.target.value))} placeholder="Descuento total" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="md:col-span-2 flex justify-end gap-2">
                <button type="button" onClick={() => setShowOrdenForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Confirmar y Reservar Stock</button>
              </div>
            </form>
          )}

          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Folio</th>
                  <th className="px-4 py-3">Cliente</th>
                  <th className="px-4 py-3">Almacén</th>
                  <th className="px-4 py-3">Canal / Pago</th>
                  <th className="px-4 py-3">Total</th>
                  <th className="px-4 py-3">Estado</th>
                  <th className="px-4 py-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {ordenes.map((o) => (
                  <tr key={o.id}>
                    <td className="px-4 py-3 font-medium text-white">{o.folio}</td>
                    <td className="px-4 py-3">{clienteNombre(o.clienteId)}</td>
                    <td className="px-4 py-3">{almacenNombre(o.almacenId)}</td>
                    <td className="px-4 py-3">{o.canal} · {o.condicionPago}</td>
                    <td className="px-4 py-3">${o.total.toFixed(2)}</td>
                    <td className="px-4 py-3">{o.estado}</td>
                    <td className="px-4 py-3">
                      {o.estado === 'CONFIRMADA' && hasPermission('VENTAS:ORDEN:DELETE') && (
                        <button onClick={() => handleCancelarOrden(o.id)} className="inline-flex items-center gap-1 text-xs text-red-400 hover:text-red-300">
                          <Ban className="w-3.5 h-3.5" /> Cancelar
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'cotizaciones' && (
        <div className="space-y-4">
          {hasPermission('VENTAS:COTIZACION:CREATE') && (
            <button onClick={() => setShowCotForm(!showCotForm)} className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium">
              <Plus className="w-4 h-4" /> Nueva Cotización
            </button>
          )}
          {showCotForm && (
            <form onSubmit={handleCrearCotizacion} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-3 gap-4">
              <select required value={cotClienteId} onChange={(e) => setCotClienteId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Cliente...</option>
                {clientes.map((c) => <option key={c.id} value={c.id}>{c.razonSocial}</option>)}
              </select>
              <input type="date" required value={cotVigencia} onChange={(e) => setCotVigencia(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <select required value={cotProductoId} onChange={(e) => setCotProductoId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Producto...</option>
                {productos.map((p) => <option key={p.id} value={p.id}>{p.sku} · {p.nombre}</option>)}
              </select>
              <input type="number" min={1} required value={cotCantidad} onChange={(e) => setCotCantidad(Number(e.target.value))} placeholder="Cantidad" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input type="number" min={0} step="0.01" value={cotDescuento} onChange={(e) => setCotDescuento(Number(e.target.value))} placeholder="Descuento" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="flex justify-end gap-2">
                <button type="button" onClick={() => setShowCotForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Guardar</button>
              </div>
            </form>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Folio</th>
                  <th className="px-4 py-3">Cliente</th>
                  <th className="px-4 py-3">Vigencia</th>
                  <th className="px-4 py-3">Total</th>
                  <th className="px-4 py-3">Estado</th>
                  <th className="px-4 py-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {cotizaciones.map((c) => (
                  <tr key={c.id}>
                    <td className="px-4 py-3 font-medium text-white">{c.folio}</td>
                    <td className="px-4 py-3">{clienteNombre(c.clienteId)}</td>
                    <td className="px-4 py-3">{c.vigencia}</td>
                    <td className="px-4 py-3">${c.total.toFixed(2)}</td>
                    <td className="px-4 py-3">{c.estado}</td>
                    <td className="px-4 py-3">
                      {c.estado === 'VIGENTE' && hasPermission('VENTAS:COTIZACION:DELETE') && (
                        <button onClick={() => handleCancelarCotizacion(c.id)} className="text-xs text-red-400 hover:text-red-300">Cancelar</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'despachos' && (
        <div className="space-y-4">
          {hasPermission('VENTAS:REMISION:CREATE') && (
            <button onClick={() => setShowRemForm(!showRemForm)} className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium">
              <Plus className="w-4 h-4" /> Despachar Orden (Remisión)
            </button>
          )}
          {showRemForm && (
            <form onSubmit={handleCrearRemision} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-3 gap-4">
              <select required value={remOrdenId} onChange={(e) => setRemOrdenId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Orden CONFIRMADA...</option>
                {ordenes.filter((o) => o.estado === 'CONFIRMADA').map((o) => (
                  <option key={o.id} value={o.id}>{o.folio} · ${o.total.toFixed(2)}</option>
                ))}
              </select>
              <input required value={remTransportista} onChange={(e) => setRemTransportista(e.target.value)} placeholder="Transportista" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input value={remGuia} onChange={(e) => setRemGuia(e.target.value)} placeholder="Número de guía (opcional)" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="md:col-span-3 flex justify-end gap-2">
                <button type="button" onClick={() => setShowRemForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Despachar y Descontar Stock</button>
              </div>
            </form>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Remisión</th>
                  <th className="px-4 py-3">Orden</th>
                  <th className="px-4 py-3">Transportista / Guía</th>
                  <th className="px-4 py-3">Estatus Envío</th>
                  <th className="px-4 py-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {remisiones.map((r) => {
                  const env = envios.find((e) => e.remisionId === r.id);
                  return (
                    <tr key={r.id}>
                      <td className="px-4 py-3 font-medium text-white">{r.folio}</td>
                      <td className="px-4 py-3">{ordenFolio(r.ordenVentaId)}</td>
                      <td className="px-4 py-3">{env ? `${env.transportista} · ${env.numeroGuia ?? 'Sin guía'}` : '—'}</td>
                      <td className="px-4 py-3">{env?.estatus ?? '—'}</td>
                      <td className="px-4 py-3">
                        {env && env.estatus !== 'ENTREGADO' && hasPermission('VENTAS:ENVIO:UPDATE') && (
                          <button onClick={() => handleMarcarEntregado(env)} className="text-xs text-emerald-400 hover:text-emerald-300">
                            Marcar ENTREGADO
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'facturas' && (
        <div className="space-y-4">
          {hasPermission('VENTAS:FACTURA:CREATE') && ordenes.some((o) => o.estado === 'DESPACHADA' && !facturas.some((f) => f.ordenVentaId === o.id)) && (
            <div className="bg-slate-900 border border-slate-800 rounded-xl p-4 flex flex-wrap items-center gap-3">
              <span className="text-sm text-slate-300">Órdenes despachadas listas para facturar:</span>
              {ordenes
                .filter((o) => o.estado === 'DESPACHADA' && !facturas.some((f) => f.ordenVentaId === o.id))
                .map((o) => (
                  <button key={o.id} onClick={() => handleEmitirFactura(o.id)} className="px-3 py-1.5 rounded-lg text-xs bg-indigo-600 hover:bg-indigo-500 text-white font-medium">
                    Facturar {o.folio}
                  </button>
                ))}
            </div>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Folio Factura</th>
                  <th className="px-4 py-3">Cliente</th>
                  <th className="px-4 py-3">Subtotal</th>
                  <th className="px-4 py-3">IVA</th>
                  <th className="px-4 py-3">Total</th>
                  <th className="px-4 py-3">Estado Pago</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {facturas.map((f) => (
                  <tr key={f.id}>
                    <td className="px-4 py-3 font-medium text-white">{f.folioInterno}</td>
                    <td className="px-4 py-3">{clienteNombre(f.clienteId)}</td>
                    <td className="px-4 py-3">${f.subtotal.toFixed(2)}</td>
                    <td className="px-4 py-3">${f.iva.toFixed(2)}</td>
                    <td className="px-4 py-3">${f.total.toFixed(2)}</td>
                    <td className="px-4 py-3">{f.estadoPago}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'pagos' && (
        <div className="space-y-4">
          {hasPermission('VENTAS:PAGO:CREATE') && (
            <button onClick={() => setShowPagoForm(!showPagoForm)} className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium">
              <Plus className="w-4 h-4" /> Registrar Pago de Cliente
            </button>
          )}
          {showPagoForm && (
            <form onSubmit={handleRegistrarPago} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-4">
              <select required value={pagoFacturaId} onChange={(e) => setPagoFacturaId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Factura pendiente...</option>
                {facturas.filter((f) => f.estadoPago !== 'PAGADA').map((f) => (
                  <option key={f.id} value={f.id}>{f.folioInterno} · ${f.total.toFixed(2)} ({f.estadoPago})</option>
                ))}
              </select>
              <input type="number" min="0.01" step="0.01" required value={pagoMonto} onChange={(e) => setPagoMonto(Number(e.target.value))} placeholder="Monto" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <select value={pagoMetodo} onChange={(e) => setPagoMetodo(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="TRANSFERENCIA">TRANSFERENCIA</option>
                <option value="TARJETA">TARJETA</option>
                <option value="EFECTIVO">EFECTIVO</option>
              </select>
              <input value={pagoRef} onChange={(e) => setPagoRef(e.target.value)} placeholder="Referencia (opcional)" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="md:col-span-4 flex justify-end gap-2">
                <button type="button" onClick={() => setShowPagoForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Aplicar Pago</button>
              </div>
            </form>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Factura</th>
                  <th className="px-4 py-3">Monto</th>
                  <th className="px-4 py-3">Método</th>
                  <th className="px-4 py-3">Referencia</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {pagos.map((p) => (
                  <tr key={p.id}>
                    <td className="px-4 py-3 font-medium text-white">{facturaFolio(p.facturaId)}</td>
                    <td className="px-4 py-3">${p.monto.toFixed(2)}</td>
                    <td className="px-4 py-3">{p.metodoPago}</td>
                    <td className="px-4 py-3">{p.referencia ?? '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <div className="flex items-center justify-end gap-2">
        <button disabled={page <= 0} onClick={() => setPage((p) => Math.max(0, p - 1))} className="px-3 py-1.5 rounded-lg text-xs bg-slate-900 border border-slate-800 text-slate-300 disabled:opacity-40">
          Anterior
        </button>
        <span className="text-xs text-slate-400">Página {page + 1} de {totalPages}</span>
        <button disabled={page + 1 >= totalPages} onClick={() => setPage((p) => p + 1)} className="px-3 py-1.5 rounded-lg text-xs bg-slate-900 border border-slate-800 text-slate-300 disabled:opacity-40">
          Siguiente
        </button>
      </div>
    </div>
  );
}
