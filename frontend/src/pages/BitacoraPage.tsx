import { useEffect, useState } from 'react';
import api from '../api/client';

interface BitacoraItem {
  id: string;
  usuarioId: string | null;
  entidad: string;
  accion: string;
  valorNuevo: Record<string, unknown> | null;
  ipOrigen: string;
  fechaHora: string;
}

interface PageResponse {
  content: BitacoraItem[];
  number: number;
  totalPages: number;
  totalElements: number;
}

export default function BitacoraPage() {
  const [data, setData] = useState<PageResponse | null>(null);
  const [accion, setAccion] = useState('');
  const [page, setPage] = useState(0);

  useEffect(() => {
    const params = new URLSearchParams({ page: String(page), size: '15' });
    if (accion) params.set('accion', accion);
    api.get<PageResponse>(`/bitacora?${params.toString()}`).then((res) => setData(res.data));
  }, [accion, page]);

  const badgeColor = (acc: string) => {
    if (acc === 'LOGIN_OK' || acc === 'CREATE') return 'bg-emerald-500/20 text-emerald-300';
    if (acc === 'LOGIN_FAIL' || acc === 'ACCESS_DENIED' || acc === 'DEACTIVATE') return 'bg-red-500/20 text-red-300';
    return 'bg-indigo-500/20 text-indigo-300';
  };

  return (
    <div className="max-w-6xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Bitácora de Auditoría</h1>
          <p className="text-sm text-slate-400">Registro inmutable de accesos y cambios ({data?.totalElements ?? 0} eventos)</p>
        </div>
        <select
          value={accion}
          onChange={(e) => { setPage(0); setAccion(e.target.value); }}
          className="bg-slate-900 border border-slate-800 rounded-lg px-3 py-2 text-sm text-white"
        >
          <option value="">Todas las acciones</option>
          <option value="LOGIN_OK">LOGIN_OK</option>
          <option value="LOGIN_FAIL">LOGIN_FAIL</option>
          <option value="ACCESS_DENIED">ACCESS_DENIED</option>
          <option value="CREATE">CREATE</option>
          <option value="UPDATE">UPDATE</option>
          <option value="DEACTIVATE">DEACTIVATE</option>
        </select>
      </div>

      <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
        <table className="w-full text-left text-xs">
          <thead className="bg-slate-950/60 text-slate-400 uppercase border-b border-slate-800">
            <tr>
              <th className="px-4 py-3">Fecha / Hora</th>
              <th className="px-4 py-3">Acción</th>
              <th className="px-4 py-3">Entidad</th>
              <th className="px-4 py-3">Detalle</th>
              <th className="px-4 py-3">IP</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-800">
            {data?.content.map((item) => (
              <tr key={item.id} className="hover:bg-slate-800/40">
                <td className="px-4 py-3 text-slate-300 whitespace-nowrap">
                  {new Date(item.fechaHora).toLocaleString('es-MX')}
                </td>
                <td className="px-4 py-3">
                  <span className={`px-2 py-0.5 rounded font-medium ${badgeColor(item.accion)}`}>
                    {item.accion}
                  </span>
                </td>
                <td className="px-4 py-3 text-slate-300">{item.entidad}</td>
                <td className="px-4 py-3 font-mono text-slate-400">
                  {item.valorNuevo ? JSON.stringify(item.valorNuevo) : '-'}
                </td>
                <td className="px-4 py-3 text-slate-400">{item.ipOrigen}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {data && data.totalPages > 1 && (
        <div className="flex items-center justify-end gap-2">
          <button
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
            className="px-3 py-1.5 rounded bg-slate-900 border border-slate-800 text-xs disabled:opacity-40 cursor-pointer"
          >
            Anterior
          </button>
          <span className="text-xs text-slate-400">
            Página {data.number + 1} de {data.totalPages}
          </span>
          <button
            disabled={page + 1 >= data.totalPages}
            onClick={() => setPage((p) => p + 1)}
            className="px-3 py-1.5 rounded bg-slate-900 border border-slate-800 text-xs disabled:opacity-40 cursor-pointer"
          >
            Siguiente
          </button>
        </div>
      )}
    </div>
  );
}
