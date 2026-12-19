# Sistema de Gestão de RH e Financeiro para Call Center

Sistema integrado de gestão de Recursos Humanos e Financeiro desenvolvido para empresas de call center com alta rotatividade, operando em ambiente on-premise.

## 📋 Visão Geral

Este sistema foi projetado para resolver os principais desafios de gestão de RH e financeiro em call centers:

- ✅ Alta rotatividade de funcionários (admissões e demissões constantes)
- ✅ Controle de documentos admissionais e exames periódicos
- ✅ Gestão de escalas rotativas (6x1, 12x36, plantões)
- ✅ Cálculo de comissões complexas por vendas
- ✅ Folha de pagamento com variáveis e descontos
- ✅ Fluxo de caixa integrado com provisão de folha
- ✅ Clientes, contratos, campanhas e alocação de equipes com margem estimada por campanha
- ✅ Operação em servidor local sem dependência de nuvem

## 🏗️ Arquitetura

### Estrutura Modular

O sistema é um **Monolito Modular Maven** (um único JAR) organizado por packages em `src/main/java/br/com/callcenter/`:

```
br.com.callcenter/
├── core/                  # Segurança (JWT), config, auditoria, usuários, parâmetros
├── modulorh/              # Funcionários, departamentos, ponto, escalas, férias,
│                          # admissão/demissão, documentos, vendas, benefícios, engajamento
├── moduloclientes/        # Clientes contratantes, contratos e condições comerciais
├── modulooperacao/        # Campanhas, alocação de equipes e indicadores de operação
├── modulofinanceiro/      # Contas, folha de pagamento, agendamentos, contracheques
├── modulo_comissoes/      # Regras de comissão, apuração e simulação
├── moduloanalytics/       # Indicadores e analytics (parcial — placeholders restantes)
└── modulorelatorios/      # Relatórios gerenciais (CSV + PDF via JasperReports)
```

Dentro de cada package, a organização segue camadas **API (Controller) → Application (Service) → Domain (Entidades/regras) → Infrastructure (Repositories)**, sem fronteiras físicas de módulo Maven.

> ⚠️ *Planejado vs real*: módulos separados (ex.: `modulo-notificacoes`, `modulo-dashboard`) e RabbitMQ como mensageria **não existem no código** — documentos ficam dentro de `modulorh` e o RabbitMQ foi removido na Fase 5 (não havia producer/consumer no código).

## 🛠️ Tecnologias

### Backend
- **Java 17 LTS**
- **Spring Boot 3.5.x**
- **Spring Security + JWT** (com `@EnableMethodSecurity` / RBAC ativo)
- **Spring Data JPA + Hibernate**
- **PostgreSQL 15** (docker-compose: porta 5432, banco `gestao_rh_financeiro`)
- **Redis 7** (declarado; uso atual limitado a `@Cacheable` em parâmetros)
- **Flyway** (V1–V9, V12–V19 e V20; habilitado em todos os perfis, com `ddl-auto=validate`)
- **JasperReports** (Relatórios PDF e contracheque)
- **SpringDoc OpenAPI** (Documentação API)

### Frontend
- **React 19** + **TypeScript**
- **Vite 7** (build; dev server na porta **3007**)
- **React Router** (navegação)
- **TanStack Query** (dados)
- **Tailwind CSS** (estilos)
- **Axios** (API)
- **Lucide React** (ícones)

### Infraestrutura
- **Docker & Docker Compose** (infra + app: Postgres, Redis, backend via Dockerfile multi-stage, frontend via Nginx)
- ~~Nginx / Prometheus / Grafana~~ (planejados, **não implementados**)

## 🚀 Como Executar

### Pré-requisitos

- Java 17 ou superior
- Maven 3.8+
- Docker e Docker Compose
- Git

### Passo a Passo

1. **Clone o repositório**
```bash
git clone <url-do-repositorio>
cd gestao-rh-financeiro
```

2. **Inicie os serviços com Docker Compose**
```bash
docker-compose up -d
```

Isso irá iniciar:
- PostgreSQL (porta 5432)
- Redis (porta 6379)

3. **Configure as variáveis de ambiente** (opcional)

Crie um arquivo `.env` na raiz do projeto ou configure as variáveis:

```env
DB_USERNAME=postgres
DB_PASSWORD=postgres
REDIS_HOST=localhost
REDIS_PORT=6379
JWT_SECRET=your-secret-key-minimum-32-characters
JASYPT_PASSWORD=your-jasypt-password
SPRING_PROFILES_ACTIVE=dev
```

4. **Execute as migrações do banco**

