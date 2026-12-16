import api from './client';

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ListParams {
  page?: number;
  size?: number;
  search?: string;
  soloActivos?: boolean;
}

export type TipoSede = 'ADMINISTRATIVA' | 'ALMACEN' | 'COMERCIAL';

export interface Sede {
  id: string;
  nombre: string;
  tipo: TipoSede;
  direccion: string;
  activo: boolean;
  creadoEn: string;
}

export interface SedeRequest {
  nombre: string;
  tipo: TipoSede;
  direccion: string;
}

export interface Departamento {
  id: string;
  sedeId: string;
  nombre: string;
  activo: boolean;
}

export interface DepartamentoRequest {
  sedeId: string;
  nombre: string;
}

export interface Almacen {
  id: string;
  sedeId: string;
  codigo: string;
  nombre: string;
  direccion: string;
  activo: boolean;
}

export interface AlmacenRequest {
  sedeId: string;
  codigo: string;
  nombre: string;
  direccion: string;
}

export interface RutaEntrega {
  id: string;
  almacenId: string;
  nombre: string;
  zona: string;
  tiempoEstimadoHrs: number;
  activa: boolean;
}

export interface RutaEntregaRequest {
  almacenId: string;
  nombre: string;
  zona: string;
  tiempoEstimadoHrs: number;
}

export interface Categoria {
  id: string;
  nombre: string;
  nivel: number;
  categoriaPadreId: string | null;
  activo: boolean;
}

export interface CategoriaRequest {
  nombre: string;
  categoriaPadreId?: string | null;
}

export interface Proveedor {
  id: string;
  rfc: string;
  razonSocial: string;
  contacto: string | null;
  telefono: string | null;
  email: string | null;
  calificacion: number | null;
  tiempoEntregaPromDias: number | null;
  activo: boolean;
  creadoEn: string;
}

export interface ProveedorRequest {
  rfc: string;
  razonSocial: string;
  contacto?: string;
  telefono?: string;
  email?: string;
  calificacion?: number;
  tiempoEntregaPromDias?: number;
}

export interface Producto {
  id: string;
  categoriaId: string;
  proveedorId: string;
  sku: string;
  codigoBarras: string | null;
  nombre: string;
  precioCompraBase: number;
  precioVenta: number;
  stockMinimo: number;
  diasObsolescencia: number;
  activo: boolean;
  creadoEn: string;
}

export interface ProductoRequest {
  categoriaId: string;
  proveedorId: string;
  sku: string;
  codigoBarras?: string;
  nombre: string;
  precioCompraBase: number;
  precioVenta: number;
  stockMinimo: number;
  diasObsolescencia: number;
}

export interface Cliente {
  id: string;
  rfc: string;
  razonSocial: string;
  email: string;
  direccionEntrega: string;
  limiteCredito: number;
  saldoActual: number;
  creditoComprometido: number;
  diasCredito: number;
  activo: boolean;
  creadoEn: string;
}

export interface ClienteRequest {
  rfc: string;
  razonSocial: string;
  email: string;
  direccionEntrega: string;
  limiteCredito: number;
  diasCredito: number;
}

const withDefaults = (params?: ListParams) => ({
  page: params?.page ?? 0,
  size: params?.size ?? 50,
  ...(params?.search ? { search: params.search } : {}),
  ...(params?.soloActivos !== undefined ? { soloActivos: params.soloActivos } : {}),
});

export const getSedes = (params?: ListParams) =>
  api.get('/sedes', { params: withDefaults(params) }).then((r) => r.data as PageResponse<Sede>);
export const createSede = (data: SedeRequest) =>
  api.post<Sede>('/sedes', data).then((r) => r.data);
export const updateSede = (id: string, data: SedeRequest) =>
  api.put<Sede>(`/sedes/${id}`, data).then((r) => r.data);
export const deactivateSede = (id: string) =>
  api.delete(`/sedes/${id}`);

export const getDepartamentos = (params?: ListParams) =>
  api.get('/departamentos', { params: withDefaults(params) }).then((r) => r.data as PageResponse<Departamento>);
export const createDepartamento = (data: DepartamentoRequest) =>
  api.post<Departamento>('/departamentos', data).then((r) => r.data);
export const updateDepartamento = (id: string, data: DepartamentoRequest) =>
  api.put<Departamento>(`/departamentos/${id}`, data).then((r) => r.data);
export const deactivateDepartamento = (id: string) =>
  api.delete(`/departamentos/${id}`);

export const getAlmacenes = (params?: ListParams) =>
  api.get('/almacenes', { params: withDefaults(params) }).then((r) => r.data as PageResponse<Almacen>);
export const createAlmacen = (data: AlmacenRequest) =>
  api.post<Almacen>('/almacenes', data).then((r) => r.data);
export const updateAlmacen = (id: string, data: AlmacenRequest) =>
  api.put<Almacen>(`/almacenes/${id}`, data).then((r) => r.data);
export const deactivateAlmacen = (id: string) =>
  api.delete(`/almacenes/${id}`);

export const getRutas = (params?: ListParams) =>
  api.get('/rutas', { params: withDefaults(params) }).then((r) => r.data as PageResponse<RutaEntrega>);
export const createRuta = (data: RutaEntregaRequest) =>
  api.post<RutaEntrega>('/rutas', data).then((r) => r.data);
export const updateRuta = (id: string, data: RutaEntregaRequest) =>
  api.put<RutaEntrega>(`/rutas/${id}`, data).then((r) => r.data);
export const deactivateRuta = (id: string) =>
  api.delete(`/rutas/${id}`);

export const getCategorias = (params?: ListParams) =>
  api.get('/categorias', { params: withDefaults(params) }).then((r) => r.data as PageResponse<Categoria>);
export const createCategoria = (data: CategoriaRequest) =>
  api.post<Categoria>('/categorias', data).then((r) => r.data);
export const updateCategoria = (id: string, data: CategoriaRequest) =>
  api.put<Categoria>(`/categorias/${id}`, data).then((r) => r.data);
export const deactivateCategoria = (id: string) =>
  api.delete(`/categorias/${id}`);

export const getProveedores = (params?: ListParams) =>
  api.get('/proveedores', { params: withDefaults(params) }).then((r) => r.data as PageResponse<Proveedor>);
export const createProveedor = (data: ProveedorRequest) =>
  api.post<Proveedor>('/proveedores', data).then((r) => r.data);
export const updateProveedor = (id: string, data: ProveedorRequest) =>
  api.put<Proveedor>(`/proveedores/${id}`, data).then((r) => r.data);
export const deactivateProveedor = (id: string) =>
  api.delete(`/proveedores/${id}`);

export const getProductos = (params?: ListParams) =>
  api.get('/productos', { params: withDefaults(params) }).then((r) => r.data as PageResponse<Producto>);
export const createProducto = (data: ProductoRequest) =>
  api.post<Producto>('/productos', data).then((r) => r.data);
export const updateProducto = (id: string, data: ProductoRequest) =>
  api.put<Producto>(`/productos/${id}`, data).then((r) => r.data);
export const deactivateProducto = (id: string) =>
  api.delete(`/productos/${id}`);

export const getClientes = (params?: ListParams) =>
  api.get('/clientes', { params: withDefaults(params) }).then((r) => r.data as PageResponse<Cliente>);
export const createCliente = (data: ClienteRequest) =>
  api.post<Cliente>('/clientes', data).then((r) => r.data);
export const updateCliente = (id: string, data: ClienteRequest) =>
  api.put<Cliente>(`/clientes/${id}`, data).then((r) => r.data);
export const deactivateCliente = (id: string) =>
  api.delete(`/clientes/${id}`);
