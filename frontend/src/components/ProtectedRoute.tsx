import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { LoadingSpinner } from './Layout';

interface ProtectedRouteProps {
  children: React.ReactNode;
  requiredLevel?: 'ti' | 'admin' | 'supervisor' | 'user' | 'financeiro' | 'rh';
  allowedRoles?: string[];
}

export default function ProtectedRoute({
  children,
  requiredLevel,
  allowedRoles,
}: ProtectedRouteProps) {
  const { isAuthenticated, isLoading, hasPermission, hasAnyRole } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-900">
        <LoadingSpinner size="lg" text="Carregando..." />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  const semNivel = requiredLevel ? !hasPermission(requiredLevel) : false;
  const semPapel = allowedRoles ? !hasAnyRole(...allowedRoles) : false;

  if (semNivel || semPapel) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-900">
        <div className="text-center">
          <h2 className="text-2xl font-bold text-white mb-4">Acesso Negado</h2>
          <p className="text-slate-400">Você não tem permissão para acessar esta página.</p>
        </div>
      </div>
    );
  }

  return <>{children}</>;
}
