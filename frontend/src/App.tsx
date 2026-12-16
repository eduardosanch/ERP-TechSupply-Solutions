import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import UsuariosPage from './pages/UsuariosPage';
import RolesPage from './pages/RolesPage';
import BitacoraPage from './pages/BitacoraPage';
import EstructuraPage from './pages/EstructuraPage';
import CatalogosPage from './pages/CatalogosPage';
import ComprasPage from './pages/ComprasPage';
import InventarioPage from './pages/InventarioPage';
import VentasPage from './pages/VentasPage';
import ContabilidadPage from './pages/ContabilidadPage';
import RrhhPage from './pages/RrhhPage';
import ReportesPage from './pages/ReportesPage';
import OperacionesPage from './pages/OperacionesPage';

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const { user, loading } = useAuth();
  if (loading) {
    return <div className="min-h-screen bg-slate-950 text-slate-400 flex items-center justify-center">Cargando sesión...</div>;
  }
  return user ? <>{children}</> : <Navigate to="/login" replace />;
}

function PermissionRoute({ permission, children }: { permission: string; children: React.ReactNode }) {
  const { hasPermission } = useAuth();
  return hasPermission(permission) ? <>{children}</> : <Navigate to="/" replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/"
            element={
              <PrivateRoute>
                <Layout />
              </PrivateRoute>
            }
          >
            <Route index element={<DashboardPage />} />
            <Route path="operaciones" element={<PermissionRoute permission="VENTAS:ORDEN:READ"><OperacionesPage /></PermissionRoute>} />
            <Route path="rrhh" element={<PermissionRoute permission="RRHH:EMPLEADO:READ"><RrhhPage /></PermissionRoute>} />
            <Route path="reportes" element={<PermissionRoute permission="REPORTES:DASHBOARD:READ"><ReportesPage /></PermissionRoute>} />
            <Route
              path="seguridad/usuarios"
              element={
                <PermissionRoute permission="SEGURIDAD:USUARIO:READ">
                  <UsuariosPage />
                </PermissionRoute>
              }
            />
            <Route
              path="seguridad/roles"
              element={
                <PermissionRoute permission="SEGURIDAD:ROL:READ">
                  <RolesPage />
                </PermissionRoute>
              }
            />
            <Route
              path="seguridad/bitacora"
              element={
                <PermissionRoute permission="SEGURIDAD:BITACORA:READ">
                  <BitacoraPage />
                </PermissionRoute>
              }
            />
            <Route
              path="maestra/estructura"
              element={
                <PermissionRoute permission="MAESTRA:SEDE:READ">
                  <EstructuraPage />
                </PermissionRoute>
              }
            />
            <Route
              path="maestra/catalogos"
              element={
                <PermissionRoute permission="MAESTRA:PRODUCTO:READ">
                  <CatalogosPage />
                </PermissionRoute>
              }
            />
            <Route
              path="compras"
              element={
                <PermissionRoute permission="COMPRAS:REQUISICION:READ">
                  <ComprasPage />
                </PermissionRoute>
              }
            />
            <Route
              path="inventario"
              element={
                <PermissionRoute permission="INVENTARIO:STOCK:READ">
                  <InventarioPage />
                </PermissionRoute>
              }
            />
            <Route
              path="ventas"
              element={
                <PermissionRoute permission="VENTAS:ORDEN:READ">
                  <VentasPage />
                </PermissionRoute>
              }
            />
            <Route
              path="contabilidad"
              element={
                <PermissionRoute permission="CONTABILIDAD:ASIENTO:READ">
                  <ContabilidadPage />
                </PermissionRoute>
              }
            />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
