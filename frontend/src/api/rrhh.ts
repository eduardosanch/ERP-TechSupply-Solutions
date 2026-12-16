import api from './client';
import { type PageResponse, type ListParams } from './maestra';

export interface HistorialLaboral {
  id: string;
  empleadoId: string;
  departamentoId: string;
  puesto: string;
  tipoContrato: string;
  salarioBase: number;
  fechaInicioVigencia: string;
  fechaFinVigencia: string | null;
}

export interface Empleado {
  id: string;
  numeroEmpleado: string;
  nombreCompleto: string;
  sedeId: string;
  departamentoId: string;
  fechaIngreso: string;
  diasVacacionesDisponibles: number;
  activo: boolean;
  historialVigente: HistorialLaboral | null;
}

export interface Asistencia {
  id: string;
  empleadoId: string;
  fecha: string;
  horaEntrada: string | null;
  horaSalida: string | null;
  tipoIncidencia: string;
}

export interface SolicitudVacaciones {
  id: string;
  empleadoId: string;
  aprobadorId: string | null;
  fechaInicio: string;
  fechaFin: string;
  diasSolicitados: number;
  estado: string;
}

export interface DetalleNomina {
  id: string;
  nominaId: string;
  empleadoId: string;
  departamentoId: string;
  sueldoBruto: number;
  deducciones: number;
  netoAPagar: number;
}

export interface Nomina {
  id: string;
  periodoInicio: string;
  periodoFin: string;
  fechaPagoPrevista: string | null;
  fechaPago: string | null;
  totalPercepciones: number;
  totalDeducciones: number;
  totalNeto: number;
  estado: string;
  generadaPorId: string;
  detalles: DetalleNomina[];
}

export interface PagoNomina {
  id: string;
  nominaId: string;
  usuarioId: string;
  monto: number;
  fechaPago: string;
  referencia: string | null;
}

export const getEmpleados = (params?: ListParams & { activo?: boolean }) =>
  api.get<PageResponse<Empleado>>('/rrhh/empleados', { params });

export const createEmpleado = (payload: {
  numeroEmpleado: string;
  nombreCompleto: string;
  departamentoId: string;
  fechaIngreso: string;
  diasVacacionesDisponibles: number;
  puesto: string;
  tipoContrato: string;
  salarioBase: number;
}) => api.post<Empleado>('/rrhh/empleados', payload);

export const getAsistencias = (params?: ListParams & { empleadoId?: string }) =>
  api.get<PageResponse<Asistencia>>('/rrhh/asistencias', { params });

export const registrarAsistencia = (payload: {
  empleadoId: string;
  fecha: string;
  horaEntrada?: string | null;
  horaSalida?: string | null;
  tipoIncidencia: string;
}) => api.post<Asistencia>('/rrhh/asistencias', payload);

export const getVacaciones = (params?: ListParams & { estado?: string }) =>
  api.get<PageResponse<SolicitudVacaciones>>('/rrhh/vacaciones', { params });

export const solicitarVacaciones = (payload: {
  empleadoId: string;
  fechaInicio: string;
  fechaFin: string;
}) => api.post<SolicitudVacaciones>('/rrhh/vacaciones', payload);

export const aprobarVacaciones = (id: string) =>
  api.post<SolicitudVacaciones>(`/rrhh/vacaciones/${id}/aprobar`);

export const rechazarVacaciones = (id: string) =>
  api.post<SolicitudVacaciones>(`/rrhh/vacaciones/${id}/rechazar`);

export const getNominas = (params?: ListParams & { estado?: string }) =>
  api.get<PageResponse<Nomina>>('/rrhh/nominas', { params });

export const generarBorradorNomina = (payload: {
  periodoInicio: string;
  periodoFin: string;
  fechaPagoPrevista?: string | null;
}) => api.post<Nomina>('/rrhh/nominas/borrador', payload);

export const confirmarNomina = (id: string) =>
  api.post<Nomina>(`/rrhh/nominas/${id}/confirmar`);

export const pagarNomina = (id: string, payload: { referencia?: string; idempotencyKey: string }) =>
  api.post<PagoNomina>(`/rrhh/nominas/${id}/pagar`, payload);