As migrações são executadas automaticamente via Flyway na inicialização, de **V1 até V20** (a numeração tem buracos: V10 e V11 nunca existiram; são 17 migrations até a V19 mais a V20, de parâmetros legais da folha). Inclui a V18, que cria clientes, contratos, campanhas e a alocação de equipes, e a V19, que cria as tabelas financeiras/relatórios ausentes em instalações limpas e alinha tipos de percentual. A V15 foi ajustada para criar as FKs de avaliação somente depois da tabela `formularios_avaliacao`, permitindo instalação limpa em banco vazio.

5. **Execute o backend**

```bash
mvn spring-boot:run
```

Ou compile e execute:

```bash
mvn clean package
java -jar target/gestao-rh-financeiro-1.0.0-SNAPSHOT.jar
```

> **Nota:** Se a porta 8080 estiver em uso, execute com outra porta:
> ```powershell
> $env:SERVER_PORT="8081"; mvn spring-boot:run
> ```
> Nesse caso, ajuste o proxy no `frontend/vite.config.ts` para `target: 'http://localhost:8081'`.

6. **Execute o frontend**

```bash
cd frontend
npm install
npm run dev
```

### ✅ Qualidade de código (frontend)

O frontend inclui lint (ESLint) e formatação (Prettier):

```bash
cd frontend
npm run lint
npm run lint:fix
npm run format
```

7. **Acesse a aplicação**

#### 🏠 Acesso Local (Rede Interna)
- **Interface web**: http://localhost:3007 (porta configurada no `vite.config.ts`)
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html (autenticação exigida em produção)
- **API Docs**: http://localhost:8080/api-docs
- **Health**: http://localhost:8080/actuator/health (protegido — apenas ROLE_TI/ADMIN)
- **PostgreSQL**: localhost:5432 / banco `gestao_rh_financeiro` (via docker-compose)

#### 📱 Acesso Remoto (Mesma Rede Wi-Fi)
- Ajuste o IP da máquina local (`ipconfig`/`ifconfig`) e acesse via rede: `http://SEU_IP:3007` (Vite configurado com `host: 0.0.0.0`).

#### 🌐 Acesso Externo
> ⚠️ **Nota de segurança**: exposição via túnel (ngrok, port forwarding etc.) é prática de laboratório/desenvolvimento, **não recomendada para produção**. Para deploy real, use HTTPS com Nginx/reverse proxy autenticado e CORS restrito. Os Dockerfiles e o pipeline de CI estão no repositório (`Dockerfile`, `frontend/Dockerfile`, `.github/workflows/ci.yml`); o deploy automatizado em produção ainda não está configurado.

O frontend faz proxy de `/api` para o backend (porta configurada no `vite.config.ts`).

8. **Login padrão (exclusivo para desenvolvimento)**

- **Usuário**: `admin` / **Senha**: definida em `ADMIN_SEED_PASSWORD` (env) — o seed com senha padrão `admin123` só é ativado no profile `dev`.
- O `DataInitializer` cria usuários ADMIN, TI, RH, FINANCEIRO, SUPERVISOR e VISUALIZADOR na primeira execução (somente em dev; em produção use migração/IDP com senhas fortes).

## 📚 Documentação da API

Após iniciar o backend, acesse o Swagger UI:

http://localhost:8080/swagger-ui.html

### Principais Endpoints

#### Módulo RH
- `GET /rh/funcionarios` - Listar funcionários
- `POST /rh/funcionarios` - Criar funcionário
- `GET /rh/escalas` - Listar escalas de trabalho
- `GET /rh/ponto/funcionario/{id}/calcular-horas` - Calcular horas trabalhadas
- `GET /rh/dashboard/indicadores` - Indicadores de RH

#### Módulo Financeiro
- `GET /financeiro/contas-pagar` - Listar contas a pagar
- `POST /financeiro/contas-pagar` - Criar conta a pagar
- `GET /financeiro/folha-pagamento/mes/{anoMes}` - Listar folhas do mês
- `POST /financeiro/folha-pagamento/funcionario/{id}/mes/{anoMes}` - Gerar folha
- `GET /financeiro/contracheques/{id}/pdf` - Baixar contracheque
- `POST /financeiro/agendamento-folha/gerar/{anoMes}` - Gerar folhas mensais

#### Módulo Clientes e Contratos
- `GET /clientes` - Listar clientes contratantes
- `POST /clientes` - Cadastrar cliente (ADMIN/FINANCEIRO)
- `PUT /clientes/{id}` - Atualizar cliente (ADMIN/FINANCEIRO)
- `DELETE /clientes/{id}` - Excluir cliente sem contratos (ADMIN/TI)
- `GET /contratos` - Listar contratos
- `GET /contratos/cliente/{clienteId}` - Contratos de um cliente
- `POST /contratos` - Cadastrar contrato (ADMIN/FINANCEIRO)
- `PUT /contratos/{id}` - Atualizar contrato (ADMIN/FINANCEIRO)
- `DELETE /contratos/{id}` - Excluir contrato sem campanhas (ADMIN/TI)

