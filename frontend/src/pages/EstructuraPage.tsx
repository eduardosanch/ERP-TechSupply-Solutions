import { useEffect, useState } from 'react';
import { Building2, Layers, Warehouse, Truck, Plus, Search, Pencil, Ban, X } from 'lucide-react';
import {
  type Sede,
  type Departamento,
  type Almacen,
  type RutaEntrega,
  type TipoSede,
  getSedes,
  createSede,
  updateSede,
  deactivateSede,
  getDepartamentos,
  createDepartamento,
  updateDepartamento,
  deactivateDepartamento,
  getAlmacenes,
  createAlmacen,
  updateAlmacen,
  deactivateAlmacen,
  getRutas,
  createRuta,
  updateRuta,
  deactivateRuta,
} from '../api/maestra';

type Tab = 'sedes' | 'departamentos' | 'almacenes' | 'rutas';

export default function EstructuraPage() {
  const [tab, setTab] = useState<Tab>('sedes');
  const [sedes, setSedes] = useState<Sede[]>([]);
  const [departamentos, setDepartamentos] = useState<Departamento[]>([]);
  const [almacenes, setAlmacenes] = useState<Almacen[]>([]);
  const [rutas, setRutas] = useState<RutaEntrega[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);

  const [sedeForm, setSedeForm] = useState<{ nombre: string; tipo: TipoSede; direccion: string }>({
    nombre: '',
    tipo: 'COMERCIAL',
    direccion: '',
  });
  const [deptoForm, setDeptoForm] = useState({ sedeId: '', nombre: '' });
  const [almacenForm, setAlmacenForm] = useState({ sedeId: '', codigo: '', nombre: '', direccion: '' });
  const [rutaForm, setRutaForm] = useState({ almacenId: '', nombre: '', zona: '', tiempoEstimadoHrs: 24 });

  const loadAll = async (q = search) => {
    setLoading(true);
    setError('');
    try {
      const params = { page: 0, size: 50, search: q.trim() || undefined };
      const [s, d, a, r] = await Promise.all([
        getSedes(params),
        getDepartamentos(params),
        getAlmacenes(params),
        getRutas(params),
      ]);
      setSedes(s.content);
      setDepartamentos(d.content);
      setAlmacenes(a.content);
      setRutas(r.content);
      if (s.content.length > 0) {
        setDeptoForm((prev) => ({ ...prev, sedeId: prev.sedeId || s.content[0].id }));
        setAlmacenForm((prev) => ({ ...prev, sedeId: prev.sedeId || s.content[0].id }));
      }
      if (a.content.length > 0) {
        setRutaForm((prev) => ({ ...prev, almacenId: prev.almacenId || a.content[0].id }));
      }
    } catch {
      setError('No se pudo cargar la estructura organizacional.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll('');
  }, []);

  const cancelEdit = () => {
    setEditingId(null);
    setSedeForm({ nombre: '', tipo: 'COMERCIAL', direccion: '' });
    setDeptoForm((prev) => ({ ...prev, nombre: '' }));
    setAlmacenForm((prev) => ({ ...prev, codigo: '', nombre: '', direccion: '' }));
    setRutaForm((prev) => ({ ...prev, nombre: '', zona: '', tiempoEstimadoHrs: 24 }));
  };

  const sedeNombre = (id: string) => sedes.find((s) => s.id === id)?.nombre || id;
  const almacenNombre = (id: string) => almacenes.find((a) => a.id === id)?.nombre || id;

  const extractErr = (err: unknown) => {
    const e = err as { response?: { data?: { message?: string; error?: string } } };
    return e.response?.data?.message || e.response?.data?.error || 'Error al guardar el registro.';
  };

  const handleSaveSede = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      if (editingId) {
        await updateSede(editingId, sedeForm);
      } else {
        await createSede(sedeForm);
      }
      cancelEdit();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    } finally {
      setSaving(false);
    }
  };

  const handleSaveDepto = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      if (editingId) {
        await updateDepartamento(editingId, deptoForm);
      } else {
        await createDepartamento(deptoForm);
      }
      cancelEdit();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    } finally {
      setSaving(false);
    }
  };

  const handleSaveAlmacen = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      if (editingId) {
        await updateAlmacen(editingId, almacenForm);
      } else {
        await createAlmacen(almacenForm);
      }
      cancelEdit();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    } finally {
      setSaving(false);
    }
  };

  const handleSaveRuta = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = { ...rutaForm, tiempoEstimadoHrs: Number(rutaForm.tiempoEstimadoHrs) };
      if (editingId) {
        await updateRuta(editingId, payload);
      } else {
        await createRuta(payload);
      }
      cancelEdit();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDeactivate = async (action: () => Promise<unknown>) => {
    setError('');
    try {
      await action();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    }
  };

  const tabs = [
    { id: 'sedes' as Tab, label: `Sedes (${sedes.length})`, icon: Building2 },
    { id: 'departamentos' as Tab, label: `Departamentos (${departamentos.length})`, icon: Layers },
    { id: 'almacenes' as Tab, label: `Almacenes (${almacenes.length})`, icon: Warehouse },
    { id: 'rutas' as Tab, label: `Rutas (${rutas.length})`, icon: Truck },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Estructura Organizacional</h1>
          <p className="text-sm text-slate-400">Gestión CRUD con baja lógica de sedes, departamentos, almacenes y rutas (M2).</p>
        </div>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            loadAll(search);
          }}
          className="flex gap-2"
        >
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Buscar..."
            className="px-3 py-2 rounded-lg bg-slate-900 border border-slate-700 text-sm text-white w-56"
          />
          <button
            type="submit"
            className="flex items-center gap-1.5 px-3 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-sm text-slate-200 cursor-pointer"
          >
            <Search className="w-4 h-4" />
            Buscar
          </button>
        </form>
      </div>

      <div className="flex flex-wrap gap-2 border-b border-slate-800 pb-3">
        {tabs.map((t) => {
          const Icon = t.icon;
          const active = tab === t.id;
          return (
            <button
              key={t.id}
              onClick={() => {
                setTab(t.id);
                cancelEdit();
              }}
              className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition cursor-pointer ${
                active ? 'bg-indigo-600 text-white' : 'bg-slate-900 text-slate-300 hover:bg-slate-800'
              }`}
            >
              <Icon className="w-4 h-4" />
              {t.label}
            </button>
          );
        })}
      </div>

      {error && (
        <div className="p-3 rounded-lg bg-red-500/10 border border-red-500/30 text-red-300 text-sm">
          {error}
        </div>
      )}

      {loading ? (
        <p className="text-slate-400 text-sm">Cargando datos...</p>
      ) : (
        <>
          {tab === 'sedes' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveSede} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Nombre</label>
                  <input
                    required
                    value={sedeForm.nombre}
                    onChange={(e) => setSedeForm({ ...sedeForm, nombre: e.target.value })}
                    placeholder="Ej. Sede Guadalajara"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Tipo</label>
                  <select
                    value={sedeForm.tipo}
                    onChange={(e) => setSedeForm({ ...sedeForm, tipo: e.target.value as TipoSede })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  >
                    <option value="ADMINISTRATIVA">ADMINISTRATIVA</option>
                    <option value="ALMACEN">ALMACEN</option>
                    <option value="COMERCIAL">COMERCIAL</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Dirección</label>
                  <input
                    required
                    value={sedeForm.direccion}
                    onChange={(e) => setSedeForm({ ...sedeForm, direccion: e.target.value })}
                    placeholder="Av. Vallarta 1200"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div className="flex gap-2">
                  <button
                    type="submit"
                    disabled={saving}
                    className="flex-1 flex items-center justify-center gap-2 px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium cursor-pointer disabled:opacity-50"
                  >
                    <Plus className="w-4 h-4" />
                    {editingId ? 'Guardar' : 'Agregar sede'}
                  </button>
                  {editingId && (
                    <button type="button" onClick={cancelEdit} className="px-3 py-2 rounded-lg bg-slate-800 text-slate-300 cursor-pointer">
                      <X className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </form>

              <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden">
                <table className="w-full text-sm text-left">
                  <thead className="bg-slate-800/60 text-slate-300">
                    <tr>
                      <th className="px-4 py-3">Nombre</th>
                      <th className="px-4 py-3">Tipo</th>
                      <th className="px-4 py-3">Dirección</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {sedes.map((s) => (
                      <tr key={s.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-medium text-white">{s.nombre}</td>
                        <td className="px-4 py-3 text-indigo-300">{s.tipo}</td>
                        <td className="px-4 py-3 text-slate-300">{s.direccion}</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${s.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {s.activo ? 'Activa' : 'Inactiva'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(s.id);
                              setSedeForm({ nombre: s.nombre, tipo: s.tipo, direccion: s.direccion });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {s.activo && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateSede(s.id))}
                              className="p-1.5 rounded bg-red-500/20 hover:bg-red-500/40 text-red-300 cursor-pointer"
                              title="Desactivar"
                            >
                              <Ban className="w-3.5 h-3.5" />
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

          {tab === 'departamentos' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveDepto} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-3 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Sede</label>
                  <select
                    required
                    value={deptoForm.sedeId}
                    onChange={(e) => setDeptoForm({ ...deptoForm, sedeId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  >
                    {sedes.map((s) => (
                      <option key={s.id} value={s.id}>{s.nombre}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Nombre del departamento</label>
                  <input
                    required
                    value={deptoForm.nombre}
                    onChange={(e) => setDeptoForm({ ...deptoForm, nombre: e.target.value })}
                    placeholder="Ej. Compras Corporativas"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div className="flex gap-2">
                  <button
                    type="submit"
                    disabled={saving}
                    className="flex-1 flex items-center justify-center gap-2 px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium cursor-pointer disabled:opacity-50"
                  >
                    <Plus className="w-4 h-4" />
                    {editingId ? 'Guardar' : 'Agregar departamento'}
                  </button>
                  {editingId && (
                    <button type="button" onClick={cancelEdit} className="px-3 py-2 rounded-lg bg-slate-800 text-slate-300 cursor-pointer">
                      <X className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </form>

              <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden">
                <table className="w-full text-sm text-left">
                  <thead className="bg-slate-800/60 text-slate-300">
                    <tr>
                      <th className="px-4 py-3">Departamento</th>
                      <th className="px-4 py-3">Sede</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {departamentos.map((d) => (
                      <tr key={d.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-medium text-white">{d.nombre}</td>
                        <td className="px-4 py-3 text-slate-300">{sedeNombre(d.sedeId)}</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${d.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {d.activo ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(d.id);
                              setDeptoForm({ sedeId: d.sedeId, nombre: d.nombre });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {d.activo && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateDepartamento(d.id))}
                              className="p-1.5 rounded bg-red-500/20 hover:bg-red-500/40 text-red-300 cursor-pointer"
                              title="Desactivar"
                            >
                              <Ban className="w-3.5 h-3.5" />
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

          {tab === 'almacenes' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveAlmacen} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-5 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Sede</label>
                  <select
                    required
                    value={almacenForm.sedeId}
                    onChange={(e) => setAlmacenForm({ ...almacenForm, sedeId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  >
                    {sedes.map((s) => (
                      <option key={s.id} value={s.id}>{s.nombre}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Código</label>
                  <input
                    required
                    value={almacenForm.codigo}
                    onChange={(e) => setAlmacenForm({ ...almacenForm, codigo: e.target.value })}
                    placeholder="ALM-GDL-01"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Nombre</label>
                  <input
                    required
                    value={almacenForm.nombre}
                    onChange={(e) => setAlmacenForm({ ...almacenForm, nombre: e.target.value })}
                    placeholder="Almacén Occidente"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Dirección</label>
                  <input
                    required
                    value={almacenForm.direccion}
                    onChange={(e) => setAlmacenForm({ ...almacenForm, direccion: e.target.value })}
                    placeholder="Parque Industrial Sur"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div className="flex gap-2">
                  <button
                    type="submit"
                    disabled={saving}
                    className="flex-1 flex items-center justify-center gap-2 px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium cursor-pointer disabled:opacity-50"
                  >
                    <Plus className="w-4 h-4" />
                    {editingId ? 'Guardar' : 'Agregar'}
                  </button>
                  {editingId && (
                    <button type="button" onClick={cancelEdit} className="px-3 py-2 rounded-lg bg-slate-800 text-slate-300 cursor-pointer">
                      <X className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </form>

              <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden">
                <table className="w-full text-sm text-left">
                  <thead className="bg-slate-800/60 text-slate-300">
                    <tr>
                      <th className="px-4 py-3">Código</th>
                      <th className="px-4 py-3">Nombre</th>
                      <th className="px-4 py-3">Sede</th>
                      <th className="px-4 py-3">Dirección</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {almacenes.map((a) => (
                      <tr key={a.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-mono text-indigo-300">{a.codigo}</td>
                        <td className="px-4 py-3 font-medium text-white">{a.nombre}</td>
                        <td className="px-4 py-3 text-slate-300">{sedeNombre(a.sedeId)}</td>
                        <td className="px-4 py-3 text-slate-300">{a.direccion}</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${a.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {a.activo ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(a.id);
                              setAlmacenForm({ sedeId: a.sedeId, codigo: a.codigo, nombre: a.nombre, direccion: a.direccion });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {a.activo && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateAlmacen(a.id))}
                              className="p-1.5 rounded bg-red-500/20 hover:bg-red-500/40 text-red-300 cursor-pointer"
                              title="Desactivar"
                            >
                              <Ban className="w-3.5 h-3.5" />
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

          {tab === 'rutas' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveRuta} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-5 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Almacén origen</label>
                  <select
                    required
                    value={rutaForm.almacenId}
                    onChange={(e) => setRutaForm({ ...rutaForm, almacenId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  >
                    {almacenes.map((a) => (
                      <option key={a.id} value={a.id}>{a.nombre}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Nombre de ruta</label>
                  <input
                    required
                    value={rutaForm.nombre}
                    onChange={(e) => setRutaForm({ ...rutaForm, nombre: e.target.value })}
                    placeholder="Ruta Bajío Express"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Zona</label>
                  <input
                    required
                    value={rutaForm.zona}
                    onChange={(e) => setRutaForm({ ...rutaForm, zona: e.target.value })}
                    placeholder="Centro-Bajío"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Tiempo estimado (hrs)</label>
                  <input
                    required
                    type="number"
                    min={1}
                    value={rutaForm.tiempoEstimadoHrs}
                    onChange={(e) => setRutaForm({ ...rutaForm, tiempoEstimadoHrs: Number(e.target.value) })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div className="flex gap-2">
                  <button
                    type="submit"
                    disabled={saving}
                    className="flex-1 flex items-center justify-center gap-2 px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium cursor-pointer disabled:opacity-50"
                  >
                    <Plus className="w-4 h-4" />
                    {editingId ? 'Guardar' : 'Agregar'}
                  </button>
                  {editingId && (
                    <button type="button" onClick={cancelEdit} className="px-3 py-2 rounded-lg bg-slate-800 text-slate-300 cursor-pointer">
                      <X className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </form>

              <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden">
                <table className="w-full text-sm text-left">
                  <thead className="bg-slate-800/60 text-slate-300">
                    <tr>
                      <th className="px-4 py-3">Ruta</th>
                      <th className="px-4 py-3">Almacén</th>
                      <th className="px-4 py-3">Zona</th>
                      <th className="px-4 py-3">Tiempo est.</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {rutas.map((r) => (
                      <tr key={r.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-medium text-white">{r.nombre}</td>
                        <td className="px-4 py-3 text-slate-300">{almacenNombre(r.almacenId)}</td>
                        <td className="px-4 py-3 text-slate-300">{r.zona}</td>
                        <td className="px-4 py-3 text-slate-300">{r.tiempoEstimadoHrs} hrs</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${r.activa ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {r.activa ? 'Activa' : 'Inactiva'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(r.id);
                              setRutaForm({ almacenId: r.almacenId, nombre: r.nombre, zona: r.zona, tiempoEstimadoHrs: r.tiempoEstimadoHrs });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {r.activa && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateRuta(r.id))}
                              className="p-1.5 rounded bg-red-500/20 hover:bg-red-500/40 text-red-300 cursor-pointer"
                              title="Desactivar"
                            >
                              <Ban className="w-3.5 h-3.5" />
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
        </>
      )}
    </div>
  );
}
