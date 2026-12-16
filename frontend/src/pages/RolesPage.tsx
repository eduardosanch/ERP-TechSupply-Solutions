import { useEffect, useState } from 'react';
import { Save, AlertCircle, CheckCircle2 } from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

interface RolItem {
  id: string;
  nombre: string;
  descripcion: string;
  activo: boolean;
  permisos: string[];
}

interface PermisoItem {
  id: string;
  modulo: string;
  recurso: string;
  accion: string;
  codigo: string;
}

export default function RolesPage() {
  const { hasPermission } = useAuth();
  const [roles, setRoles] = useState<RolItem[]>([]);
  const [permisos, setPermisos] = useState<PermisoItem[]>([]);
  const [selectedRolId, setSelectedRolId] = useState<string>('');
  const [checkedPermisos, setCheckedPermisos] = useState<string[]>([]);
  const [error, setError] = useState('');
  const [savedMsg, setSavedMsg] = useState('');

  const cargar = async () => {
    try {
      const [rRes, pRes] = await Promise.all([
        api.get<RolItem[]>('/roles'),
        api.get<PermisoItem[]>('/permisos'),
      ]);
      setRoles(rRes.data);
      setPermisos(pRes.data);
      if (rRes.data.length > 0 && !selectedRolId) {
        selectRol(rRes.data[0], pRes.data);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al cargar roles');
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const selectRol = (rol: RolItem, allPermisos = permisos) => {
    setSelectedRolId(rol.id);
    setSavedMsg('');
    const ids = allPermisos
      .filter((p) => rol.permisos.includes(p.codigo))
      .map((p) => p.id);
    setCheckedPermisos(ids);
  };

  const togglePermiso = (permisoId: string) => {
    setCheckedPermisos((prev) =>
      prev.includes(permisoId) ? prev.filter((id) => id !== permisoId) : [...prev, permisoId]
    );
  };

  const handleSave = async () => {
    setError('');
    setSavedMsg('');
    try {
      await api.put(`/roles/${selectedRolId}/permisos`, { permisosIds: checkedPermisos });
      setSavedMsg('Permisos actualizados y registrados en bitácora');
      const rRes = await api.get<RolItem[]>('/roles');
      setRoles(rRes.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al guardar permisos');
    }
  };

  const selectedRol = roles.find((r) => r.id === selectedRolId);

  return (
    <div className="max-w-5xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white">Roles y Permisos</h1>
        <p className="text-sm text-slate-400">Matriz de control de acceso RBAC</p>
      </div>

      {error && (
        <div className="flex items-center gap-2 rounded-lg bg-red-500/10 border border-red-500/30 px-4 py-3 text-sm text-red-300">
          <AlertCircle className="w-4 h-4 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {savedMsg && (
        <div className="flex items-center gap-2 rounded-lg bg-emerald-500/10 border border-emerald-500/30 px-4 py-3 text-sm text-emerald-300">
          <CheckCircle2 className="w-4 h-4 shrink-0" />
          <span>{savedMsg}</span>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-slate-900 border border-slate-800 rounded-xl p-4 space-y-2">
          <h2 className="text-xs font-semibold uppercase text-slate-400 px-2">Roles</h2>
          {roles.map((r) => (
            <button
              key={r.id}
              onClick={() => selectRol(r)}
              className={`w-full text-left px-3 py-2.5 rounded-lg text-sm transition cursor-pointer ${
                r.id === selectedRolId
                  ? 'bg-indigo-600 text-white'
                  : 'text-slate-300 hover:bg-slate-800'
              }`}
            >
              <div className="font-medium">{r.nombre}</div>
              <div className="text-xs opacity-75">{r.permisos.length} permisos</div>
            </button>
          ))}
        </div>

        <div className="md:col-span-2 bg-slate-900 border border-slate-800 rounded-xl p-6 space-y-4">
          <div className="flex items-center justify-between border-b border-slate-800 pb-4">
            <div>
              <h2 className="text-lg font-semibold text-white">{selectedRol?.nombre}</h2>
              <p className="text-xs text-slate-400">{selectedRol?.descripcion}</p>
            </div>
            {hasPermission('SEGURIDAD:ROL:UPDATE') && selectedRol && (
              <button
                onClick={handleSave}
                className="flex items-center gap-2 px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium cursor-pointer"
              >
                <Save className="w-4 h-4" />
                Guardar cambios
              </button>
            )}
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            {permisos.map((p) => (
              <label
                key={p.id}
                className={`flex items-center gap-2.5 p-3 rounded-lg border text-xs cursor-pointer ${
                  checkedPermisos.includes(p.id)
                    ? 'bg-indigo-600/15 border-indigo-500/60 text-indigo-200'
                    : 'bg-slate-950 border-slate-800 text-slate-300'
                }`}
              >
                <input
                  type="checkbox"
                  disabled={!hasPermission('SEGURIDAD:ROL:UPDATE')}
                  checked={checkedPermisos.includes(p.id)}
                  onChange={() => togglePermiso(p.id)}
                  className="accent-indigo-500"
                />
                <span className="font-mono">{p.codigo}</span>
              </label>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
