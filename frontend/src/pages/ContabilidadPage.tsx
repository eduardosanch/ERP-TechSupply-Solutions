import { useEffect, useState } from 'react';
import { BookOpen, Scale, FolderTree, Calendar, Wallet, Plus, X, Lock } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { getDepartamentos, type Departamento } from '../api/maestra';
import {
  getCuentasContables, createCuentaContable,
  getPeriodosContables, cerrarPeriodoContable,
  getPresupuestos, asignarPresupuesto,
  getAsientos, createAsiento, getBalanza,
  getCuentasPorPagar, getPagosProveedor, pagarProveedor,
  type CuentaContable, type PeriodoContable, type Presupuesto,
  type AsientoContable, type BalanzaLinea, type CuentaPorPagar, type PagoProveedor
} from '../api/contabilidad';

type Tab = 'asientos' | 'balanza' | 'cuentas' | 'periodos' | 'cxp';

const genKey = (prefix: string) =>
  `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;

export default function ContabilidadPage() {
  const { hasPermission } = useAuth();
  const [tab, setTab] = useState<Tab>('asientos');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  const [cuentas, setCuentas] = useState<CuentaContable[]>([]);
  const [periodos, setPeriodos] = useState<PeriodoContable[]>([]);
  const [presupuestos, setPresupuestos] = useState<Presupuesto[]>([]);
  const [deptos, setDeptos] = useState<Departamento[]>([]);
  const [asientos, setAsientos] = useState<AsientoContable[]>([]);
  const [balanza, setBalanza] = useState<BalanzaLinea[]>([]);
  const [cxps, setCxps] = useState<CuentaPorPagar[]>([]);
  const [pagosProv, setPagosProv] = useState<PagoProveedor[]>([]);

  const [error, setError] = useState('');
  const [ok, setOk] = useState('');

  // Form Asiento
  const [showAsientoForm, setShowAsientoForm] = useState(false);
  const [asPeriodoId, setAsPeriodoId] = useState('');
  const [asConcepto, setAsConcepto] = useState('');
  const [asCuentaDebe, setAsCuentaDebe] = useState('');
  const [asCuentaHaber, setAsCuentaHaber] = useState('');
  const [asMonto, setAsMonto] = useState(0);

  // Form Cuenta
  const [showCuentaForm, setShowCuentaForm] = useState(false);
  const [ctaCodigo, setCtaCodigo] = useState('');
  const [ctaNombre, setCtaNombre] = useState('');
  const [ctaTipo, setCtaTipo] = useState<'ACTIVO' | 'PASIVO' | 'CAPITAL' | 'INGRESO' | 'EGRESO'>('EGRESO');
  const [ctaNat, setCtaNat] = useState<'DEUDORA' | 'ACREEDORA'>('DEUDORA');
  const [ctaNivel, setCtaNivel] = useState(2);

  // Form Presupuesto
  const [showPresForm, setShowPresForm] = useState(false);
  const [presDeptoId, setPresDeptoId] = useState('');
  const [presAnio, setPresAnio] = useState(2026);
  const [presMes, setPresMes] = useState(12);
  const [presMonto, setPresMonto] = useState(100000);

  // Form Pago Proveedor
  const [showPagoForm, setShowPagoForm] = useState(false);
  const [ppCxpId, setPpCxpId] = useState('');
  const [ppMonto, setPpMonto] = useState(0);
  const [ppMetodo, setPpMetodo] = useState('TRANSFERENCIA');
  const [ppRef, setPpRef] = useState('');
  const [ppKey, setPpKey] = useState(() => genKey('pp'));

  const deptoNombre = (id: string) => deptos.find((d) => d.id === id)?.nombre ?? id.slice(0, 8);

  const loadBase = async () => {
    const tasks: Promise<unknown>[] = [];
    if (hasPermission('CONTABILIDAD:CUENTA:READ')) {
      tasks.push(getCuentasContables({ page: 0, size: 100 }).then((r) => setCuentas(r.content)));
    }
    if (hasPermission('CONTABILIDAD:PERIODO:READ')) {
      tasks.push(getPeriodosContables({ page: 0, size: 50 }).then((r) => setPeriodos(r.content)));
    }
    if (hasPermission('MAESTRA:DEPARTAMENTO:READ')) {
      tasks.push(getDepartamentos({ page: 0, size: 100 }).then((r) => setDeptos(r.content)));
    }
    await Promise.allSettled(tasks);
  };

  const loadTab = async (currentTab: Tab, currentPage: number) => {
    setError('');
    try {
      if (currentTab === 'asientos' && hasPermission('CONTABILIDAD:ASIENTO:READ')) {
        const res = await getAsientos({ page: currentPage, size: 10 });
        setAsientos(res.content);
        setTotalPages(Math.max(1, res.totalPages));
      } else if (currentTab === 'balanza' && hasPermission('CONTABILIDAD:REPORTE:READ')) {
        const res = await getBalanza();
        setBalanza(res);
        setTotalPages(1);
      } else if (currentTab === 'cuentas' && hasPermission('CONTABILIDAD:CUENTA:READ')) {
        const res = await getCuentasContables({ page: currentPage, size: 20 });
        setCuentas(res.content);
        setTotalPages(Math.max(1, res.totalPages));
      } else if (currentTab === 'periodos') {
        const tasks: Promise<unknown>[] = [];
        if (hasPermission('CONTABILIDAD:PERIODO:READ')) {
          tasks.push(getPeriodosContables({ page: 0, size: 20 }).then((r) => setPeriodos(r.content)));
        }
        if (hasPermission('CONTABILIDAD:PRESUPUESTO:READ')) {
          tasks.push(getPresupuestos({ page: currentPage, size: 10 }).then((r) => {
            setPresupuestos(r.content);
            setTotalPages(Math.max(1, r.totalPages));
          }));
        }
        await Promise.allSettled(tasks);
      } else if (currentTab === 'cxp' && hasPermission('CONTABILIDAD:ASIENTO:READ')) {
        const [cxpRes, ppRes] = await Promise.all([
          getCuentasPorPagar({ page: currentPage, size: 10 }),
          getPagosProveedor({ page: 0, size: 20 }),
        ]);
        setCxps(cxpRes.content);
        setPagosProv(ppRes.content);
        setTotalPages(Math.max(1, cxpRes.totalPages));
      }
    } catch (e: unknown) {
      const msg = (e as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'Error al cargar datos de contabilidad');
    }
  };

  useEffect(() => { void loadBase(); }, []);
  useEffect(() => { void loadTab(tab, page); }, [tab, page]);

  const handleCrearAsiento = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      const res = await createAsiento({
        periodoId: asPeriodoId,
        concepto: asConcepto,
        detalles: [
          { cuentaId: asCuentaDebe, debe: Number(asMonto), haber: 0, descripcion: asConcepto },
          { cuentaId: asCuentaHaber, debe: 0, haber: Number(asMonto), descripcion: asConcepto },
        ],
      });
      setOk(`Póliza ${res.numeroPoliza} registrada`);
      setShowAsientoForm(false);
      setAsConcepto('');
      await loadTab('asientos', 0);
      setPage(0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo registrar el asiento');
    }
  };

  const handleCrearCuenta = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      const res = await createCuentaContable({
        codigo: ctaCodigo,
        nombre: ctaNombre,
        tipo: ctaTipo,
        naturaleza: ctaNat,
        nivel: Number(ctaNivel),
      });
      setOk(`Cuenta ${res.codigo} creada`);
      setShowCuentaForm(false);
      setCtaCodigo('');
      setCtaNombre('');
      await loadBase();
      await loadTab('cuentas', 0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo crear la cuenta');
    }
  };

  const handleCerrarPeriodo = async (id: string) => {
    setError('');
    setOk('');
    try {
      await cerrarPeriodoContable(id);
      setOk('Periodo cerrado');
      await loadTab('periodos', page);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo cerrar el periodo');
    }
  };

  const handleAsignarPresupuesto = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      await asignarPresupuesto({
        departamentoId: presDeptoId,
        anio: Number(presAnio),
        mes: Number(presMes),
        montoAsignado: Number(presMonto),
      });
      setOk('Presupuesto actualizado');
      setShowPresForm(false);
      await loadTab('periodos', 0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo actualizar el presupuesto');
    }
  };

  const handlePagarProveedor = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setOk('');
    try {
      await pagarProveedor({
        cuentaPorPagarId: ppCxpId,
        monto: Number(ppMonto),
        metodoPago: ppMetodo,
        referencia: ppRef || undefined,
        idempotencyKey: ppKey,
      });
      setOk('Pago a proveedor registrado y póliza automática generada');
      setPpKey(genKey('pp'));
      setShowPagoForm(false);
      setPpRef('');
      await loadTab('cxp', 0);
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'No se pudo registrar el pago a proveedor');
    }
  };

  const tabs: { key: Tab; label: string; icon: React.ReactNode; show: boolean }[] = [
    { key: 'asientos', label: 'Asientos', icon: <BookOpen className="w-4 h-4" />, show: hasPermission('CONTABILIDAD:ASIENTO:READ') },
    { key: 'balanza', label: 'Balanza', icon: <Scale className="w-4 h-4" />, show: hasPermission('CONTABILIDAD:REPORTE:READ') },
    { key: 'cuentas', label: 'Cuentas', icon: <FolderTree className="w-4 h-4" />, show: hasPermission('CONTABILIDAD:CUENTA:READ') },
    { key: 'periodos', label: 'Periodos y Presupuestos', icon: <Calendar className="w-4 h-4" />, show: hasPermission('CONTABILIDAD:PERIODO:READ') || hasPermission('CONTABILIDAD:PRESUPUESTO:READ') },
    { key: 'cxp', label: 'CxP y Pagos', icon: <Wallet className="w-4 h-4" />, show: hasPermission('CONTABILIDAD:ASIENTO:READ') },
  ];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white">Contabilidad y Tesorería</h1>
        <p className="text-sm text-slate-400">Catálogo de cuentas, pólizas de partida doble, presupuestos, balanza y CxP (M6).</p>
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

      {tab === 'asientos' && (
        <div className="space-y-4">
          {hasPermission('CONTABILIDAD:ASIENTO:CREATE') && (
            <button onClick={() => setShowAsientoForm(!showAsientoForm)} className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium">
              <Plus className="w-4 h-4" /> Nuevo Asiento Manual
            </button>
          )}
          {showAsientoForm && (
            <form onSubmit={handleCrearAsiento} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-3 gap-4">
              <select required value={asPeriodoId} onChange={(e) => setAsPeriodoId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Periodo abierto...</option>
                {periodos.filter((p) => p.estado === 'ABIERTO').map((p) => (
                  <option key={p.id} value={p.id}>{p.anio}-{String(p.mes).padStart(2, '0')}</option>
                ))}
              </select>
              <input required value={asConcepto} onChange={(e) => setAsConcepto(e.target.value)} placeholder="Concepto" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input type="number" min="0.01" step="0.01" required value={asMonto} onChange={(e) => setAsMonto(Number(e.target.value))} placeholder="Monto" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <select required value={asCuentaDebe} onChange={(e) => setAsCuentaDebe(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Cuenta Cargo (DEBE)...</option>
                {cuentas.map((c) => <option key={c.id} value={c.id}>{c.codigo} · {c.nombre}</option>)}
              </select>
              <select required value={asCuentaHaber} onChange={(e) => setAsCuentaHaber(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Cuenta Abono (HABER)...</option>
                {cuentas.map((c) => <option key={c.id} value={c.id}>{c.codigo} · {c.nombre}</option>)}
              </select>
              <div className="flex justify-end gap-2">
                <button type="button" onClick={() => setShowAsientoForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Registrar Póliza</button>
              </div>
            </form>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Póliza</th>
                  <th className="px-4 py-3">Concepto</th>
                  <th className="px-4 py-3">Origen</th>
                  <th className="px-4 py-3">Movimientos</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {asientos.map((a) => (
                  <tr key={a.id}>
                    <td className="px-4 py-3 font-medium text-white">{a.numeroPoliza}</td>
                    <td className="px-4 py-3">{a.concepto}</td>
                    <td className="px-4 py-3">{a.esAutomatico ? 'Automático' : 'Manual'}</td>
                    <td className="px-4 py-3">{a.detalles.length} líneas</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'balanza' && (
        <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
          <table className="w-full text-sm text-left text-slate-300">
            <thead className="bg-slate-950 text-slate-400">
              <tr>
                <th className="px-4 py-3">Código</th>
                <th className="px-4 py-3">Cuenta</th>
                <th className="px-4 py-3">Tipo</th>
                <th className="px-4 py-3">Debe</th>
                <th className="px-4 py-3">Haber</th>
                <th className="px-4 py-3">Saldo</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {balanza.map((b) => (
                <tr key={b.cuentaId}>
                  <td className="px-4 py-3 font-medium text-white">{b.codigo}</td>
                  <td className="px-4 py-3">{b.nombre}</td>
                  <td className="px-4 py-3">{b.tipo}</td>
                  <td className="px-4 py-3">${b.totalDebe.toFixed(2)}</td>
                  <td className="px-4 py-3">${b.totalHaber.toFixed(2)}</td>
                  <td className="px-4 py-3 font-semibold text-white">${b.saldo.toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'cuentas' && (
        <div className="space-y-4">
          {hasPermission('CONTABILIDAD:CUENTA:CREATE') && (
            <button onClick={() => setShowCuentaForm(!showCuentaForm)} className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium">
              <Plus className="w-4 h-4" /> Nueva Cuenta Contable
            </button>
          )}
          {showCuentaForm && (
            <form onSubmit={handleCrearCuenta} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-3 gap-4">
              <input required value={ctaCodigo} onChange={(e) => setCtaCodigo(e.target.value)} placeholder="Código (ej. 5205)" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input required value={ctaNombre} onChange={(e) => setCtaNombre(e.target.value)} placeholder="Nombre" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <select value={ctaTipo} onChange={(e) => setCtaTipo(e.target.value as 'ACTIVO' | 'PASIVO' | 'CAPITAL' | 'INGRESO' | 'EGRESO')} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="ACTIVO">ACTIVO</option>
                <option value="PASIVO">PASIVO</option>
                <option value="CAPITAL">CAPITAL</option>
                <option value="INGRESO">INGRESO</option>
                <option value="EGRESO">EGRESO</option>
              </select>
              <select value={ctaNat} onChange={(e) => setCtaNat(e.target.value as 'DEUDORA' | 'ACREEDORA')} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="DEUDORA">DEUDORA</option>
                <option value="ACREEDORA">ACREEDORA</option>
              </select>
              <input type="number" min={1} max={5} value={ctaNivel} onChange={(e) => setCtaNivel(Number(e.target.value))} placeholder="Nivel (1-5)" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="flex justify-end gap-2">
                <button type="button" onClick={() => setShowCuentaForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Guardar</button>
              </div>
            </form>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Código</th>
                  <th className="px-4 py-3">Nombre</th>
                  <th className="px-4 py-3">Tipo</th>
                  <th className="px-4 py-3">Naturaleza</th>
                  <th className="px-4 py-3">Nivel</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {cuentas.map((c) => (
                  <tr key={c.id}>
                    <td className="px-4 py-3 font-medium text-white">{c.codigo}</td>
                    <td className="px-4 py-3">{c.nombre}</td>
                    <td className="px-4 py-3">{c.tipo}</td>
                    <td className="px-4 py-3">{c.naturaleza}</td>
                    <td className="px-4 py-3">{c.nivel}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'periodos' && (
        <div className="space-y-6">
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Periodo</th>
                  <th className="px-4 py-3">Estado</th>
                  <th className="px-4 py-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {periodos.map((p) => (
                  <tr key={p.id}>
                    <td className="px-4 py-3 font-medium text-white">{p.anio}-{String(p.mes).padStart(2, '0')}</td>
                    <td className="px-4 py-3">{p.estado}</td>
                    <td className="px-4 py-3">
                      {p.estado === 'ABIERTO' && hasPermission('CONTABILIDAD:PERIODO:UPDATE') && (
                        <button onClick={() => handleCerrarPeriodo(p.id)} className="inline-flex items-center gap-1 text-xs text-amber-400 hover:text-amber-300">
                          <Lock className="w-3.5 h-3.5" /> Cerrar periodo
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {hasPermission('CONTABILIDAD:PRESUPUESTO:CREATE') && (
            <button onClick={() => setShowPresForm(!showPresForm)} className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium">
              <Plus className="w-4 h-4" /> Asignar / Actualizar Presupuesto
            </button>
          )}
          {showPresForm && (
            <form onSubmit={handleAsignarPresupuesto} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-4">
              <select required value={presDeptoId} onChange={(e) => setPresDeptoId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Departamento...</option>
                {deptos.map((d) => <option key={d.id} value={d.id}>{d.nombre}</option>)}
              </select>
              <input type="number" min={2020} required value={presAnio} onChange={(e) => setPresAnio(Number(e.target.value))} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input type="number" min={1} max={12} required value={presMes} onChange={(e) => setPresMes(Number(e.target.value))} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <input type="number" min={0} step="0.01" required value={presMonto} onChange={(e) => setPresMonto(Number(e.target.value))} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="md:col-span-4 flex justify-end gap-2">
                <button type="button" onClick={() => setShowPresForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Guardar Presupuesto</button>
              </div>
            </form>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">Departamento</th>
                  <th className="px-4 py-3">Periodo</th>
                  <th className="px-4 py-3">Asignado</th>
                  <th className="px-4 py-3">Comprometido</th>
                  <th className="px-4 py-3">Ejercido</th>
                  <th className="px-4 py-3">Disponible</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {presupuestos.map((p) => (
                  <tr key={p.id}>
                    <td className="px-4 py-3 font-medium text-white">{deptoNombre(p.departamentoId)}</td>
                    <td className="px-4 py-3">{p.anio}-{String(p.mes).padStart(2, '0')}</td>
                    <td className="px-4 py-3">${p.montoAsignado.toFixed(2)}</td>
                    <td className="px-4 py-3">${p.montoComprometido.toFixed(2)}</td>
                    <td className="px-4 py-3">${p.montoEjercido.toFixed(2)}</td>
                    <td className="px-4 py-3 text-emerald-400 font-semibold">${p.disponible.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'cxp' && (
        <div className="space-y-4">
          {hasPermission('CONTABILIDAD:ASIENTO:CREATE') && (
            <button onClick={() => setShowPagoForm(!showPagoForm)} className="flex items-center gap-2 bg-indigo-600 hover:bg-indigo-500 text-white px-4 py-2 rounded-lg text-sm font-medium">
              <Plus className="w-4 h-4" /> Registrar Pago a Proveedor
            </button>
          )}
          {showPagoForm && (
            <form onSubmit={handlePagarProveedor} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-4">
              <select required value={ppCxpId} onChange={(e) => setPpCxpId(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="">Cuenta por pagar...</option>
                {cxps.filter((c) => c.estado !== 'PAGADA').map((c) => (
                  <option key={c.id} value={c.id}>{c.id.slice(0, 8)} · Saldo ${c.saldoPendiente.toFixed(2)}</option>
                ))}
              </select>
              <input type="number" min="0.01" step="0.01" required value={ppMonto} onChange={(e) => setPpMonto(Number(e.target.value))} placeholder="Monto" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <select value={ppMetodo} onChange={(e) => setPpMetodo(e.target.value)} className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white">
                <option value="TRANSFERENCIA">TRANSFERENCIA</option>
                <option value="CHEQUE">CHEQUE</option>
              </select>
              <input value={ppRef} onChange={(e) => setPpRef(e.target.value)} placeholder="Referencia (opcional)" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm text-white" />
              <div className="md:col-span-4 flex justify-end gap-2">
                <button type="button" onClick={() => setShowPagoForm(false)} className="px-4 py-2 rounded-lg text-sm bg-slate-800 text-slate-300">Cancelar</button>
                <button type="submit" className="px-4 py-2 rounded-lg text-sm bg-indigo-600 text-white font-medium">Pagar y Contabilizar</button>
              </div>
            </form>
          )}
          <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
            <table className="w-full text-sm text-left text-slate-300">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="px-4 py-3">CxP</th>
                  <th className="px-4 py-3">Monto</th>
                  <th className="px-4 py-3">Saldo Pendiente</th>
                  <th className="px-4 py-3">Vencimiento</th>
                  <th className="px-4 py-3">Estado</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {cxps.map((c) => (
                  <tr key={c.id}>
                    <td className="px-4 py-3 font-medium text-white">{c.id.slice(0, 8)}</td>
                    <td className="px-4 py-3">${c.monto.toFixed(2)}</td>
                    <td className="px-4 py-3">${c.saldoPendiente.toFixed(2)}</td>
                    <td className="px-4 py-3">{c.fechaVencimiento}</td>
                    <td className="px-4 py-3">{c.estado}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {pagosProv.length > 0 && (
            <div className="overflow-x-auto bg-slate-900 border border-slate-800 rounded-xl">
              <table className="w-full text-sm text-left text-slate-300">
                <thead className="bg-slate-950 text-slate-400">
                  <tr>
                    <th className="px-4 py-3">Pago Proveedor</th>
                    <th className="px-4 py-3">Monto</th>
                    <th className="px-4 py-3">Método</th>
                    <th className="px-4 py-3">Referencia</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {pagosProv.map((p) => (
                    <tr key={p.id}>
                      <td className="px-4 py-3 font-medium text-white">{p.id.slice(0, 8)}</td>
                      <td className="px-4 py-3">${p.monto.toFixed(2)}</td>
                      <td className="px-4 py-3">{p.metodoPago}</td>
                      <td className="px-4 py-3">{p.referencia ?? '—'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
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
