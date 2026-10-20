import { render, screen } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import Produtividade from './Produtividade';

function renderProdutividade() {
  const client = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });

  return render(
    <QueryClientProvider client={client}>
      <MemoryRouter>
        <Produtividade />
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

describe('Produtividade', () => {
  it('exibe o resumo operacional e os indicadores reais por campanha', async () => {
    renderProdutividade();

    expect(await screen.findByText('Campanha Vendas')).toBeInTheDocument();
    expect(screen.getByText('ACME Ltda · contrato CT-001')).toBeInTheDocument();

    expect(screen.getByText('Receita contratada / mês')).toBeInTheDocument();
    expect(screen.getByText(/em campanhas ativas/)).toBeInTheDocument();
    expect(screen.getByText('Custo estimado / mês')).toBeInTheDocument();
    expect(screen.getByText('Margem estimada')).toBeInTheDocument();

    expect(screen.getAllByText(/6\.000,00/).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/4\.597,20/).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/1\.402,80/).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/10\.000,00/).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/23\.4%/).length).toBeGreaterThan(0);

    expect(screen.getByText(/TMA, TME, nível de serviço/)).toBeInTheDocument();
  });
});
