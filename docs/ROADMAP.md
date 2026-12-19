# Roadmap de Desenvolvimento — Status Real (outubro/2026)

> Este documento foi reconciliado com o estado real do codigo em 20/10/2026.
> Versao: 1.0.0-SNAPSHOT | Fases 1-4 e 6 concluidas | Fase 5 em andamento (cobertura/qualidade).
> Legenda: [x] implementado e verificado | [~] parcial | [ ] pendente

## Fase 1: Fundacao e Modulo RH Basico ✅ CONCLUIDA
- [x] Spring Boot 3.5.5 / Java 17, estrutura modular por packages (core, modulorh, modulofinanceiro, modulo_comissoes, moduloanalytics, modulorelatorios)
- [x] PostgreSQL + Flyway (V1-V19) alinhado ao docker-compose (5432/gestao_rh_financeiro)
- [x] Spring Security + JWT (access/refresh), RBAC com @EnableMethodSecurity ativo
- [x] CRUD funcionarios/departamentos/cargos/equipes/documentos
- [x] Redis no compose (uso atual: cache de parametros de sistema)
- [x] RabbitMQ REMOVIDO na Fase 5 (sem producer/consumer no codigo; dependencia amqp e servico do compose eliminados)

## Fase 2: Modulo Financeiro ✅ CONCLUIDA
- [x] Contas pagar/receber, fluxo de caixa, agendamentos
- [x] Folha de pagamento com proventos/descontos e aplicacao automatica de comissoes
- [x] Contracheque em PDF via JasperReports (fallback dinamico em memoria)
- [~] DRE/impostos: valores reais para folha/saldo; alguns itens permanecem estimados

## Fase 3: Ponto, Escalas, Admissao/Demissao ✅ CONCLUIDA
- [x] Registro de ponto (batidas, espelho mensal, HE 50%/100%, ajuste supervisor)
- [x] Escalas CRUD (6x1, 5x2, 12x36, comercial, plantao) + grade semanal
- [~] Vinculacao em lote de funcionarios a escala (backlog)
- [x] Pipeline de admissao (checklist com progresso) e demissao (rescisao com aviso, ferias, 13o, multa FGTS)
- [x] Ferias e afastamentos (FE + BE)

## Fase 4: Comissoes e Relatorios Gerenciais ✅ CONCLUIDA
- [x] Regras de comissao com faixas, meta minima e acelerador (migracao V17)
- [x] Simulacao de comissao e apuracao mensal por operador
- [x] Aplicacao automatica da apuracao na folha (POST .../aplicar-comissoes/{mes} + botao na UI)
- [x] Central de relatorios: comissoes, provisoes de folha, turnover/absenteísmo, DRE
- [x] Exportacao CSV + PDF (JasperReports dinamico) de todos os relatorios gerenciais

## Fase 5: Seguranca, Testes e Infra 🚧 EM ANDAMENTO
### Seguranca ✅
- [x] CORS restritivo via CORS_ALLOWED_ORIGINS
- [x] Actuator/Swagger protegidos por role em prod
- [x] JWT secret e Jasypt obrigatorios por variavel de ambiente (sem defaults fracos)
- [x] Validacao de tipo de token (refresh != access); seed com senhas apenas em dev (ADMIN_SEED_PASSWORD)
- [x] Roles corrigidas (USER invalido removido; seed RH/FINANCEIRO)

### Testes ✅ (parcial)
- [x] Backend unitarios: CalculoRescisaoServiceTest, RegraComissaoTest, JwtTokenProviderTest, OperacaoDashboardServiceTest, CustoFuncionarioServiceTest (30 verdes no total)
- [x] Integracao Testcontainers: FlywaySchemaIntegrationTest (Postgres 15 + Flyway V1-V19 + ddl-auto=validate) — roda onde ha Docker; pulado automaticamente sem daemon
- [x] Fluxo vertical Testcontainers + MockMvc + JWT: cliente -> contrato -> campanha -> equipe -> funcionario -> alocacao -> venda -> /operacao/resumo e /operacao/indicadores
- [x] Frontend: Vitest + React Testing Library, 26 testes em 8 arquivos (Clientes, Contratos, Campanhas, Equipes, Produtividade, Comissoes, formatacao e StatCard)
- [ ] Ampliar cobertura FE (holerite, formularios de admissao/demissao) e meta JaCoCo > 70%

