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
- **Testes backend**: 79 testes JUnit 5 + Mockito, incluindo integração com Testcontainers/Postgres real (Flyway, fluxo vertical, parâmetros de folha, cadastro completo, LGPD) e 5 regras ArchUnit
- **Testes frontend**: Vitest + React Testing Library — Clientes, Contratos, Campanhas, Equipes, Produtividade, Comissões, formatação e componentes compartilhados (26 testes)
- ⏳ Pendente: ampliação da cobertura frontend/backend e meta de cobertura > 70%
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
- **Segurança**: Jasypt para propriedades sensíveis e AES-256-GCM com blind index para colunas LGPD de funcionários (CPF, documentos, banco/PIX, saúde); mascaramento por perfil e retenção opt-in
- **Cache**: Redis para performance (uso atual: `@Cacheable` em parâmetros de sistema)
- **Mensageria**: RabbitMQ **removido** na Fase 5 (dependência amqp e serviço do compose eliminados — não havia produtor/consumidor; readicionar quando houver NotificationService assíncrono)
- **Agendamento**: Tarefas automáticas com @Scheduled
- **Relatórios**: JasperReports para PDFs
- **Documentação**: OpenAPI/Swagger integrado

---


## ⚠️ Pendências Conhecidas (Fase 5 e backlog)

