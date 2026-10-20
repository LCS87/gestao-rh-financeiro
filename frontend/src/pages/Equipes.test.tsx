import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { http, HttpResponse } from 'msw';
import Equipes from './Equipes';
import { server } from '../mocks/server';
import { API_BASE } from '../mocks/handlers';
import { autenticarAdmin, renderComProvedores } from '../test/render';

describe('Equipes', () => {
  beforeEach(() => {
    localStorage.clear();
    autenticarAdmin();
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('lista equipes com supervisor e departamento', async () => {
    renderComProvedores(<Equipes />);

    expect(await screen.findByText('Equipe Alpha')).toBeInTheDocument();
    expect(screen.getByText('Equipe Beta')).toBeInTheDocument();
    expect(screen.getByText('Ana Souza')).toBeInTheDocument();
    expect(screen.getByText('Cobrança')).toBeInTheDocument();
  });

  it('cria uma equipe com supervisor e departamento', async () => {
    const captura: { body: Record<string, unknown> | null } = { body: null };

    server.use(
      http.post(`${API_BASE}/rh/equipes`, async ({ request }) => {
        captura.body = (await request.json()) as Record<string, unknown>;
        return HttpResponse.json({ id: 'eq3', ...captura.body }, { status: 201 });
      }),
    );

    const user = userEvent.setup();
    renderComProvedores(<Equipes />);

    await user.click(await screen.findByRole('button', { name: /Nova Equipe/i }));

    const submit = screen.getByRole('button', { name: /^Criar$/i });
    const form = submit.closest('form');
    expect(form).not.toBeNull();

    const formScope = within(form as HTMLFormElement);
    await user.type(formScope.getAllByRole('textbox')[0], 'Equipe Gamma');
    await user.selectOptions(formScope.getAllByRole('combobox')[0], 'f1');
    await user.selectOptions(formScope.getAllByRole('combobox')[1], 'd1');
    await user.click(submit);

    await waitFor(() => expect(captura.body?.nome).toBe('Equipe Gamma'));
    expect(captura.body?.supervisorId).toBe('f1');
    expect(captura.body?.departamentoId).toBe('d1');
    expect(await screen.findByText('Equipe criada!')).toBeInTheDocument();
  });

  it('aloca a equipe em uma campanha disponível', async () => {
    const captura: { body: Record<string, unknown> | null } = { body: null };

    server.use(
      http.post(`${API_BASE}/operacao/campanhas/equipes`, async ({ request }) => {
        captura.body = (await request.json()) as Record<string, unknown>;
        return HttpResponse.json({ id: 'al2', ...captura.body }, { status: 201 });
      }),
    );

    const user = userEvent.setup();
    renderComProvedores(<Equipes />);

    await screen.findByText('Equipe Alpha');
    await user.click(screen.getAllByTitle('Campanhas da equipe')[0]);

    expect(await screen.findByText(/desde 10\/01\/2026/)).toBeInTheDocument();

    const submit = screen.getByRole('button', { name: /Alocar equipe/i });
    const form = submit.closest('form');
    expect(form).not.toBeNull();

    const formScope = within(form as HTMLFormElement);
    await user.selectOptions(formScope.getByRole('combobox'), 'camp2');
    await user.click(submit);

    await waitFor(() => expect(captura.body?.campanhaId).toBe('camp2'));
    expect(captura.body?.equipeId).toBe('eq1');
    expect(await screen.findByText('Equipe alocada na campanha.')).toBeInTheDocument();
  });
});
