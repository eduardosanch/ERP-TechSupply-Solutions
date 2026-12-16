import { useEffect, useState } from 'react';
import { Package, Tags, Factory, Briefcase, Plus, Search, Pencil, Ban, X } from 'lucide-react';
import {
  type Categoria,
  type Proveedor,
  type Producto,
  type Cliente,
  getCategorias,
  createCategoria,
  updateCategoria,
  deactivateCategoria,
  getProveedores,
  createProveedor,
  updateProveedor,
  deactivateProveedor,
  getProductos,
  createProducto,
  updateProducto,
  deactivateProducto,
  getClientes,
  createCliente,
  updateCliente,
  deactivateCliente,
} from '../api/maestra';

type Tab = 'productos' | 'categorias' | 'proveedores' | 'clientes';

export default function CatalogosPage() {
  const [tab, setTab] = useState<Tab>('productos');
  const [productos, setProductos] = useState<Producto[]>([]);
  const [categorias, setCategorias] = useState<Categoria[]>([]);
  const [proveedores, setProveedores] = useState<Proveedor[]>([]);
  const [clientes, setClientes] = useState<Cliente[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [editingId, setEditingId] = useState<string | null>(null);

  const [prodForm, setProdForm] = useState({
    categoriaId: '',
    proveedorId: '',
    sku: '',
    codigoBarras: '',
    nombre: '',
    precioCompraBase: 0,
    precioVenta: 0,
    stockMinimo: 5,
    diasObsolescencia: 365,
  });
  const [catForm, setCatForm] = useState({ nombre: '', categoriaPadreId: '' });
  const [provForm, setProvForm] = useState({
    rfc: '',
    razonSocial: '',
    contacto: '',
    telefono: '',
    email: '',
    calificacion: 5,
    tiempoEntregaPromDias: 3,
  });
  const [cliForm, setCliForm] = useState({
    rfc: '',
    razonSocial: '',
    email: '',
    direccionEntrega: '',
    limiteCredito: 50000,
    diasCredito: 30,
  });

  const loadAll = async (q = search) => {
    setLoading(true);
    setError('');
    try {
      const params = { page: 0, size: 50, search: q.trim() || undefined };
      const [p, c, pr, cl] = await Promise.all([
        getProductos(params),
        getCategorias(params),
        getProveedores(params),
        getClientes(params),
      ]);
      setProductos(p.content);
      setCategorias(c.content);
      setProveedores(pr.content);
      setClientes(cl.content);
      if (c.content.length > 0) {
        setProdForm((prev) => ({ ...prev, categoriaId: prev.categoriaId || c.content[0].id }));
      }
      if (pr.content.length > 0) {
        setProdForm((prev) => ({ ...prev, proveedorId: prev.proveedorId || pr.content[0].id }));
      }
    } catch {
      setError('No se pudieron cargar los catálogos comerciales.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll('');
  }, []);

  const cancelEdit = () => {
    setEditingId(null);
    setProdForm((prev) => ({ ...prev, sku: '', codigoBarras: '', nombre: '', precioCompraBase: 0, precioVenta: 0 }));
    setCatForm({ nombre: '', categoriaPadreId: '' });
    setProvForm({ rfc: '', razonSocial: '', contacto: '', telefono: '', email: '', calificacion: 5, tiempoEntregaPromDias: 3 });
    setCliForm({ rfc: '', razonSocial: '', email: '', direccionEntrega: '', limiteCredito: 50000, diasCredito: 30 });
  };

  const catNombre = (id: string | null) =>
    id ? categorias.find((c) => c.id === id)?.nombre || id : 'Raíz';
  const provNombre = (id: string) =>
    proveedores.find((p) => p.id === id)?.razonSocial || id;

  const money = (val: number) =>
    `$${Number(val ?? 0).toLocaleString('es-MX', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;

  const extractErr = (err: unknown) => {
    const e = err as { response?: { data?: { message?: string; error?: string } } };
    return e.response?.data?.message || e.response?.data?.error || 'Error al guardar el registro.';
  };

  const handleSaveProducto = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = {
        ...prodForm,
        codigoBarras: prodForm.codigoBarras || undefined,
        precioCompraBase: Number(prodForm.precioCompraBase),
        precioVenta: Number(prodForm.precioVenta),
        stockMinimo: Number(prodForm.stockMinimo),
        diasObsolescencia: Number(prodForm.diasObsolescencia),
      };
      if (editingId) {
        await updateProducto(editingId, payload);
      } else {
        await createProducto(payload);
      }
      cancelEdit();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    } finally {
      setSaving(false);
    }
  };

  const handleSaveCategoria = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = { nombre: catForm.nombre, categoriaPadreId: catForm.categoriaPadreId || null };
      if (editingId) {
        await updateCategoria(editingId, payload);
      } else {
        await createCategoria(payload);
      }
      cancelEdit();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    } finally {
      setSaving(false);
    }
  };

  const handleSaveProveedor = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = {
        ...provForm,
        contacto: provForm.contacto || undefined,
        telefono: provForm.telefono || undefined,
        email: provForm.email || undefined,
        calificacion: Number(provForm.calificacion),
        tiempoEntregaPromDias: Number(provForm.tiempoEntregaPromDias),
      };
      if (editingId) {
        await updateProveedor(editingId, payload);
      } else {
        await createProveedor(payload);
      }
      cancelEdit();
      await loadAll();
    } catch (err) {
      setError(extractErr(err));
    } finally {
      setSaving(false);
    }
  };

  const handleSaveCliente = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      const payload = {
        ...cliForm,
        limiteCredito: Number(cliForm.limiteCredito),
        diasCredito: Number(cliForm.diasCredito),
      };
      if (editingId) {
        await updateCliente(editingId, payload);
      } else {
        await createCliente(payload);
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
    { id: 'productos' as Tab, label: `Productos (${productos.length})`, icon: Package },
    { id: 'categorias' as Tab, label: `Categorías (${categorias.length})`, icon: Tags },
    { id: 'proveedores' as Tab, label: `Proveedores (${proveedores.length})`, icon: Factory },
    { id: 'clientes' as Tab, label: `Clientes (${clientes.length})`, icon: Briefcase },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Catálogos Comerciales</h1>
          <p className="text-sm text-slate-400">Gestión CRUD con baja lógica de productos, categorías, proveedores y clientes (M2).</p>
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
        <p className="text-slate-400 text-sm">Cargando catálogos...</p>
      ) : (
        <>
          {tab === 'productos' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveProducto} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">SKU</label>
                  <input
                    required
                    value={prodForm.sku}
                    onChange={(e) => setProdForm({ ...prodForm, sku: e.target.value })}
                    placeholder="MON-27-4K"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div className="md:col-span-2">
                  <label className="block text-xs text-slate-400 mb-1">Nombre del producto</label>
                  <input
                    required
                    value={prodForm.nombre}
                    onChange={(e) => setProdForm({ ...prodForm, nombre: e.target.value })}
                    placeholder="Monitor UltraSharp 27 4K"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Categoría</label>
                  <select
                    required
                    value={prodForm.categoriaId}
                    onChange={(e) => setProdForm({ ...prodForm, categoriaId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  >
                    {categorias.map((c) => (
                      <option key={c.id} value={c.id}>{c.nombre}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Proveedor</label>
                  <select
                    required
                    value={prodForm.proveedorId}
                    onChange={(e) => setProdForm({ ...prodForm, proveedorId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  >
                    {proveedores.map((p) => (
                      <option key={p.id} value={p.id}>{p.razonSocial}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Precio compra</label>
                  <input
                    required
                    type="number"
                    step="0.01"
                    min={0}
                    value={prodForm.precioCompraBase}
                    onChange={(e) => setProdForm({ ...prodForm, precioCompraBase: Number(e.target.value) })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Precio venta</label>
                  <input
                    required
                    type="number"
                    step="0.01"
                    min={0}
                    value={prodForm.precioVenta}
                    onChange={(e) => setProdForm({ ...prodForm, precioVenta: Number(e.target.value) })}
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

              <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
                <table className="w-full text-sm text-left">
                  <thead className="bg-slate-800/60 text-slate-300">
                    <tr>
                      <th className="px-4 py-3">SKU</th>
                      <th className="px-4 py-3">Producto</th>
                      <th className="px-4 py-3">Categoría</th>
                      <th className="px-4 py-3">Proveedor</th>
                      <th className="px-4 py-3">Costo</th>
                      <th className="px-4 py-3">Venta</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {productos.map((p) => (
                      <tr key={p.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-mono text-indigo-300">{p.sku}</td>
                        <td className="px-4 py-3 font-medium text-white">{p.nombre}</td>
                        <td className="px-4 py-3 text-slate-300">{catNombre(p.categoriaId)}</td>
                        <td className="px-4 py-3 text-slate-300">{provNombre(p.proveedorId)}</td>
                        <td className="px-4 py-3 text-slate-300">{money(p.precioCompraBase)}</td>
                        <td className="px-4 py-3 font-medium text-emerald-300">{money(p.precioVenta)}</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${p.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {p.activo ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(p.id);
                              setProdForm({
                                categoriaId: p.categoriaId,
                                proveedorId: p.proveedorId,
                                sku: p.sku,
                                codigoBarras: p.codigoBarras || '',
                                nombre: p.nombre,
                                precioCompraBase: p.precioCompraBase,
                                precioVenta: p.precioVenta,
                                stockMinimo: p.stockMinimo,
                                diasObsolescencia: p.diasObsolescencia,
                              });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {p.activo && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateProducto(p.id))}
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

          {tab === 'categorias' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveCategoria} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-3 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Nombre</label>
                  <input
                    required
                    value={catForm.nombre}
                    onChange={(e) => setCatForm({ ...catForm, nombre: e.target.value })}
                    placeholder="Ej. Monitores y Pantallas"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Categoría padre (opcional)</label>
                  <select
                    value={catForm.categoriaPadreId}
                    onChange={(e) => setCatForm({ ...catForm, categoriaPadreId: e.target.value })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  >
                    <option value="">Sin categoría padre (Raíz)</option>
                    {categorias.map((c) => (
                      <option key={c.id} value={c.id}>{c.nombre}</option>
                    ))}
                  </select>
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
                      <th className="px-4 py-3">Nombre</th>
                      <th className="px-4 py-3">Nivel</th>
                      <th className="px-4 py-3">Categoría padre</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {categorias.map((c) => (
                      <tr key={c.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-medium text-white">{c.nombre}</td>
                        <td className="px-4 py-3 text-indigo-300">Nivel {c.nivel}</td>
                        <td className="px-4 py-3 text-slate-300">{catNombre(c.categoriaPadreId)}</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${c.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {c.activo ? 'Activa' : 'Inactiva'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(c.id);
                              setCatForm({ nombre: c.nombre, categoriaPadreId: c.categoriaPadreId || '' });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {c.activo && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateCategoria(c.id))}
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

          {tab === 'proveedores' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveProveedor} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">RFC (12-13 chars)</label>
                  <input
                    required
                    minLength={12}
                    maxLength={13}
                    value={provForm.rfc}
                    onChange={(e) => setProvForm({ ...provForm, rfc: e.target.value.toUpperCase() })}
                    placeholder="DEL010203XYZ"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div className="md:col-span-2">
                  <label className="block text-xs text-slate-400 mb-1">Razón social</label>
                  <input
                    required
                    value={provForm.razonSocial}
                    onChange={(e) => setProvForm({ ...provForm, razonSocial: e.target.value })}
                    placeholder="Mayorista Tech del Norte S.A."
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Email</label>
                  <input
                    type="email"
                    value={provForm.email}
                    onChange={(e) => setProvForm({ ...provForm, email: e.target.value })}
                    placeholder="ventas@proveedor.mx"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Contacto</label>
                  <input
                    value={provForm.contacto}
                    onChange={(e) => setProvForm({ ...provForm, contacto: e.target.value })}
                    placeholder="Lic. Laura Gómez"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Calificación (0-5)</label>
                  <input
                    type="number"
                    step="0.1"
                    min={0}
                    max={5}
                    value={provForm.calificacion}
                    onChange={(e) => setProvForm({ ...provForm, calificacion: Number(e.target.value) })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Entrega prom. (días)</label>
                  <input
                    type="number"
                    min={0}
                    value={provForm.tiempoEntregaPromDias}
                    onChange={(e) => setProvForm({ ...provForm, tiempoEntregaPromDias: Number(e.target.value) })}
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

              <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
                <table className="w-full text-sm text-left">
                  <thead className="bg-slate-800/60 text-slate-300">
                    <tr>
                      <th className="px-4 py-3">RFC</th>
                      <th className="px-4 py-3">Razón social</th>
                      <th className="px-4 py-3">Email</th>
                      <th className="px-4 py-3">Calif.</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {proveedores.map((p) => (
                      <tr key={p.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-mono text-indigo-300">{p.rfc}</td>
                        <td className="px-4 py-3 font-medium text-white">{p.razonSocial}</td>
                        <td className="px-4 py-3 text-slate-300">{p.email || '—'}</td>
                        <td className="px-4 py-3 text-amber-300">{p.calificacion ?? '—'}</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${p.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {p.activo ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(p.id);
                              setProvForm({
                                rfc: p.rfc,
                                razonSocial: p.razonSocial,
                                contacto: p.contacto || '',
                                telefono: p.telefono || '',
                                email: p.email || '',
                                calificacion: p.calificacion ?? 5,
                                tiempoEntregaPromDias: p.tiempoEntregaPromDias ?? 3,
                              });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {p.activo && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateProveedor(p.id))}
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

          {tab === 'clientes' && (
            <div className="space-y-6">
              <form onSubmit={handleSaveCliente} className="bg-slate-900 border border-slate-800 rounded-xl p-4 grid grid-cols-1 md:grid-cols-4 gap-3 items-end">
                <div>
                  <label className="block text-xs text-slate-400 mb-1">RFC (12-13 chars)</label>
                  <input
                    required
                    minLength={12}
                    maxLength={13}
                    value={cliForm.rfc}
                    onChange={(e) => setCliForm({ ...cliForm, rfc: e.target.value.toUpperCase() })}
                    placeholder="EMP190512ABC"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Razón social</label>
                  <input
                    required
                    value={cliForm.razonSocial}
                    onChange={(e) => setCliForm({ ...cliForm, razonSocial: e.target.value })}
                    placeholder="Corporativo Alfa S.A."
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Email</label>
                  <input
                    required
                    type="email"
                    value={cliForm.email}
                    onChange={(e) => setCliForm({ ...cliForm, email: e.target.value })}
                    placeholder="compras@alfa.mx"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Dirección de entrega</label>
                  <input
                    required
                    value={cliForm.direccionEntrega}
                    onChange={(e) => setCliForm({ ...cliForm, direccionEntrega: e.target.value })}
                    placeholder="Av. Reforma 450, CDMX"
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Límite de crédito</label>
                  <input
                    required
                    type="number"
                    min={0}
                    step="0.01"
                    value={cliForm.limiteCredito}
                    onChange={(e) => setCliForm({ ...cliForm, limiteCredito: Number(e.target.value) })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div>
                  <label className="block text-xs text-slate-400 mb-1">Días de crédito</label>
                  <input
                    required
                    type="number"
                    min={0}
                    value={cliForm.diasCredito}
                    onChange={(e) => setCliForm({ ...cliForm, diasCredito: Number(e.target.value) })}
                    className="w-full px-3 py-2 rounded-lg bg-slate-950 border border-slate-700 text-sm text-white"
                  />
                </div>
                <div className="md:col-span-2 flex gap-2">
                  <button
                    type="submit"
                    disabled={saving}
                    className="flex-1 flex items-center justify-center gap-2 px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium cursor-pointer disabled:opacity-50"
                  >
                    <Plus className="w-4 h-4" />
                    {editingId ? 'Guardar' : 'Agregar cliente'}
                  </button>
                  {editingId && (
                    <button type="button" onClick={cancelEdit} className="px-3 py-2 rounded-lg bg-slate-800 text-slate-300 cursor-pointer">
                      <X className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </form>

              <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
                <table className="w-full text-sm text-left">
                  <thead className="bg-slate-800/60 text-slate-300">
                    <tr>
                      <th className="px-4 py-3">RFC</th>
                      <th className="px-4 py-3">Razón social</th>
                      <th className="px-4 py-3">Email</th>
                      <th className="px-4 py-3">Límite crédito</th>
                      <th className="px-4 py-3">Estado</th>
                      <th className="px-4 py-3 text-right">Acciones</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800">
                    {clientes.map((c) => (
                      <tr key={c.id} className="hover:bg-slate-800/30">
                        <td className="px-4 py-3 font-mono text-indigo-300">{c.rfc}</td>
                        <td className="px-4 py-3 font-medium text-white">{c.razonSocial}</td>
                        <td className="px-4 py-3 text-slate-300">{c.email}</td>
                        <td className="px-4 py-3 text-emerald-300">{money(c.limiteCredito)}</td>
                        <td className="px-4 py-3">
                          <span className={`px-2 py-0.5 rounded text-xs ${c.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-slate-700 text-slate-300'}`}>
                            {c.activo ? 'Activo' : 'Inactivo'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-right space-x-2">
                          <button
                            onClick={() => {
                              setEditingId(c.id);
                              setCliForm({
                                rfc: c.rfc,
                                razonSocial: c.razonSocial,
                                email: c.email,
                                direccionEntrega: c.direccionEntrega,
                                limiteCredito: c.limiteCredito,
                                diasCredito: c.diasCredito,
                              });
                            }}
                            className="p-1.5 rounded bg-slate-800 hover:bg-slate-700 text-slate-200 cursor-pointer"
                            title="Editar"
                          >
                            <Pencil className="w-3.5 h-3.5" />
                          </button>
                          {c.activo && (
                            <button
                              onClick={() => handleDeactivate(() => deactivateCliente(c.id))}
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
