import { http, HttpResponse } from 'msw';

export const API_BASE = '/api';

const regrasFixtures = [
  {
    id: 'r1',
    nome: 'Padrão Vendas',
    descricao: 'Comissão padrão sobre vendas',
    tipoComissao: 'PORCENTAGEM_VENDA',
    porcentagem: 5,
    valorFixo: null,
    valorMinimo: null,
    valorMaximo: null,
    aceleradorPercentual: 20,
    metaMinimaPercentual: 100,
    aplicarPorDepartamento: false,
    ativo: true,
  },
];

const clientesFixtures = [
  {
    id: 'c1',
    razaoSocial: 'ACME Ltda',
    nomeFantasia: 'ACME',
    cnpj: '12345678000199',
    email: 'contato@acme.com',
    telefone: '(11) 99999-0000',
    contatoResponsavel: 'Ana Souza',
    status: 'ATIVO',
    observacoes: '',
    contratos: 2,
    createdAt: '2026-01-10',
  },
  {
    id: 'c2',
    razaoSocial: 'Beta Serviços',
    nomeFantasia: 'Beta',
    cnpj: '98765432000188',
    email: 'financeiro@beta.com',
    telefone: '(21) 98888-1111',
    contatoResponsavel: 'Bruno Lima',
    status: 'PROSPECTO',
    observacoes: '',
    contratos: 0,
    createdAt: '2026-02-15',
  },
];

export const handlers = [
  http.get(`${API_BASE}/clientes`, () => HttpResponse.json(clientesFixtures)),

  http.get(`${API_BASE}/operacao/resumo`, () =>
    HttpResponse.json({
      clientesAtivos: 1,
      contratosAtivos: 1,
      campanhasAtivas: 1,
      equipesAlocadas: 1,
      headcountAlocado: 2,
      receitaContratadaMes: 6000,
      receitaOperacionalMes: 6000,
      custoEstimadoMes: 3000,
      margemEstimada: 3000,
      margemPercentual: 50,
      vendasMes: 10000,
      campanhasSemMeta: 0,
    }),
  ),

  http.get(`${API_BASE}/operacao/indicadores`, () =>
    HttpResponse.json([
      {
        campanhaId: 'camp1',
        campanhaNome: 'Campanha Vendas',
        campanhaStatus: 'ATIVA',
        contratoId: 'ct1',
        contratoNumero: 'CT-001',
        clienteNome: 'ACME Ltda',
        equipesAlocadas: 1,
        headcount: 2,
        receitaMensalRateada: 6000,
        custoMensalEstimado: 3000,
        margemEstimada: 3000,
        margemPercentual: 50,
        vendasMes: 10000,
        vendasTotal: 10000,
        metaVendasMensal: 20000,
        atingimentoMetaPercentual: 50,
        observacao: 'Custo estimado pelo salário base, sem encargos.',
      },
    ]),
  ),

  http.get(`${API_BASE}/comissoes/regras`, () => HttpResponse.json(regrasFixtures)),

  http.get(`${API_BASE}/comissoes/apuracao`, () =>
    HttpResponse.json({
      mesReferencia: '2026-10',
      totalComissoes: 0,
      itens: [],
    }),
  ),

  http.post(`${API_BASE}/comissoes/regras`, async ({ request }) => {
    const body = (await request.json()) as Record<string, unknown>;
    return HttpResponse.json({ ...regrasFixtures[0], ...body, id: 'r-new' }, { status: 201 });
  }),

  http.post(`${API_BASE}/comissoes/regras/:id/simular`, async ({ request }) => {
    const body = (await request.json()) as { valorVenda?: number };
    // 5% de comissao + acelerador de 20% quando a meta e batida
    const valor = ((Number(body.valorVenda) || 0) * 0.05 * 1.2).toFixed(2);
    return HttpResponse.json({ valorComissao: Number(valor) });
  }),
];
