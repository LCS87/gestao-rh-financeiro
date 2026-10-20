import React from 'react';
import { render } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AuthProvider } from '../contexts/AuthContext';
import { ToastProvider } from '../components/Toast';
import { ConfirmProvider } from '../components/ConfirmDialog';

export function autenticarAdmin() {
  localStorage.setItem('accessToken', 'token-teste');
  localStorage.setItem('refreshToken', 'refresh-teste');
  localStorage.setItem(
    'auth_user',
    JSON.stringify({
      id: 'u1',
      username: 'admin',
      level: 'admin',
      name: 'Administrador',
      roles: ['ADMIN'],
    }),
  );
}

export function renderComProvedores(ui: React.ReactNode) {
  const client = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  });

  return render(
    <QueryClientProvider client={client}>
      <AuthProvider>
        <ToastProvider>
          <ConfirmProvider>{ui}</ConfirmProvider>
        </ToastProvider>
      </AuthProvider>
    </QueryClientProvider>,
  );
}
