import { useEffect, useState, type FormEvent } from 'react';
import { UserPlus, UserX, AlertCircle } from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

interface UsuarioItem {
  id: string;
  username: string;
  email: string;
  sedeId: string | null;
  activo: boolean;
  ultimoAcceso: string | null;
  creadoEn: string;
  roles: string[];
}

interface RolOption {
  id: string;
  nombre: string;
}

export default function UsuariosPage() {
  const { user: currentUser, hasPermission } = useAuth();
  const [usuarios, setUsuarios] = useState<UsuarioItem[]>([]);
  const [roles, setRoles] = useState<RolOption[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);

  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [selectedRoles, setSelectedRoles] = useState<string[]>([]);

  const cargar = async () => {
    setLoading(true);
    setError('');
    try {
      const [uRes, rRes] = await Promise.all([
        api.get<UsuarioItem[]>('/usuarios'),
        api.get<RolOption[]>('/roles'),
      ]);
      setUsuarios(uRes.data);
      setRoles(rRes.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al cargar usuarios');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const toggleRole = (rolId: string) => {
    setSelectedRoles((prev) =>
      prev.includes(rolId) ? prev.filter((id) => id !== rolId) : [...prev, rolId]
    );
  };

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    setError('');
    if (selectedRoles.length === 0) {
      setError('Selecciona al menos un rol');
      return;
    }
    try {
      await api.post('/usuarios', {
        username,
        email,
        password,
        rolesIds: selectedRoles,
      });
      setUsername('');
      setEmail('');
      setPassword('');
      setSelectedRoles([]);
      setShowForm(false);
      await cargar();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al crear usuario');
    }
  };

  const handleDesactivar = async (id: string, uname: string) => {
    if (!confirm(`¿Desactivar al usuario "${uname}"?`)) return;
    try {
      await api.delete(`/usuarios/${id}`);
      await cargar();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al desactivar usuario');
    }
  };

  return (
    <div className="max-w-5xl space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-white">Usuarios</h1>
          <p className="text-sm text-slate-400">Gestión de cuentas y asignación de roles RBAC</p>
        </div>
        {hasPermission('SEGURIDAD:USUARIO:CREATE') && (
          <button
            onClick={() => setShowForm((v) => !v)}
            className="flex items-center gap-2 px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium transition cursor-pointer"
          >
            <UserPlus className="w-4 h-4" />
            {showForm ? 'Cancelar' : 'Nuevo usuario'}
          </button>
        )}
      </div>

      {error && (
        <div className="flex items-center gap-2 rounded-lg bg-red-500/10 border border-red-500/30 px-4 py-3 text-sm text-red-300">
          <AlertCircle className="w-4 h-4 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {showForm && (
        <form onSubmit={handleCreate} className="bg-slate-900 border border-slate-800 rounded-xl p-6 space-y-4">
          <h2 className="text-base font-semibold text-white">Crear nuevo usuario</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <input
              type="text"
              required
              minLength={3}
              placeholder="Username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              className="bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white"
            />
            <input
              type="email"
              required
              placeholder="Correo electrónico"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white"
            />
            <input
              type="password"
              required
              minLength={8}
              placeholder="Contraseña (mín. 8 caracteres)"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="bg-slate-950 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white"
            />
          </div>

          <div>
            <p className="text-xs font-medium text-slate-400 mb-2">Roles:</p>
            <div className="flex flex-wrap gap-2">
              {roles.map((r) => (
                <label
                  key={r.id}
                  className={`flex items-center gap-2 px-3 py-1.5 rounded-lg border text-xs cursor-pointer ${
                    selectedRoles.includes(r.id)
                      ? 'bg-indigo-600/20 border-indigo-500 text-indigo-200'
                      : 'bg-slate-950 border-slate-800 text-slate-300'
                  }`}
                >
                  <input
                    type="checkbox"
                    checked={selectedRoles.includes(r.id)}
                    onChange={() => toggleRole(r.id)}
                    className="accent-indigo-500"
                  />
                  {r.nombre}
                </label>
              ))}
            </div>
          </div>

          <button
            type="submit"
            className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-medium cursor-pointer"
          >
            Guardar usuario
          </button>
        </form>
      )}

      <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden">
        {loading ? (
          <p className="p-6 text-sm text-slate-400">Cargando usuarios...</p>
        ) : (
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-950/60 text-slate-400 text-xs uppercase border-b border-slate-800">
              <tr>
                <th className="px-5 py-3">Usuario</th>
                <th className="px-5 py-3">Correo</th>
                <th className="px-5 py-3">Roles</th>
                <th className="px-5 py-3">Estado</th>
                <th className="px-5 py-3 text-right">Acciones</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {usuarios.map((u) => (
                <tr key={u.id} className="hover:bg-slate-800/40">
                  <td className="px-5 py-3 font-medium text-white">{u.username}</td>
                  <td className="px-5 py-3 text-slate-300">{u.email}</td>
                  <td className="px-5 py-3">
                    <div className="flex flex-wrap gap-1">
                      {u.roles.map((r) => (
                        <span key={r} className="px-2 py-0.5 rounded text-xs bg-indigo-500/20 text-indigo-300">
                          {r}
                        </span>
                      ))}
                    </div>
                  </td>
                  <td className="px-5 py-3">
                    <span className={`px-2 py-0.5 rounded text-xs ${
                      u.activo ? 'bg-emerald-500/20 text-emerald-300' : 'bg-red-500/20 text-red-300'
                    }`}>
                      {u.activo ? 'Activo' : 'Inactivo'}
                    </span>
                  </td>
                  <td className="px-5 py-3 text-right">
                    {hasPermission('SEGURIDAD:USUARIO:DELETE') && u.activo && u.id !== currentUser?.id && (
                      <button
                        onClick={() => handleDesactivar(u.id, u.username)}
                        className="inline-flex items-center gap-1 text-xs text-red-400 hover:text-red-300 cursor-pointer"
                      >
                        <UserX className="w-3.5 h-3.5" />
                        Desactivar
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