#### Módulo Operação
- `GET /operacao/campanhas` - Listar campanhas
- `POST /operacao/campanhas` - Criar campanha (ADMIN/SUPERVISOR)
- `PUT /operacao/campanhas/{id}` - Atualizar campanha (ADMIN/SUPERVISOR)
- `DELETE /operacao/campanhas/{id}` - Excluir campanha (ADMIN/TI)
- `GET /operacao/campanhas/{id}/equipes` - Equipes alocadas na campanha
- `POST /operacao/campanhas/equipes` - Alocar equipe (ADMIN/SUPERVISOR)
- `DELETE /operacao/campanhas/{campanhaId}/equipes/{equipeId}` - Remover alocação (ADMIN/SUPERVISOR/TI)
- `GET /operacao/equipes/{equipeId}/campanhas` - Campanhas de uma equipe
- `GET /operacao/resumo` - Totais da operação (clientes, contratos, campanhas, headcount, receita, custo e margem)
- `GET /operacao/indicadores` - Indicadores por campanha (receita rateada, custo, margem, vendas e meta)

### Clientes → Contratos → Campanhas → Equipes

A base comercial segue uma cadeia única, sem duplicar dados:

```
Cliente 1─N Contrato 1─N Campanha N─N Equipe
                               └── Vendas (campanha_id opcional)
```

- **Cliente**: empresa contratante (CNPJ único).
- **Contrato**: condição comercial do cliente, com `valorMensal` e vigência.
- **Campanha**: operação executada dentro de um contrato, com status e meta mensal.
- **EquipeCampanha**: aloca uma equipe (e, portanto, seus funcionários) a uma campanha.
- **Venda**: pode apontar para uma campanha; vendas antigas continuam válidas sem vínculo.

#### Como a margem é calculada (estimativa gerencial)

- **Receita da campanha** = `valorMensal` do contrato ÷ quantidade de campanhas do contrato.
- **Custo da campanha** = soma do custo mensal estimado dos funcionários **ATIVOS** das equipes alocadas à campanha.
- **Custo mensal por funcionário** = `salarioBase` + encargos patronais (25,80%) + FGTS (8,00%) + provisão de 13º (8,33%) + provisão de férias/1/3 (11,11%) + benefícios com `valorEmpresa` ativos na data.
- **Margem** = receita rateada − custo estimado; **margem %** = margem ÷ receita rateada.

No resumo global do Dashboard/Produtividade:

- **Receita contratada / mês** = soma do `valorMensal` de todos os contratos **ATIVOS**.
- **Receita operacional ativa** = soma da receita rateada apenas das campanhas **ATIVAS**.
- **Custo estimado / mês** = custo mensal estimado dos funcionários ativos em alocações **vigentes** de campanhas ativas.
- **Margem estimada** = receita operacional ativa − custo estimado; o percentual usa a receita operacional ativa como denominador.

> As alíquotas ficam em `operacao.custo` (`application.yml`) e podem ser sobrescritas por `OPERACAO_CUSTO_*` sem alterar código. A estimativa **não substitui a DRE contábil**: benefícios percentuais sem `valorEmpresa`, custos indiretos e particularidades fiscais ainda precisam ser conciliados com a folha. Contratos sem campanha ativa aparecem na receita contratada, mas não entram na margem operacional.

### Permissões das novas telas

| Tela / rota | Leitura | Escrita | Exclusão |
|---|---|---|---|
| `/clientes` | ADMIN, FINANCEIRO, SUPERVISOR, RH, TI | ADMIN, FINANCEIRO | ADMIN, TI |
| `/contratos` | ADMIN, FINANCEIRO, SUPERVISOR, RH, TI | ADMIN, FINANCEIRO | ADMIN, TI |
| `/operacao/campanhas` | ADMIN, FINANCEIRO, SUPERVISOR, RH, TI | ADMIN, SUPERVISOR | ADMIN, TI |
| `/operacao/equipes` (equipes) | ADMIN, FINANCEIRO, SUPERVISOR, RH, TI | ADMIN, RH | ADMIN, TI |
| `/operacao/equipes` (alocação) | ADMIN, FINANCEIRO, SUPERVISOR, RH, TI | ADMIN, SUPERVISOR | ADMIN, SUPERVISOR, TI |
| `/operacao/produtividade` | ADMIN, FINANCEIRO, SUPERVISOR, RH, TI | — | — |

