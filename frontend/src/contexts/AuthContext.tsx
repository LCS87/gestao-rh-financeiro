import React, { createContext, useContext, useReducer, useEffect } from 'react';
import { api } from '../lib/api';

// Types
interface User {
  id: string;
  username: string;
  level: 'ti' | 'admin' | 'supervisor' | 'user' | 'financeiro' | 'rh';
  name: string;
  roles: string[];
}

interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
}

interface AuthContextType extends AuthState {
  login: (username: string, password: string) => Promise<boolean>;
  logout: () => void;
  hasPermission: (requiredLevel: 'ti' | 'admin' | 'supervisor' | 'user' | 'financeiro' | 'rh') => boolean;
  hasAnyRole: (...roles: string[]) => boolean;
}

// Reducer
type AuthAction =
  | { type: 'LOGIN_START' }
  | { type: 'LOGIN_SUCCESS'; payload: User }
  | { type: 'LOGIN_FAILURE' }
  | { type: 'LOGOUT' };

function authReducer(state: AuthState, action: AuthAction): AuthState {
  switch (action.type) {
    case 'LOGIN_START':
      return { ...state, isLoading: true };
    case 'LOGIN_SUCCESS':
      return { user: action.payload, isAuthenticated: true, isLoading: false };
    case 'LOGIN_FAILURE':
    case 'LOGOUT':
      return { user: null, isAuthenticated: false, isLoading: false };
    default:
      return state;
  }
}

// Map backend roles to frontend levels
function roleToLevel(roles: string[] | string): 'ti' | 'admin' | 'supervisor' | 'user' | 'financeiro' | 'rh' {
  const r = Array.isArray(roles) ? roles : [roles];
  if (r.some((x) => /ROLE_TI|ROLE_SUPER_ADMIN/i.test(x))) return 'ti';
  if (r.some((x) => /ROLE_ADMIN/i.test(x))) return 'admin';
  if (r.some((x) => /ROLE_FINANCEIRO/i.test(x))) return 'financeiro';
  if (r.some((x) => /ROLE_RH/i.test(x))) return 'rh';
  if (r.some((x) => /ROLE_SUPERVISOR/i.test(x))) return 'supervisor';
  return 'user';
}

export function normalizarRole(role: string): string {
  return role.replace(/^ROLE_/i, '').toUpperCase();
}

function rolesDoNivel(level: User['level']): string[] {
  const mapa: Record<User['level'], string[]> = {
    ti: ['TI'],
    admin: ['ADMIN'],
    financeiro: ['FINANCEIRO'],
    rh: ['RH'],
    supervisor: ['SUPERVISOR'],
    user: ['VISUALIZADOR'],
  };
  return mapa[level] ?? ['VISUALIZADOR'];
}

function montarRoles(payload: Record<string, unknown>): string[] {
  const bruto = payload.roles ?? payload.authorities ?? payload.role ?? [];
  const lista = Array.isArray(bruto) ? bruto : [bruto];
  const roles = lista
    .filter((valor): valor is string => typeof valor === 'string' && valor.length > 0)
    .map(normalizarRole);
  return roles.length > 0 ? roles : ['VISUALIZADOR'];
}

// Context
const AuthContext = createContext<AuthContextType | undefined>(undefined);

// Provider
export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [state, dispatch] = useReducer(authReducer, {
    user: null,
    isAuthenticated: false,
    isLoading: true,
  });

  // Restore session from localStorage
  useEffect(() => {
    const storedUser = localStorage.getItem('auth_user');
    const token = localStorage.getItem('accessToken');
    if (storedUser && token) {
      try {
        const parsed = JSON.parse(storedUser) as User;
        const user: User = {
          ...parsed,
          roles: parsed.roles?.length ? parsed.roles : rolesDoNivel(parsed.level),
        };
        dispatch({ type: 'LOGIN_SUCCESS', payload: user });
      } catch {
        localStorage.removeItem('auth_user');
        dispatch({ type: 'LOGIN_FAILURE' });
      }
    } else {
      dispatch({ type: 'LOGIN_FAILURE' });
    }
  }, []);

  const login = async (username: string, password: string): Promise<boolean> => {
    dispatch({ type: 'LOGIN_START' });

    try {
      const { data } = await api.post('/auth/login', { username, password });

      // Store JWT tokens
      localStorage.setItem('accessToken', data.accessToken);
      localStorage.setItem('refreshToken', data.refreshToken);

      // Decode user info from token payload (JWT base64)
      let userInfo: User;
      try {
        const payload = JSON.parse(atob(data.accessToken.split('.')[1]));
        userInfo = {
          id: payload.sub || payload.id || username,
          username: payload.username || username,
          level: roleToLevel(payload.roles || payload.authorities || payload.role || []),
          name: payload.name || payload.nome || username,
          roles: montarRoles(payload),
        };
      } catch {
        // Fallback if token decode fails
        userInfo = { id: username, username, level: 'user', name: username, roles: ['VISUALIZADOR'] };
      }

      localStorage.setItem('auth_user', JSON.stringify(userInfo));
      dispatch({ type: 'LOGIN_SUCCESS', payload: userInfo });
      return true;
    } catch {
      dispatch({ type: 'LOGIN_FAILURE' });
      return false;
    }
  };

  const logout = () => {
    localStorage.removeItem('auth_user');
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    dispatch({ type: 'LOGOUT' });
  };

  const hasPermission = (requiredLevel: 'ti' | 'admin' | 'supervisor' | 'user' | 'financeiro' | 'rh'): boolean => {
    if (!state.user) return false;
    // simplificação progressiva de níveis para acesso 
    const levels = { ti: 6, admin: 5, financeiro: 4, rh: 3, supervisor: 2, user: 1 };
    return levels[state.user.level] >= levels[requiredLevel];
  };

  const hasAnyRole = (...roles: string[]): boolean => {
    if (!state.user) return false;
    const atuais = new Set(state.user.roles.map(normalizarRole));
    return roles.some((role) => atuais.has(normalizarRole(role)));
  };

  return (
    <AuthContext.Provider value={{ ...state, login, logout, hasPermission, hasAnyRole }}>
      {children}
    </AuthContext.Provider>
  );
}

// Hook
export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
