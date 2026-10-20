import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { http, HttpResponse } from 'msw';
import Contratos from './Contratos';
import { server } from '../mocks/server';
import { API_BASE } from '../mocks/handlers';
import { autenticarAdmin, renderComProvedores } from '../test/render';

describe('Contratos', () => {
  beforeEach(() => {
    localStorage.clear();
    autenticarAdmin();
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('lista contratos com cliente, cobrança, valor e status', async () => {
    renderComProvedores(<Contratos />);

    expect(await screen.findByText('CT-001')).toBeInTheDocument();
    expect(screen.getByText('CT-002')).toBeInTheDocument();
    expect(screen.getAllByText('ACME Ltda').length).toBeGreaterThan(0);
    expect(screen.getByText('Por posição')).toBeInTheDocument();
    expect(screen.getAllByText(/6\.000,00/).length).toBeGreaterThan(0);
    expect(screen.getByText('ATIVO')).toBeInTheDocument();
    expect(screen.getByText('SUSPENSO')).toBeInTheDocument();
  });

  it('cadastra um contrato e envia o payload normalizado', async () => {
    const captura: { body: Record<string, unknown> | null } = { body: null };

    server.use(
      http.post(`${API_BASE}/contratos`, async ({ request }) => {
        captura.body = (await request.json()) as Record<string, unknown>;
        return HttpResponse.json(
          {
            id: 'ct3',
            ...captura.body,
            clienteNome: 'ACME Ltda',
            dataFim: null,
          },
          { status: 201 },
        );
      }),
    );

    const user = userEvent.setup();
    renderComProvedores(<Contratos />);

    await user.click(await screen.findByRole('button', { name: /Novo Contrato/i }));

    const submit = screen.getByRole('button', { name: /Cadastrar/i });
    const form = submit.closest('form');
    expect(form).not.toBeNull();

    const formScope = within(form as HTMLFormElement);
    await user.selectOptions(formScope.getAllByRole('combobox')[0], 'c1');
    await user.type(formScope.getByPlaceholderText('CT-2026-001'), 'CT-003');
    await user.type(formScope.getAllByRole('spinbutton')[0], '7500');
    await user.click(submit);

    await waitFor(() => expect(captura.body?.numero).toBe('CT-003'));
    expect(captura.body?.clienteId).toBe('c1');
    expect(captura.body?.valorMensal).toBe(7500);
    expect(captura.body?.status).toBe('ATIVO');
    expect(await screen.findByText('Contrato cadastrado!')).toBeInTheDocument();
  });

  it('exclui um contrato após confirmação', async () => {
    let deletedId: string | null = null;

    server.use(
      http.delete(`${API_BASE}/contratos/:id`, ({ params }) => {
        deletedId = String(params.id);
        return new HttpResponse(null, { status: 204 });
      }),
    );

    const user = userEvent.setup();
    renderComProvedores(<Contratos />);

    await screen.findByText('CT-001');
    await waitFor(() => expect(screen.getAllByTitle('Excluir').length).toBeGreaterThan(0));

    await user.click(screen.getAllByTitle('Excluir')[0]);

    const dialog = await screen.findByRole('dialog', { name: 'Excluir contrato' });
    await user.click(within(dialog).getByRole('button', { name: 'Excluir' }));

    await waitFor(() => expect(deletedId).toBe('ct1'));
    expect(await screen.findByText('Contrato excluído.')).toBeInTheDocument();
  });
});