> **Vendas**: o registro de uma nova venda é restrito a **ADMIN** e **SUPERVISOR**. O ranking e o resumo são somente leitura para os demais perfis autorizados. Ao vincular uma campanha, o backend exige que ela esteja **ATIVA**.

> **Telefonia**: TMA, TME, nível de serviço e aderência à escala **não são inventados**. Esses indicadores exigem integração com discador/PABX ou importação de arquivos e ainda não estão implementados; a tela de Produtividade exibe um aviso explícito sobre essa limitação.

## 🧪 Testes

### Backend

```bash
mvn test
```

A suíte atual cobre:

- **41 testes JUnit 5** (unitários + integração).
- **`FlywaySchemaIntegrationTest`**: sobe Postgres 15 via Testcontainers, aplica as migrações Flyway V1–V20 e valida todo o mapeamento JPA com `ddl-auto=validate`.
- **`OperacaoVerticalIntegrationTest`**: exercita o fluxo real via MockMvc e JWT: cliente → contrato → campanha → equipe → funcionário → alocação → venda → `/operacao/resumo` e `/operacao/indicadores`.
- Testes de rescisão, regras de comissão, JWT e cálculo de margem operacional.

Os testes de integração são **pulados automaticamente** quando não há Docker disponível. Para a verificação completa (testes + JaCoCo + PMD + Checkstyle + SpotBugs):

```bash
mvn verify
```

Para verificar a cobertura de testes:

```bash
mvn jacoco:report
```

O relatório estará disponível em: `target/site/jacoco/index.html`

### Frontend

```bash
cd frontend
npm test -- --run
npm run build
```

A suíte Vitest + React Testing Library tem **26 testes em 8 arquivos**, cobrindo Clientes, Contratos, Campanhas, Equipes, Produtividade, Comissões, formatação e componentes compartilhados.

## 📦 Estrutura do Projeto

```
gestao-rh-financeiro/
├── frontend/                    # Interface React (login, CRUD, dashboards)
├── src/
│   ├── main/
│   │   ├── java/br/com/callcenter/
│   │   │   ├── core/                    # Configurações comuns, segurança, JWT
│   │   │   ├── modulorh/                # Módulo RH (funcionários, admissão, demissão, documentos)
│   │   │   ├── modulo-financeiro/       # Módulo Financeiro (contas, folha, contracheques)
│   │   │   └── ...
│   │   └── resources/
│   │       ├── application.yml          # Configurações principais
│   │       ├── db/migration/            # Scripts Flyway
│   │       └── reports/                 # Templates JasperReports
│   └── test/                            # Testes
├── docker/                              # Scripts Docker
├── docker-compose.yml                   # Orquestração de serviços
└── pom.xml                              # Dependências Maven
```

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

## 🔒 Segurança

- Autenticação via JWT com refresh token
- Autorização baseada em roles (RBAC)
- Criptografia de dados sensíveis (Jasypt)
- Auditoria de operações críticas
- Validação de entrada em todas as APIs

## 📊 Requisitos Não-Funcionais

- **Performance**: APIs respondem em < 500ms (95% dos casos)
- **Concorrência**: Suporta até 50 usuários simultâneos por módulo
- **Disponibilidade**: 99% uptime (horário comercial)
- **Backup**: Diário com retenção de 30 dias

## 👥 Contribuindo

1. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
2. Commit suas mudanças (`git commit -m 'Adiciona nova feature'`)
3. Push para a branch (`git push origin feature/nova-feature`)
4. Abra um Pull Request

## 📝 Licença

Este projeto é proprietário e confidencial.

## 📧 Contato

Para dúvidas ou suporte, entre em contato com a equipe de desenvolvimento.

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

## 🌐 Acesso ao Sistema

### 📋 Resumo de Acesso (desenvolvimento local)

| Tipo | URL | Requisitos |
|------|-----|------------|
| 🏠 **Interface web** | http://localhost:3007 | `npm run dev` no frontend |
| ⚙️ **API** | http://localhost:8080 | `mvn spring-boot:run` + Postgres via compose |

> Acesso externo (ngrok/VPN/port forwarding) é prática opcional de laboratório e não faz parte do produto. Ver a seção "Acesso Externo" acima para a nota de segurança.

### 📱 Funcionalidades Disponíveis

- ✅ **Cadastro Completo**: 45+ campos para funcionários
- ✅ **Edição e Exclusão**: CRUD completo
- ✅ **Modal de Detalhes**: Clique no nome para visualizar
- ✅ **Navegação**: Sidebar com todos os módulos (RH, Financeiro, Ponto/Escalas, Comissões, Relatórios)
- ✅ **Responsivo**: Funciona em celulares, tablets e desktop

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
