import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import api, { type LoginResponse, type UserInfo } from '../api/client';

interface AuthContextType {
  user: UserInfo | null;
  loading: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  hasPermission: (permiso: string) => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserInfo | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = sessionStorage.getItem('nexus_token');
    if (!token) {
      setLoading(false);
      return;
    }
    api.get<UserInfo>('/auth/me')
      .then((res) => setUser(res.data))
      .catch(() => sessionStorage.removeItem('nexus_token'))
      .finally(() => setLoading(false));
  }, []);

  const login = async (username: string, password: string) => {
    const res = await api.post<LoginResponse>('/auth/login', { username, password });
    sessionStorage.setItem('nexus_token', res.data.accessToken);
    setUser(res.data.user);
  };

  const logout = () => {
    sessionStorage.removeItem('nexus_token');
    setUser(null);
  };

  const hasPermission = (permiso: string) => {
    return user?.permisos?.includes(permiso) ?? false;
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, hasPermission }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de AuthProvider');
  return ctx;
}
