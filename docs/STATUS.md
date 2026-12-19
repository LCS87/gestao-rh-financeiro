# Status, recursos e pendencias

> Extraido do README em 19/12/2026.

## 🔧 Recursos Implementados

### Módulo RH ✅
- **Funcionários**: CRUD completo com 45+ campos de cadastro
  - 📋 Informações Pessoais: Nome, CPF, RG, Data Nascimento, Estado Civil, Gênero, Deficiência
  - 📞 Contato: Email, Telefones, Endereço Completo (Rua, Número, Bairro, Cidade, Estado, CEP)
  - 📄 Documentação: PIS, CTPS, Título Eleitor, Reservista, CNH, Escolaridade
  - 💳 Dados Bancários: Banco, Agência, Conta, Tipo Conta, Chave PIX
  - 📋 Contrato: Data Admissão, Cargo, Departamento, Salário, Tipo Contrato, Horário, Supervisor
  - 🚨 Contato Emergência: Nome, Parentesco, Telefone
  - ✏️ **Edição Completa**: Editar todos os dados do funcionário
  - 👁️ **Modal de Detalhes**: Clique no nome para visualizar informações completas
  - 🗑️ **Exclusão**: Remover funcionários com confirmação
- **Departamentos/Cargos**: Estrutura organizacional com CRUD completo
- **Admissão/Demissão**: Fluxos completos com cálculos rescisórios
- **Documentos**: Upload, download, controle de validade com CRUD
- **Escalas**: Configuração 6x1, 12x36, comercial, plantões com CRUD
- **Ponto**: Registro de entrada/saída, cálculo de horas extras
- **Férias**: Solicitação, aprovação, controle de períodos
- **Afastamentos**: Tipos variados, controle de períodos
- **Dashboard**: Indicadores em tempo real com navegação completa

### Módulo Financeiro ✅
- **Contas a Pagar**: Gestão completa com status e vencimentos
- **Contas a Receber**: Controle de recebíveis e carteira
- **Folha de Pagamento**: Cálculo CLT (INSS, IRRF, FGTS)
- **Contracheques**: Geração em PDF com JasperReports
- **Comissões**: Sistema completo com gamificação e rankings
- **Dashboard Financeiro**: Widgets em tempo real e KPIs
- **Relatórios Gerenciais**: Análises e exportações

### Módulo Operação e Comercial ✅
- **Clientes**: cadastro de empresas contratantes, com CNPJ único e status
- **Contratos**: valor mensal, vigência, modelo de cobrança, SLA e status
- **Campanhas**: vínculo com contrato, meta mensal, status e período
- **Equipes**: alocação em campanhas com data de início/fim
- **Indicadores por campanha**: receita rateada, custo estimado, margem, vendas e atingimento de meta
- **Vendas vinculadas**: venda pode ser associada a uma campanha ativa
- **Produtividade**: tela dedicada, com aviso explícito de que métricas de telefonia não são estimadas

### Módulo Testes 🚧 (em andamento)
- **Testes unitários backend**: JUnit 5 + Mockito — cálculo de rescisão, regras de comissão, JWT provider e resumo da operação (`src/test/java`)
- **Testes frontend**: Vitest + React Testing Library — Clientes, Contratos, Campanhas, Equipes e Produtividade
- ⏳ Pendente: testes de integração com Testcontainers, ampliação da cobertura frontend, meta de cobertura > 70%
- ~~Deploy / sistema completo de implantação~~ (não realizado — Dockerfile da app e CI ausentes)

### Frontend Moderno ✅ (parcial)
- **React 19 + TypeScript**: Interface moderna e type-safe
- **Shadcn/UI + Tailwind**: Design system profissional
- **Navegação Completa**: Sidebar funcional com routing (inclui Documentos, Avaliações, Mural, Benefícios, Ponto, Escalas, Admissão/Demissão, Comissões e Relatórios)
- **Dashboards Inteligentes**: Indicadores reais via `/rh/dashboard/indicadores`
- **Simulador de Comissão e Apuração Mensal**: tela Comissoes.tsx integrada ao backend
- **Central de Relatórios**: exportação CSV e PDF (provisões, turnover/absenteísmo, DRE)
- **Modais Interativos**: Popup de detalhes dos funcionários
- **Formulários Avançados**: validação com Zod + React Hook Form
- ❌ Não implementados: Gamificação/Kanban de admissão completo, Gantt drag-and-drop de escalas (versão atual é grade semanal), acesso externo "multi-dispositivo" como produto

### Funcionalidades Técnicas ✅
- **Autenticação**: JWT com refresh token
- **Autorização**: RBAC com roles (ADMIN, RH, FINANCEIRO, etc.)
- **Segurança**: Jasypt para dados sensíveis
- **Cache**: Redis para performance (uso atual: `@Cacheable` em parâmetros de sistema)
- **Mensageria**: RabbitMQ **removido** na Fase 5 (dependência amqp e serviço do compose eliminados — não havia produtor/consumidor; readicionar quando houver NotificationService assíncrono)
- **Agendamento**: Tarefas automáticas com @Scheduled
- **Relatórios**: JasperReports para PDFs
- **Documentação**: OpenAPI/Swagger integrado

