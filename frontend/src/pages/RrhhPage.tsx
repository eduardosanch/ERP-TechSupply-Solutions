import { useEffect, useState } from 'react';
import {
  getEmpleados, createEmpleado,
  getAsistencias, registrarAsistencia,
  getVacaciones, solicitarVacaciones, aprobarVacaciones, rechazarVacaciones,
  getNominas, generarBorradorNomina, confirmarNomina, pagarNomina,
  type Empleado, type Asistencia, type SolicitudVacaciones, type Nomina,
} from '../api/rrhh';
import { getDepartamentos, type Departamento } from '../api/maestra';
import { useAuth } from '../context/AuthContext';

type Tab = 'empleados' | 'asistencias' | 'vacaciones' | 'nominas';

export default function RrhhPage() {
  const { hasPermission } = useAuth();
  const [tab, setTab] = useState<Tab>('empleados');
  const [empleados, setEmpleados] = useState<Empleado[]>([]);
  const [departamentos, setDepartamentos] = useState<Departamento[]>([]);
  const [asistencias, setAsistencias] = useState<Asistencia[]>([]);
  const [vacaciones, setVacaciones] = useState<SolicitudVacaciones[]>([]);
  const [nominas, setNominas] = useState<Nomina[]>([]);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const [empForm, setEmpForm] = useState({
    numeroEmpleado: '',
    nombreCompleto: '',
    departamentoId: '',
    fechaIngreso: new Date().toISOString().slice(0, 10),
    diasVacacionesDisponibles: '12',
    puesto: '',
    tipoContrato: 'INDEFINIDO',
    salarioBase: '',
  });

  const [asistForm, setAsistForm] = useState({
    empleadoId: '',
    fecha: new Date().toISOString().slice(0, 10),
    horaEntrada: '09:00',
    horaSalida: '18:00',
    tipoIncidencia: 'NORMAL',
  });

  const [vacForm, setVacForm] = useState({
    empleadoId: '',
    fechaInicio: new Date().toISOString().slice(0, 10),
    fechaFin: new Date().toISOString().slice(0, 10),
  });

  const [nomForm, setNomForm] = useState({
    periodoInicio: '2026-12-01',
    periodoFin: '2026-12-15',
    fechaPagoPrevista: '2026-12-15',
  });

  const cargarTodo = async () => {
    try {
      const [empRes, depRes, asiRes, vacRes, nomRes] = await Promise.all([
        getEmpleados({ page: 0, size: 50 }),
        getDepartamentos({ page: 0, size: 50 }),
        getAsistencias({ page: 0, size: 50 }),
        getVacaciones({ page: 0, size: 50 }),
        getNominas({ page: 0, size: 50 }),
      ]);
      setEmpleados(empRes.data.content);
      setDepartamentos(depRes.content);
      setAsistencias(asiRes.data.content);
      setVacaciones(vacRes.data.content);
      setNominas(nomRes.data.content);
      if (depRes.content.length > 0 && !empForm.departamentoId) {
        setEmpForm((f) => ({ ...f, departamentoId: depRes.content[0].id }));
      }
      if (empRes.data.content.length > 0) {
        const firstEmp = empRes.data.content[0].id;
        setAsistForm((f) => (f.empleadoId ? f : { ...f, empleadoId: firstEmp }));
        setVacForm((f) => (f.empleadoId ? f : { ...f, empleadoId: firstEmp }));
      }
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Error al cargar RRHH');
    }
  };

  useEffect(() => {
    void cargarTodo();
  }, []);

  const limpiarAlertas = () => {
    setMsg(null);
    setErr(null);
  };

  const handleCrearEmpleado = async (e: React.FormEvent) => {
    e.preventDefault();
    limpiarAlertas();
    try {
      await createEmpleado({
        ...empForm,
        diasVacacionesDisponibles: Number(empForm.diasVacacionesDisponibles),
        salarioBase: Number(empForm.salarioBase),
      });
      setMsg('Empleado registrado correctamente');
      setEmpForm((f) => ({ ...f, numeroEmpleado: '', nombreCompleto: '', puesto: '', salarioBase: '' }));
      await cargarTodo();
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'No se pudo crear el empleado');
    }
  };

  const handleRegistrarAsistencia = async (e: React.FormEvent) => {
    e.preventDefault();
    limpiarAlertas();
    try {
      await registrarAsistencia({
        empleadoId: asistForm.empleadoId,
        fecha: asistForm.fecha,
        horaEntrada: asistForm.tipoIncidencia === 'FALTA' ? null : asistForm.horaEntrada,
        horaSalida: asistForm.tipoIncidencia === 'FALTA' ? null : asistForm.horaSalida,
        tipoIncidencia: asistForm.tipoIncidencia,
      });
      setMsg('Asistencia registrada');
      await cargarTodo();
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'No se pudo registrar asistencia');
    }
  };

  const handleSolicitarVacaciones = async (e: React.FormEvent) => {
    e.preventDefault();
    limpiarAlertas();
    try {
      await solicitarVacaciones(vacForm);
      setMsg('Solicitud de vacaciones creada');
      await cargarTodo();
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'No se pudo solicitar vacaciones');
    }
  };

  const handleVacacionDecision = async (id: string, aprobar: boolean) => {
    limpiarAlertas();
    try {
      if (aprobar) {
        await aprobarVacaciones(id);
        setMsg('Vacaciones aprobadas y días descontados');
      } else {
        await rechazarVacaciones(id);
        setMsg('Solicitud rechazada');
      }
      await cargarTodo();
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Error al procesar solicitud');
    }
  };

  const handleGenerarNomina = async (e: React.FormEvent) => {
    e.preventDefault();
    limpiarAlertas();
    try {
      await generarBorradorNomina(nomForm);
      setMsg('Borrador de nómina generado');
      await cargarTodo();
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Error al generar nómina');
    }
  };

  const handleConfirmarNomina = async (id: string) => {
    limpiarAlertas();
    try {
      await confirmarNomina(id);
      setMsg('Nómina confirmada y provisionada en contabilidad');
      await cargarTodo();
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Error al confirmar nómina');
    }
  };

  const handlePagarNomina = async (id: string) => {
    limpiarAlertas();
    try {
      await pagarNomina(id, {
        referencia: `SPEI-NOM-${id.slice(0, 8).toUpperCase()}`,
        idempotencyKey: `nom-pay-${id}`,
      });
      setMsg('Nómina pagada y contabilizada');
      await cargarTodo();
    } catch (e: unknown) {
      setErr((e as { response?: { data?: { message?: string } } })?.response?.data?.message || 'Error al pagar nómina');
    }
  };

  const nombreEmpleado = (id: string) => empleados.find((e) => e.id === id)?.nombreCompleto || id.slice(0, 8);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-white">Recursos Humanos y Nómina</h1>
          <p className="text-sm text-slate-400">Empleados, asistencias, vacaciones y nómina contabilizada</p>
        </div>
      </div>

      {msg && <div className="p-3 rounded-lg bg-emerald-500/20 border border-emerald-500/40 text-emerald-200 text-sm">{msg}</div>}
      {err && <div className="p-3 rounded-lg bg-red-500/20 border border-red-500/40 text-red-200 text-sm">{err}</div>}

      <div className="flex gap-2 border-b border-slate-800 pb-2">
        {(['empleados', 'asistencias', 'vacaciones', 'nominas'] as Tab[]).map((t) => (
          <button
            key={t}
            onClick={() => setTab(t)}
            className={`px-4 py-2 rounded-lg text-sm font-medium capitalize cursor-pointer ${
              tab === t ? 'bg-indigo-600 text-white' : 'bg-slate-900 text-slate-300 hover:bg-slate-800'
            }`}
          >
            {t}
          </button>
        ))}
      </div>

      {tab === 'empleados' && (
        <div className="space-y-6">
          {hasPermission('RRHH:EMPLEADO:CREATE') && (
            <form onSubmit={handleCrearEmpleado} className="bg-slate-900 border border-slate-800 rounded-xl p-5 grid grid-cols-1 md:grid-cols-4 gap-3">
              <input className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" placeholder="No. Empleado (EMP-002)" value={empForm.numeroEmpleado} onChange={(e) => setEmpForm({ ...empForm, numeroEmpleado: e.target.value })} required />
              <input className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" placeholder="Nombre completo" value={empForm.nombreCompleto} onChange={(e) => setEmpForm({ ...empForm, nombreCompleto: e.target.value })} required />
              <select className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={empForm.departamentoId} onChange={(e) => setEmpForm({ ...empForm, departamentoId: e.target.value })} required>
                {departamentos.map((d) => <option key={d.id} value={d.id}>{d.nombre}</option>)}
              </select>
              <input type="date" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={empForm.fechaIngreso} onChange={(e) => setEmpForm({ ...empForm, fechaIngreso: e.target.value })} required />
              <input className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" placeholder="Puesto" value={empForm.puesto} onChange={(e) => setEmpForm({ ...empForm, puesto: e.target.value })} required />
              <select className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={empForm.tipoContrato} onChange={(e) => setEmpForm({ ...empForm, tipoContrato: e.target.value })}>
                <option value="INDEFINIDO">INDEFINIDO</option>
                <option value="TEMPORAL">TEMPORAL</option>
              </select>
              <input type="number" step="0.01" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" placeholder="Salario base mensual" value={empForm.salarioBase} onChange={(e) => setEmpForm({ ...empForm, salarioBase: e.target.value })} required />
              <button type="submit" className="bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg px-4 py-2 text-sm font-medium cursor-pointer">
                Registrar Empleado
              </button>
            </form>
          )}

          <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="p-3">No.</th>
                  <th className="p-3">Nombre</th>
                  <th className="p-3">Puesto</th>
                  <th className="p-3">Salario Base</th>
                  <th className="p-3">Vacaciones Disp.</th>
                  <th className="p-3">Estado</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {empleados.map((emp) => (
                  <tr key={emp.id}>
                    <td className="p-3 font-mono">{emp.numeroEmpleado}</td>
                    <td className="p-3 font-medium text-white">{emp.nombreCompleto}</td>
                    <td className="p-3">{emp.historialVigente?.puesto || '-'}</td>
                    <td className="p-3">${emp.historialVigente?.salarioBase?.toFixed(2) || '0.00'}</td>
                    <td className="p-3">{emp.diasVacacionesDisponibles} días</td>
                    <td className="p-3">{emp.activo ? 'Activo' : 'Inactivo'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'asistencias' && (
        <div className="space-y-6">
          {hasPermission('RRHH:ASISTENCIA:CREATE') && (
            <form onSubmit={handleRegistrarAsistencia} className="bg-slate-900 border border-slate-800 rounded-xl p-5 grid grid-cols-1 md:grid-cols-5 gap-3">
              <select className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={asistForm.empleadoId} onChange={(e) => setAsistForm({ ...asistForm, empleadoId: e.target.value })} required>
                {empleados.map((e) => <option key={e.id} value={e.id}>{e.nombreCompleto}</option>)}
              </select>
              <input type="date" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={asistForm.fecha} onChange={(e) => setAsistForm({ ...asistForm, fecha: e.target.value })} required />
              <select className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={asistForm.tipoIncidencia} onChange={(e) => setAsistForm({ ...asistForm, tipoIncidencia: e.target.value })}>
                <option value="NORMAL">NORMAL</option>
                <option value="RETARDO">RETARDO</option>
                <option value="FALTA">FALTA</option>
                <option value="INCAPACIDAD">INCAPACIDAD</option>
              </select>
              <input type="time" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={asistForm.horaEntrada} onChange={(e) => setAsistForm({ ...asistForm, horaEntrada: e.target.value })} />
              <button type="submit" className="bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg px-4 py-2 text-sm font-medium cursor-pointer">
                Guardar Asistencia
              </button>
            </form>
          )}

          <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="p-3">Empleado</th>
                  <th className="p-3">Fecha</th>
                  <th className="p-3">Entrada</th>
                  <th className="p-3">Salida</th>
                  <th className="p-3">Incidencia</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {asistencias.map((a) => (
                  <tr key={a.id}>
                    <td className="p-3">{nombreEmpleado(a.empleadoId)}</td>
                    <td className="p-3">{a.fecha}</td>
                    <td className="p-3">{a.horaEntrada || '-'}</td>
                    <td className="p-3">{a.horaSalida || '-'}</td>
                    <td className="p-3">{a.tipoIncidencia}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'vacaciones' && (
        <div className="space-y-6">
          {hasPermission('RRHH:VACACION:CREATE') && (
            <form onSubmit={handleSolicitarVacaciones} className="bg-slate-900 border border-slate-800 rounded-xl p-5 grid grid-cols-1 md:grid-cols-4 gap-3">
              <select className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={vacForm.empleadoId} onChange={(e) => setVacForm({ ...vacForm, empleadoId: e.target.value })} required>
                {empleados.map((e) => <option key={e.id} value={e.id}>{e.nombreCompleto}</option>)}
              </select>
              <input type="date" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={vacForm.fechaInicio} onChange={(e) => setVacForm({ ...vacForm, fechaInicio: e.target.value })} required />
              <input type="date" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={vacForm.fechaFin} onChange={(e) => setVacForm({ ...vacForm, fechaFin: e.target.value })} required />
              <button type="submit" className="bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg px-4 py-2 text-sm font-medium cursor-pointer">
                Solicitar Vacaciones
              </button>
            </form>
          )}

          <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="p-3">Empleado</th>
                  <th className="p-3">Inicio</th>
                  <th className="p-3">Fin</th>
                  <th className="p-3">Días</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {vacaciones.map((v) => (
                  <tr key={v.id}>
                    <td className="p-3">{nombreEmpleado(v.empleadoId)}</td>
                    <td className="p-3">{v.fechaInicio}</td>
                    <td className="p-3">{v.fechaFin}</td>
                    <td className="p-3">{v.diasSolicitados}</td>
                    <td className="p-3">{v.estado}</td>
                    <td className="p-3 flex gap-2">
                      {v.estado === 'PENDIENTE' && hasPermission('RRHH:VACACION:APPROVE') && (
                        <>
                          <button onClick={() => void handleVacacionDecision(v.id, true)} className="px-2.5 py-1 rounded bg-emerald-600 hover:bg-emerald-500 text-xs text-white cursor-pointer">Aprobar</button>
                          <button onClick={() => void handleVacacionDecision(v.id, false)} className="px-2.5 py-1 rounded bg-red-600 hover:bg-red-500 text-xs text-white cursor-pointer">Rechazar</button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'nominas' && (
        <div className="space-y-6">
          {hasPermission('RRHH:NOMINA:CREATE') && (
            <form onSubmit={handleGenerarNomina} className="bg-slate-900 border border-slate-800 rounded-xl p-5 grid grid-cols-1 md:grid-cols-4 gap-3">
              <input type="date" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={nomForm.periodoInicio} onChange={(e) => setNomForm({ ...nomForm, periodoInicio: e.target.value })} required />
              <input type="date" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={nomForm.periodoFin} onChange={(e) => setNomForm({ ...nomForm, periodoFin: e.target.value })} required />
              <input type="date" className="bg-slate-950 border border-slate-700 rounded-lg px-3 py-2 text-sm" value={nomForm.fechaPagoPrevista} onChange={(e) => setNomForm({ ...nomForm, fechaPagoPrevista: e.target.value })} />
              <button type="submit" className="bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg px-4 py-2 text-sm font-medium cursor-pointer">
                Generar Borrador
              </button>
            </form>
          )}

          <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-950 text-slate-400">
                <tr>
                  <th className="p-3">Periodo</th>
                  <th className="p-3">Percepciones</th>
                  <th className="p-3">Deducciones</th>
                  <th className="p-3">Neto</th>
                  <th className="p-3">Estado</th>
                  <th className="p-3">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {nominas.map((n) => (
                  <tr key={n.id}>
                    <td className="p-3">{n.periodoInicio} al {n.periodoFin}</td>
                    <td className="p-3">${n.totalPercepciones.toFixed(2)}</td>
                    <td className="p-3">${n.totalDeducciones.toFixed(2)}</td>
                    <td className="p-3 font-semibold text-white">${n.totalNeto.toFixed(2)}</td>
                    <td className="p-3">{n.estado}</td>
                    <td className="p-3 flex gap-2">
                      {n.estado === 'BORRADOR' && hasPermission('RRHH:NOMINA:UPDATE') && (
                        <button onClick={() => void handleConfirmarNomina(n.id)} className="px-2.5 py-1 rounded bg-amber-600 hover:bg-amber-500 text-xs text-white cursor-pointer">Confirmar</button>
                      )}
                      {n.estado === 'CONFIRMADA' && hasPermission('RRHH:NOMINA:UPDATE') && (
                        <button onClick={() => void handlePagarNomina(n.id)} className="px-2.5 py-1 rounded bg-emerald-600 hover:bg-emerald-500 text-xs text-white cursor-pointer">Pagar</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