### Infra/Deploy ✅
- [x] Dockerfile backend multi-stage
- [x] Dockerfile frontend (build + Nginx com proxy /api e SPA fallback)
- [x] docker-compose completo (postgres, redis, backend, frontend) — RabbitMQ removido na Fase 5 (sem producer/consumer)
- [x] CI GitHub Actions (.github/workflows/ci.yml): mvn verify + artifact JaCoCo, npm ci/lint/tsc/vitest/build, docker build
- [x] PMD + SpotBugs reativados no verify em modo gradual (relatorio sem quebrar build); SpotBugs 4.8.6.6 para compatibilidade com JDK 21
- [x] Dead code removido (test.py, auth-design-placeholder.ipynb)
- [x] Checkstyle integrado ao verify (modo gradual, failOnViolation=false ate zerar violacoes)

### Melhorias Call Center (backlog)
- [ ] WebSocket: alerta de meta batida e documentos a vencer (<5 dias)
- [ ] Pausas NR-17 (descanso 10 min / lanche 20 min) no modulo de ponto
- [ ] Exportacao AFD/AFDT (Portaria 671 MTE) para homologacao de ponto
- [ ] Gamificacao no mural/dashboard
- [ ] Gantt drag-and-drop para escalas
- [ ] Avaliacao de desempenho: formulario por tipo e feedback automatico (TODOs restantes)

## Fase 6: Operacao, Clientes e Contratos ✅ CONCLUIDA
- [x] Modelo comercial Cliente -> Contrato -> Campanha -> EquipeCampanha e vínculo opcional de vendas
- [x] CRUDs de clientes, contratos, campanhas, equipes e alocacao
- [x] Indicadores por campanha (receita rateada, custo, margem, vendas e meta) e resumo operacional
- [x] Custo por funcionario com encargos, FGTS, provisoes de 13o/ferias e beneficios, com aliquotas configuraveis
- [x] Telas Clientes, Contratos, Campanhas, Equipes e Produtividade + sidebar agrupada
- [ ] Integracao com discador/PABX para TMA, TME, nivel de servico e aderencia a escala

## Proximos passos imediatos
1. Expandir testes FE para holerite, rescisao e formularios de admissao/demissao; medir e elevar a cobertura JaCoCo
2. Integrar discador/PABX ou importacao de arquivos para TMA, TME, nivel de servico e aderencia a escala
3. Ligar fail-on-violation do PMD/SpotBugs/Checkstyle apos zerar violacoes criticas
4. ~~Decidir destino do RabbitMQ~~ — decidido: removido (Fase 5); readicionar apenas com NotificationService real
5. Implementar WebSocket + NR-17 + AFD como proxima release funcional

---

> Extraido do README em 19/12/2026.

## 🗺️ Roadmap

### Fase 1: Fundação e Módulo RH Básico (Semanas 1-8) ✅
- ✅ Setup do projeto e configuração do ambiente
- ✅ Autenticação e autorização (JWT + roles)
- ✅ CRUD de funcionários, departamentos, cargos e equipes
- ✅ Módulo de admissão e demissão (fluxos e cálculo básico de rescisão)
- ✅ Gestão de documentos (upload/download, validade, alertas a vencer/vencidos)
- ✅ **Frontend React** (login, dashboard, CRUDs, layout responsivo)

### Fase 2: Controle de Ponto e Escala (Semanas 9-16) ✅
- ✅ Modelagem de escalas de trabalho (6x1, 12x36, comercial, plantões)
- ✅ CRUD de escalas e vinculação a funcionários
- ✅ Entidade RegistroPonto (entrada, saída, intervalo)
- ✅ API para bater ponto e listar registros por período
- ✅ Service para totalizar horas normais e extras
- ✅ Regras CLT (44h semanais, 50% extra)
- ✅ Entidades: Ferias, Afastamento
- ✅ Fluxo de solicitação e aprovação
- ✅ Dashboard de RH (headcount, turnover, documentos vencendo)
- ✅ Gráficos e cards no frontend