---


## ⚠️ Pendências Conhecidas (Fase 5 e backlog)

1. ~~**CI/CD e Docker**~~: concluído — Dockerfiles backend/frontend, serviços no compose e pipeline GitHub Actions.
2. **Testes**: 41 testes backend (incluindo Testcontainers + fluxo vertical) e 26 testes frontend. Cobertura ainda abaixo da meta de 70%; faltam holerite, rescisão e formulários de admissão/demissão no FE. O gate do JaCoCo está em 20% e deve subir gradualmente.
3. **Qualidade estática**: PMD, Checkstyle e SpotBugs rodam no `verify` em modo gradual (relatórios sem quebrar o build). Ainda há violações a zerar antes de ligar `fail-on-violation`.
4. ~~**Dead code**~~: `test.py` e `auth-design-placeholder.ipynb` removidos.
5. ~~**RabbitMQ**~~: decisão tomada na Fase 5 — **removido** (sem producer/consumer no código).
6. **Placeholders restantes**: alguns indicadores de analytics ainda estimados.
7. **Backlog call center**: WebSocket (metas/documentos a vencer), pausas NR-17, exportação AFD/AFDT (Portaria 671), vinculação em lote de escalas, conclusão do módulo de avaliação de desempenho.
8. **Telefonia**: TMA, TME, nível de serviço e aderência à escala dependem de integração com discador/PABX ou importação de arquivos; não há dados reais nem estimativas fabricadas.
9. **Margem contábil**: o custo por campanha inclui salário base, encargos, FGTS, provisões de 13º/férias e benefícios com valor empresa, com alíquotas configuráveis. Ainda é uma estimativa gerencial; para fechamento contábil, usar a DRE.
10. ~~**Migrations x Hibernate**~~: resolvido - o perfil base agora usa Flyway + `ddl-auto: validate`, validado pelo `FlywaySchemaIntegrationTest` em banco vazio. O schema tem 17 migrations históricas (V1–V9 e V12–V19; V10/V11 nunca existiram) mais a V20.
11. ~~**docs/ROADMAP.md**~~: reconciliado com o status real em 20/10/2026.
12. **Segredos no histórico**: `.env`, binários e logs saíram do HEAD, mas continuam no histórico do Git; a limpeza exige `git filter-repo` + force-push (não executada).
13. **LGPD**: criptografia de colunas e mascaramento de CPF/conta nas respostas ainda pendentes - ver `docs/LGPD.md`.
14. **Spring Boot 4**: o projeto está na 3.5.5 (última linha 3.x); a migração para 4.x (Spring Security 7, Jackson 3, Testcontainers 2) é o próximo passo estrutural quando a base de testes crescer.

---

**Versão**: 1.0.0-SNAPSHOT  
**Última atualização**: Outubro 2026  
**Status**: Fases 1–4 e 6 concluídas ✅ | Fase 5 em andamento 🚧 (segurança P0/P1, testes backend com Testcontainers, fluxo vertical de Operação e 26 testes frontend entregues; pendentes: ampliação da cobertura frontend/backend, zeragem de violações estáticas e integração de telefonia).

**Acesso**: Local (Vite na porta 3007) — deploy externo ainda não configurado.

## Revisão de 19/12/2026

### Concluído nesta rodada
- `.env`, binários do ngrok, logs e `target/` removidos do versionamento e do histórico (32 commits reescritos; pack de 24,67 MiB para 563 KiB). Backup em `gestao-rh-financeiro-pre-rewrite.bundle` fora do repositório.
- gitleaks no CI, Dependabot e `.gitignore` atualizado.
- Flyway habilitado + `ddl-auto: validate` no perfil base, validado por Testcontainers.
- Folha parametrizada (INSS/IRRF com vigência, V20) e 11 testes novos; gate JaCoCo em 20%.
- Auditoria de leitura em funcionários/documentos; erro genérico sem stack trace na resposta.
- Spring Boot 3.5.5 e springdoc 2.8.17.
- README dividido: raiz com visão geral/como rodar/links; detalhes em `docs/`.
- Code splitting no frontend (React.lazy + manualChunks).

### Pendente (em ordem de prioridade)
1. Rotacionar `JWT_SECRET`, `JASYPT_PASSWORD` e `DB_PASSWORD`; pedir purge dos refs de PR antigos ao suporte do GitHub.
2. LGPD: criptografia de colunas, mascaramento de CPF/conta nas respostas e retenção de ex-funcionários.
3. Migração para Spring Boot 4 (hoje 3.5.5, última linha 3.x).
4. Ampliar cobertura de testes (21% atual; gate 20%; meta 70%), priorizando `modulofinanceiro` e `modulo_comissoes`.
5. Revisar os 16 `catch (Exception)` (destaque para o catch vazio em `VendaService` e o fluxo transacional de `FolhaPagamentoService`).
6. Portaria 671: testes de aceitação de AFD/AFDT se o ponto for usado para fins legais.
7. Agendar o backup (`scripts/backup-db.ps1`) e testar restauração periodicamente.
