import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { http, HttpResponse } from 'msw';
import Campanhas from './Campanhas';
import { server } from '../mocks/server';
import { API_BASE } from '../mocks/handlers';
import { autenticarAdmin, renderComProvedores } from '../test/render';

describe('Campanhas', () => {
  beforeEach(() => {
    localStorage.clear();
    autenticarAdmin();
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('lista campanhas com contrato, status, meta e equipes', async () => {
    renderComProvedores(<Campanhas />);

    expect(await screen.findByText('Campanha Vendas')).toBeInTheDocument();
    expect(screen.getByText('Campanha Beta')).toBeInTheDocument();
    expect(screen.getByText('CT-001')).toBeInTheDocument();
    expect(screen.getByText('ATIVA')).toBeInTheDocument();
    expect(screen.getByText('PLANEJADA')).toBeInTheDocument();
    expect(screen.getAllByText(/20\.000,00/).length).toBeGreaterThan(0);
  });

  it('cria uma campanha vinculada ao contrato', async () => {
    const captura: { body: Record<string, unknown> | null } = { body: null };

    server.use(
      http.post(`${API_BASE}/operacao/campanhas`, async ({ request }) => {
        captura.body = (await request.json()) as Record<string, unknown>;
        return HttpResponse.json(
          {
            id: 'camp3',
            ...captura.body,
            contratoNumero: 'CT-001',
            clienteId: 'c1',
            clienteNome: 'ACME Ltda',
            equipesAlocadas: 0,
          },
          { status: 201 },
        );
      }),
    );

    const user = userEvent.setup();
    renderComProvedores(<Campanhas />);

    await user.click(await screen.findByRole('button', { name: /Nova Campanha/i }));

    const submit = screen.getByRole('button', { name: /^Criar$/i });
    const form = submit.closest('form');
    expect(form).not.toBeNull();

    const formScope = within(form as HTMLFormElement);
    await user.selectOptions(formScope.getAllByRole('combobox')[0], 'ct1');
    await user.type(formScope.getByPlaceholderText('Ex: Cobrança PJ'), 'Campanha Outubro');
    await user.selectOptions(formScope.getAllByRole('combobox')[1], 'ATIVA');
    await user.type(formScope.getAllByRole('spinbutton')[0], '30000');
    await user.click(submit);

    await waitFor(() => expect(captura.body?.nome).toBe('Campanha Outubro'));
    expect(captura.body?.contratoId).toBe('ct1');
    expect(captura.body?.status).toBe('ATIVA');
    expect(captura.body?.metaVendasMensal).toBe(30000);
    expect(await screen.findByText('Campanha criada!')).toBeInTheDocument();
  });

  it('aloca uma equipe disponível na campanha', async () => {
    const captura: { body: Record<string, unknown> | null } = { body: null };

    server.use(
      http.post(`${API_BASE}/operacao/campanhas/equipes`, async ({ request }) => {
        captura.body = (await request.json()) as Record<string, unknown>;
        return HttpResponse.json({ id: 'al2', ...captura.body }, { status: 201 });
      }),
    );

    const user = userEvent.setup();
    renderComProvedores(<Campanhas />);

    await screen.findByText('Campanha Vendas');
    await user.click(screen.getAllByTitle('Gerenciar equipes')[0]);

    expect(await screen.findByText('Equipe Alpha')).toBeInTheDocument();

    const submit = screen.getByRole('button', { name: /Alocar equipe/i });
    const form = submit.closest('form');
    expect(form).not.toBeNull();

    const formScope = within(form as HTMLFormElement);
    await user.selectOptions(formScope.getByRole('combobox'), 'eq2');
    await user.click(submit);

    await waitFor(() => expect(captura.body?.equipeId).toBe('eq2'));
    expect(captura.body?.campanhaId).toBe('camp1');
    expect(await screen.findByText('Equipe alocada na campanha.')).toBeInTheDocument();
  });
});
