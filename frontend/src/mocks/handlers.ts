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

const contratosFixtures = [
  {
    id: 'ct1',
    clienteId: 'c1',
    clienteNome: 'ACME Ltda',
    numero: 'CT-001',
    descricao: 'Operação de cobrança',
    modeloCobranca: 'POSICAO',
    valorMensal: 6000,
    dataInicio: '2026-01-01',
    dataFim: null,
    sla: '80% em até 20s',
    status: 'ATIVO',
  },
  {
    id: 'ct2',
    clienteId: 'c2',
    clienteNome: 'Beta Serviços',
    numero: 'CT-002',
    descricao: 'Prospecção ativa',
    modeloCobranca: 'HORA',
    valorMensal: 4000,
    dataInicio: '2026-02-01',
    dataFim: '2026-12-31',
    sla: null,
    status: 'SUSPENSO',
  },
];

const equipesFixtures = [
  {
    id: 'eq1',
    nome: 'Equipe Alpha',
    supervisorId: 'f1',
    departamentoId: 'd1',
  },
  {
    id: 'eq2',
    nome: 'Equipe Beta',
    supervisorId: null,
    departamentoId: null,
  },
];

const funcionariosFixtures = [
  {
    id: 'f1',
    nome: 'Ana Souza',
    status: 'ATIVO',
    salarioBase: 3000,
    equipeId: 'eq1',
  },
  {
    id: 'f2',
    nome: 'Bruno Lima',
    status: 'ATIVO',
    salarioBase: 2500,
    equipeId: 'eq2',
  },
];

const departamentosFixtures = [
  { id: 'd1', nome: 'Cobrança' },
  { id: 'd2', nome: 'Vendas' },
];

const campanhasFixtures = [
  {
    id: 'camp1',
    contratoId: 'ct1',
    contratoNumero: 'CT-001',
    clienteId: 'c1',
    clienteNome: 'ACME Ltda',
    nome: 'Campanha Vendas',
    descricao: 'Campanha de cobrança',
    status: 'ATIVA',
    dataInicio: '2026-01-10',
    dataFim: null,
    metaVendasMensal: 20000,
    equipesAlocadas: 1,
  },
  {
    id: 'camp2',
    contratoId: 'ct2',
    contratoNumero: 'CT-002',
    clienteId: 'c2',
    clienteNome: 'Beta Serviços',
    nome: 'Campanha Beta',
    descricao: 'Campanha em planejamento',
    status: 'PLANEJADA',
    dataInicio: '2026-03-01',
    dataFim: null,
    metaVendasMensal: null,
    equipesAlocadas: 0,
  },
];

const alocacaoFixture = {
  id: 'al1',
  campanhaId: 'camp1',
  campanhaNome: 'Campanha Vendas',
  equipeId: 'eq1',
  equipeNome: 'Equipe Alpha',
  supervisorId: 'f1',
  supervisorNome: 'Ana Souza',
  dataInicio: '2026-01-10',
  dataFim: null,
};

export const handlers = [
  http.get(`${API_BASE}/clientes`, () => HttpResponse.json(clientesFixtures)),

  http.get(`${API_BASE}/contratos`, () => HttpResponse.json(contratosFixtures)),

  http.get(`${API_BASE}/rh/equipes`, () => HttpResponse.json(equipesFixtures)),

  http.get(`${API_BASE}/rh/funcionarios`, () => HttpResponse.json(funcionariosFixtures)),

  http.get(`${API_BASE}/rh/departamentos`, () => HttpResponse.json(departamentosFixtures)),

  http.get(`${API_BASE}/operacao/campanhas`, () => HttpResponse.json(campanhasFixtures)),

  http.get(`${API_BASE}/operacao/campanhas/:id/equipes`, ({ params }) =>
    HttpResponse.json(String(params.id) === 'camp1' ? [alocacaoFixture] : []),
  ),

  http.get(`${API_BASE}/operacao/equipes/:id/campanhas`, ({ params }) =>
    HttpResponse.json(String(params.id) === 'eq1' ? [alocacaoFixture] : []),
  ),

  http.get(`${API_BASE}/operacao/resumo`, () =>
    HttpResponse.json({
      clientesAtivos: 1,
      contratosAtivos: 1,
      campanhasAtivas: 1,
      equipesAlocadas: 1,
      headcountAlocado: 1,
      receitaContratadaMes: 6000,
      receitaOperacionalMes: 6000,
      custoEstimadoMes: 4597.2,
      margemEstimada: 1402.8,
      margemPercentual: 23.38,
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
        headcount: 1,
        receitaMensalRateada: 6000,
        custoMensalEstimado: 4597.2,
        margemEstimada: 1402.8,
        margemPercentual: 23.38,
        vendasMes: 10000,
        vendasTotal: 10000,
        metaVendasMensal: 20000,
        atingimentoMetaPercentual: 50,
        observacao: 'Custo estimado com encargos, FGTS, provisões e benefícios.',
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