### Fase 3: Módulo Financeiro e Folha (Semanas 17-24) ✅
- ✅ Entidades ContaPagar e ContaReceber
- ✅ CRUD de contas com status e vencimentos
- ✅ Cálculo da folha de pagamento (CLT completa)
- ✅ Cálculo automático de INSS, IRRF, FGTS
- ✅ Gestão de proventos e descontos variáveis
- ✅ Geração de contracheques em PDF (JasperReports)
- ✅ Agendamento automático da folha (@Scheduled)
- ✅ Processamento: CRIAÇÃO → PROCESSAMENTO → PAGAMENTO
- ✅ Validação de duplicatas por funcionário/mês

### Fase 4: Comissões, Vendas e Dashboards Reais (Semanas 25-32) ✅
- ✅ Entidade e Módulo Vendas (Back-end base)
- ✅ Integração de Dados Reais nos Gráficos (Dashboard e Tela Vendas)
- ✅ Endpoints analíticos (Resumo Mensal e Ranking Diário)
- ✅ Configuração de Metas (Ex: Meta Diária de 1400)
- ✅ Substituição dos Mocks Recharts para `TanStack Query`

### Fase 5: Módulo de Auditoria, Configurações e Implantação (Semanas 33-36) 🚧
- ✅ Entidade e Tabela `ParametroSistema` (Chaves Dinâmicas)
- ✅ Injeção Dinâmica da `META_VENDAS_DIARIA` em Tela de Vendas
- ✅ Injeção de Interceptador AOP (`@Audited`) nas Rotas de Delete e Criar
- ✅ Painel de **Settings.tsx** (Usuários, Auditoria de Logs Seguros, e Parâmetros Front-End)
- ✅ Segurança P0/P1: CORS restrito, Actuator/Swagger protegidos, secrets obrigatórios (JWT/Jasypt), refresh token validado, seed endurecido
- ✅ Testes unitários backend (JUnit 5 + Mockito): cálculo de rescisão, regras de comissão, JWT provider e resumo da operação
- ✅ Integração real com Testcontainers: Flyway V1–V20 + `ddl-auto=validate` e fluxo vertical completo da operação
- ✅ Vitest + React Testing Library no frontend: 26 testes cobrindo Clientes, Contratos, Campanhas, Equipes, Produtividade e Comissões
- ✅ Dockerfiles backend/frontend, `docker-compose` e CI GitHub Actions (`mvn verify`, lint/typecheck/Vitest/build e Docker build)
- ✅ PMD, Checkstyle e SpotBugs reativados no `verify` em modo gradual (relatórios sem quebrar o build)
- ⏳ Pendente: ampliar cobertura frontend, elevar a meta JaCoCo e ligar `fail-on-violation` após zerar as violações críticas
- ~~Testes com usuários reais finalizados~~ (não confirmado — cobertura ainda parcial)

### Fase 6: Operação, Clientes e Contratos ✅
- ✅ Modelo comercial `Cliente → Contrato → Campanha → EquipeCampanha`
- ✅ Vínculo opcional de vendas a campanhas (`vendas.campanha_id`)
- ✅ CRUD de clientes e contratos com validação e bloqueio de exclusão
- ✅ CRUD de campanhas, alocação/desalocação de equipes
- ✅ Indicadores por campanha: receita rateada, custo estimado, margem, vendas e meta
- ✅ Novas telas: Clientes, Contratos, Campanhas, Equipes e Produtividade
- ✅ Sidebar agrupada por área, com filtro de permissões por rota
- ✅ Dashboard sem métricas fixas: headcount, receita contratada, margem e resumo da operação vêm das APIs
- ✅ Itens de menu e ações alinhados às regras `@PreAuthorize` do backend
- ✅ Custo por campanha com encargos, FGTS, provisões de 13º/férias e benefícios da empresa, com alíquotas configuráveis
- ⏳ Pendente: integração com discador/PABX para TMA, TME e nível de serviço

