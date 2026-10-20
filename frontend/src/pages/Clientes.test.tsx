import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { http, HttpResponse } from 'msw';
import Clientes from './Clientes';
import { AuthProvider } from '../contexts/AuthContext';
import { ToastProvider } from '../components/Toast';
import { ConfirmProvider } from '../components/ConfirmDialog';
import { server } from '../mocks/server';
import { API_BASE } from '../mocks/handlers';

function renderClientes() {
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
          <ConfirmProvider>
            <Clientes />
          </ConfirmProvider>
        </ToastProvider>
      </AuthProvider>
    </QueryClientProvider>,
  );
}

function autenticarAdmin() {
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

describe('Clientes', () => {
  beforeEach(() => {
    localStorage.clear();
    autenticarAdmin();
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('lista os clientes e filtra pela busca', async () => {
    const user = userEvent.setup();
    renderClientes();

    expect(await screen.findByText('ACME Ltda')).toBeInTheDocument();
    expect(screen.getByText('Beta Serviços')).toBeInTheDocument();

    await user.type(
      screen.getByPlaceholderText(/Buscar por razão social, nome fantasia ou CNPJ/i),
      'Beta',
    );

    await waitFor(() => expect(screen.queryByText('ACME Ltda')).not.toBeInTheDocument());
    expect(screen.getByText('Beta Serviços')).toBeInTheDocument();
  });

  it('cadastra um cliente e envia o payload para a API', async () => {
    const captura: { body: Record<string, unknown> | null } = { body: null };

    server.use(
      http.post(`${API_BASE}/clientes`, async ({ request }) => {
        captura.body = (await request.json()) as Record<string, unknown>;
        return HttpResponse.json(
          { id: 'c3', ...captura.body, contratos: 0, createdAt: '2026-10-20' },
          { status: 201 },
        );
      }),
    );

    const user = userEvent.setup();
    renderClientes();

    await user.click(await screen.findByRole('button', { name: /Novo Cliente/i }));

    const submit = screen.getByRole('button', { name: /Cadastrar/i });
    const form = submit.closest('form');
    expect(form).not.toBeNull();

    const textboxes = within(form as HTMLFormElement).getAllByRole('textbox');
    await user.type(textboxes[0], 'Gamma SA');
    await user.type(
      within(form as HTMLFormElement).getByPlaceholderText('Somente números'),
      '11222333000144',
    );
    await user.click(submit);

    await waitFor(() => expect(captura.body?.razaoSocial).toBe('Gamma SA'));
    expect(captura.body?.cnpj).toBe('11222333000144');
    expect(await screen.findByText('Cliente cadastrado!')).toBeInTheDocument();
  });

  it('exclui um cliente somente após a confirmação', async () => {
    let deletedId: string | null = null;

    server.use(
      http.delete(`${API_BASE}/clientes/:id`, ({ params }) => {
        deletedId = String(params.id);
        return new HttpResponse(null, { status: 204 });
      }),
    );

    const user = userEvent.setup();
    renderClientes();

    await screen.findByText('ACME Ltda');
    await waitFor(() => expect(screen.getAllByTitle('Excluir').length).toBeGreaterThan(0));

    await user.click(screen.getAllByTitle('Excluir')[0]);

    const dialog = await screen.findByRole('dialog', { name: 'Excluir cliente' });
    await user.click(within(dialog).getByRole('button', { name: 'Excluir' }));

    await waitFor(() => expect(deletedId).toBe('c1'));
    expect(await screen.findByText('Cliente excluído.')).toBeInTheDocument();
  });
});