1. ~~**CI/CD e Docker**~~: concluído — Dockerfiles backend/frontend, serviços no compose e pipeline GitHub Actions.
2. **Testes**: 102 classes de teste backend (+1 neste lote: AvaliacaoDesempenhoService) e 26 testes frontend. Cobertura backend 45,69% linhas / 8,00% branches (gate JaCoCo 44%/7%, meta 70%). Faltam holerite, rescisao e formularios de admissao/demissao no FE.
3. **Qualidade estatica**: PMD, Checkstyle e SpotBugs ativos no `verify` com fail-on-violation/failOnError=true. PMD usa `config/pmd/ruleset.xml` (escopo errorprone+multithreading) com exclusoes documentadas para regras deprecadas/ruidosas no legado (DataflowAnomalyAnalysis, AvoidDuplicateLiterals, AvoidLiteralsInIfCondition, UseConcurrentHashMap, NullAssignment). Corrigidos: dead store SpotBugs, UseLocaleWithCaseConversions, MissingSerialVersionUID, CloseResource e NOPMD pontual para reflexao Jasper.
4. ~~**Dead code**~~: `test.py` e `auth-design-placeholder.ipynb` removidos.
5. ~~**RabbitMQ**~~: decisão tomada na Fase 5 — **removido** (sem producer/consumer no código).
6. **Placeholders restantes**: alguns indicadores de analytics ainda estimados.
7. **Backlog call center**: WebSocket (metas/documentos a vencer), pausas NR-17, exportação AFD/AFDT (Portaria 671), vinculação em lote de escalas, conclusão do módulo de avaliação de desempenho.
8. **Telefonia**: TMA, TME, nível de serviço e aderência à escala dependem de integração com discador/PABX ou importação de arquivos; não há dados reais nem estimativas fabricadas.
9. **Margem contábil**: o custo por campanha inclui salário base, encargos, FGTS, provisões de 13º/férias e benefícios com valor empresa, com alíquotas configuráveis. Ainda é uma estimativa gerencial; para fechamento contábil, usar a DRE.
10. ~~**Migrations x Hibernate**~~: resolvido - o perfil base usa Flyway + `ddl-auto: validate`, validado pelo `FlywaySchemaIntegrationTest` em banco vazio. O schema tem 21 migrations (V1–V9 e V12–V23; V10/V11 nunca existiram), incluindo parâmetros legais de folha 2025/2026 (V20/V21), cadastro completo (V22) e criptografia LGPD (V23).
11. ~~**docs/ROADMAP.md**~~: reconciliado com o status real em 20/10/2026.
12. **Segredos no histórico**: `.env`, binários e logs saíram do HEAD, mas continuam no histórico do Git; a limpeza exige `git filter-repo` + force-push (não executada).
13. **LGPD**: fundação entregue — criptografia AES-256-GCM em colunas sensíveis de funcionários com blind index de CPF, mascaramento por perfil, migração automática de legado e retenção/anonimização opt-in. Pendentes: validação jurídica da retenção, rotação de chaves, direitos do titular (exportação/eliminação), ampliação para saúde/afastamentos/documentos e cadastro de bases legais - ver `docs/LGPD.md`.
14. **Spring Boot 4**: o projeto está na 3.5.5 (última linha 3.x); a migração para 4.x (Spring Security 7, Jackson 3, Testcontainers 2) é o próximo passo estrutural quando a base de testes crescer.
15. **Módulos de expansão (Fases 1-4)**: **Módulo 1 (ATS/recrutamento) - fundação backend em evolução** (V24/V25 + APIs de vagas/candidatos/candidaturas/kanban/entrevistas/indicadores/CSV, aprovação/admissão assistida, filtros de busca, gestão de etapas por candidatura, upload de currículo e trilha de consentimento LGPD; retenção de candidatos opt-in). Pendentes M1: UI frontend ATS, armazenamento externo (S3/compatível) e regras jurídicas avançadas de consentimento/termo. **Módulo 2** depende de contrato MIRROR-DB (`login_history`/`work_break_history`). M2 (discadora/produtividade): fundação em evolução (V28/V29 + adapter HTTP MIRROR-DB + endpoints /telefonia/* + registro manual + vínculo agente-funcionário + NR-17 básico + conciliação discador×ponto + teste de integração); bloqueio permanece: API MIRROR-DB não expõe login_history/work_break_history (sync falha com erro explícito de contrato pendente). M3 (SST): fundação iniciada (V30 + ASO/atestados/CAT/PCMSO, RBAC ADMIN/RH/SST, criptografia de campos clínicos, agregação de absenteísmo por CID sem indivíduo, validação de ASO vencido/inapto) + teste de integração. eSocial fora. M4 (qualidade/treinamento): fundação iniciada (V31 + monitorias/feedbacks/PDI/treinamentos/certificações/scorecard, bônus sugestivo por faixa; fórmula final pendente de validação) + teste de integração.

---

**Versão**: 1.0.0-SNAPSHOT  
**Ultima atualizacao**: 20/12/2026  
**Status**: Fases 1–4 e 6 concluídas ✅ | Fase 5 em andamento 🚧 (hardening de configuração/segredos, fundação LGPD, cadastro completo de funcionário, parâmetros legais de folha 2025/2026, 79 testes backend, 26 testes frontend e 5 regras ArchUnit entregues; pendentes: ampliação da cobertura, zeragem de violações estáticas, validação jurídica da retenção e módulos de expansão).

**Acesso**: Local (Vite na porta 3007) — deploy externo ainda não configurado.

## Revisão de 19/12/2026

### Concluído nesta rodada
- `.env`, binários do ngrok, logs e `target/` removidos do versionamento e do histórico (32 commits reescritos; pack de 24,67 MiB para 563 KiB). Backup em `gestao-rh-financeiro-pre-rewrite.bundle` fora do repositório.
- gitleaks no CI, Dependabot e `.gitignore` atualizado.
- Hardening de configuração: `application-prod.yml` sem fallbacks de segredos, `ProducaoConfigValidator` fail-fast (JWT/LGPD/chaves obrigatórias, placeholders e defaults proibidos), logs SQL/Hibernate em `WARN`, `docker-compose` e `.env.example` com variáveis obrigatórias.
- Flyway habilitado + `ddl-auto: validate` no perfil base, validado por Testcontainers.
- Parâmetros legais de folha 2025/2026 (V20/V21), desconto simplificado e redução do IRRF da Lei 15.270/2025 no cálculo; validação em Postgres real.
- Cadastro completo de funcionário (V22): persistência dos 45+ campos, aliases do frontend, resolução/criação de cargo e departamento, DTO de resposta separado.
- Fundação LGPD (V23): criptografia AES-256-GCM de colunas sensíveis, blind index de CPF, migração idempotente de legado, mascaramento por perfil, retenção/anonimização opt-in, logs sem nomes na geração de folha.
- Gate JaCoCo elevado para 28% linhas / 4% branches; 5 regras ArchUnit; 79 testes backend passando.
- Spring Boot 3.5.5 e springdoc 2.8.17.
- README e documentação atualizados (LGPD, status e variáveis).

### Pendente (em ordem de prioridade)
1. Rotacionar `JWT_SECRET`, `JASYPT_PASSWORD`, `DB_PASSWORD` e `LGPD_ENCRYPTION_KEY`; pedir purge dos refs de PR antigos ao suporte do GitHub.
2. LGPD: validação jurídica da retenção, plano de rotação/versão de chaves, exportação/eliminação do titular e ampliação da criptografia para saúde/afastamentos/documentos.
3. Iniciar módulos de expansão conforme prioridade aprovada; Módulo 2 bloqueado até o contrato do MIRROR-DB expor `login_history`/`work_break_history`.
4. Migração para Spring Boot 4 (hoje 3.5.5, última linha 3.x).
5. Ampliar cobertura de testes (28,41% linhas / 4,28% branches; gate 28%/4%; meta 70%), priorizando `modulofinanceiro` e `modulo_comissoes`.
6. Revisar os 16 `catch (Exception)` (destaque para o catch vazio em `VendaService` e o fluxo transacional de `FolhaPagamentoService`).
7. Portaria 671: testes de aceitação de AFD/AFDT se o ponto for usado para fins legais.
8. Agendar o backup (`scripts/backup-db.ps1`) e testar restauração periodicamente.










## Item 8 - Externos / decisões (acionável)

Status consolidado em 2026-12-26 (itens 1-7 da sequência executados no código; pendências abaixo exigem ação externa/decisão).

### Concluído no código (itens 1-7)
- Item 1: hardening operacional seguro (log JWT inválido, restauração/log em ContrachequeController, AgendamentoFolhaService com `REQUIRES_NEW` por item).
- Item 2: qualidade estática com fail-on-violation no `verify` (PMD/Checkstyle/SpotBugs) + ruleset PMD documentado (`config/pmd/ruleset.xml`).
- Item 3: cobertura ampliada (testes unitários financeiro/RH/ponto/folha/agendamento/avaliação/recrutamento/telefonia/controllers); JaCoCo atual 91,69% linhas / 71,81% branches (gate 90,5%/70,5%, meta 80-90% linhas superada; gerados Lombok excluídos via `lombok.config`).
- Item 4 (M2): endpoints de produtividade/NR-17 (`GET /telefonia/produtividade/agentes`, `GET /telefonia/nr17/resumo`) e agregações; sync MIRROR-DB mantém bloqueio explícito por contrato.
- Item 5 (M3): anexos ASO/atestado (V32, upload/list/download, RBAC ADMIN/RH/SST, auditado) + bloqueio opt-in por ASO vencido (`app.sst.bloquear-aso-vencido`, default `false`) integrado no registro de ponto via porta `core.sst.AsoVigenciaValidator`.
- Item 6 (M4): bônus de qualidade configurável por parâmetros (`QUALIDADE_BONUS_FAIXA*_NOTA/PCT`, defaults preservados) + critérios de monitoria configuráveis (V33, CRUD `/qualidade/criterios`).
- Item 7 (M1 UI): MVP frontend ATS em `/recrutamento` (vagas/candidatos/banco de talentos/candidaturas-kanban) usando endpoints existentes.

### Decisões/ações externas pendentes (bloqueiam produção ou fechamento funcional)
| # | Pendência | Dono sugerido | Impacto | Ação objetiva |
|---|---|---|---|---|
| E1 | Rotação real de segredos (`JWT_SECRET`, `JASYPT_PASSWORD`, `DB_PASSWORD`, `LGPD_ENCRYPTION_KEY`) | DevOps/Sec | Segurança/LGPD | Rotacionar em ambiente/secret manager; nunca commitar `.env`; validar login/cripto após rotação. |
| E2 | Purge de refs/histórico antigo no GitHub (segredos previamente commitados) | DevOps + Suporte GitHub | Segurança | Solicitar purge de PR refs/cache; confirmar que segredos antigos são inválidos. |
| E3 | Validação jurídica LGPD (retenção 5 anos, campos anonimizados, base legal, direitos do titular) | Jurídico/DPO | Conformidade | Revisar `docs/LGPD.md`; definir prazo/campos; só então habilitar `LGPD_RETENCAO_HABILITADA=true`. |
| E4 | Validação contábil/tributária folha (IRRF simplificado 2024/V21, redução Lei 15.270/2025) | Contábil | Cálculo folha | Homologar cenários reais; confirmar vigências e parâmetros. |
| E5 | Contrato MIRROR-DB para `login_history`/`work_break_history` (dono/prazo/campos) | Produto/Integrações | M2 real | Definir contrato API/adapter; após isso implementar sync real (sem leitura direta de DB). |
| E6 | Fonte de verdade de comissão (%/regra por campanha/venda) | Comercial/Financeiro | Comissões | Confirmar regra; parametrizar antes de automatizar cálculo definitivo. |
| E7 | Regras NR-17 (limites pausa/jornada de teleatendimento) | RH/ Jurídico trabalhista | M2/NR-17 | Validar limiares e evidências; ajustar parâmetros/alertas. |
| E8 | Regra de obrigatoriedade do bloqueio ASO vencido | RH/SST | M3 operacional | Decidir quando ligar `SST_BLOQUEAR_ASO_VENCIDO=true` (por ambiente/unidade). |
| E9 | Roles/escopo de saúde (quem pode ver anexos/CID detalhado) | RH/SST/DPO | LGPD | Confirmar matriz de acesso; manter mínimo necessário. |
| E10 | Fórmula final do bônus M4 | RH/Operação | M4 | Validar faixas/pesos/percentuais; ajustar chaves `QUALIDADE_BONUS_FAIXA*`. |
| E11 | Portaria 671 (AFD/AFDT/aceite legal do ponto) | RH/Jurídico | Ponto legal | Definir se ponto será prova legal; executar testes de aceite e requisitos. |

### Observações operacionais
- Não alterar/expor `.env` local; não commitar segredos.
- Não limpar/commitar checkout local do MIRROR-DB.
- `SST_BLOQUEAR_ASO_VENCIDO` permanece desligado por padrão até decisão E8.
- `LGPD_RETENCAO_HABILITADA` permanece desligado por padrão até decisão E3.
