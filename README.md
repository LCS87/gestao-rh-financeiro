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

3. **Configure as variáveis de ambiente** (obrigatório para o Compose)

Copie `.env.example` para `.env` (arquivo ignorado pelo Git) e substitua os placeholders. O `docker-compose.yml` exige as variáveis abaixo; em produção o backend também falha no startup se alguma estiver ausente ou com valor padrão:

```env
DB_USERNAME=postgres
DB_PASSWORD=SUBSTITUA_POR_SENHA_FORTE_DO_BANCO
REDIS_HOST=localhost
REDIS_PORT=6379
JWT_SECRET=SUBSTITUA_POR_SEGREDO_ALEATORIO_COM_MINIMO_32_BYTES
JASYPT_PASSWORD=SUBSTITUA_POR_SENHA_FORTE_DO_JASYPT
LGPD_ENCRYPTION_KEY=SUBSTITUA_POR_CHAVE_ALEATORIA_COM_MINIMO_32_BYTES
SEED_DEFAULT_PASSWORD=SUBSTITUA_POR_SENHA_FORTE_DO_SEED
CORS_ALLOWED_ORIGINS=http://localhost:3007
SPRING_PROFILES_ACTIVE=dev
```

> Em `dev`, o profile base mantém fallbacks inseguros apenas para desenvolvimento local (`admin123`, chave de exemplo do Jasypt/LGPD). Em `prod`/`production`, `ProducaoConfigValidator` recusa fallbacks, placeholders não resolvidos, JWT/LGPD com menos de 32 bytes e segredos padrão.

4. **Execute as migrações do banco**

As migrações são executadas automaticamente via Flyway na inicialização, de **V1 até a V23** (a numeração tem buracos: V10 e V11 nunca existiram; são 21 migrations ao todo). Incluem parâmetros legais de folha 2025/2026 (V20/V21), cadastro completo de funcionário (V22) e criptografia LGPD com blind index de CPF (V23).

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

- **Usuário**: `admin` / **Senha**: em desenvolvimento, `admin123` (default do profile `dev`); em produção, definida em `SEED_DEFAULT_PASSWORD` (obrigatória).
- O `DataInitializer` cria usuários ADMIN, TI, RH, FINANCEIRO, SUPERVISOR e VISUALIZADOR e os departamentos padrão na primeira execução (em produção, use migração/IDP com senhas fortes).

## Documentacao

- [API e endpoints](docs/API.md)
- [Arquitetura](docs/ARQUITETURA.md)
- [Roadmap e fases](docs/ROADMAP.md)
- [Seguranca e requisitos](docs/SEGURANCA.md)
- [Status, recursos e pendencias](docs/STATUS.md)
- [LGPD e dados sensiveis](docs/LGPD.md)

## ⚠️ Pendências em aberto

Estado em 19/12/2026. Detalhes e histórico em [docs/STATUS.md](docs/STATUS.md).

### Segurança e dados
- **Rotacionar** `JWT_SECRET`, `JASYPT_PASSWORD`, `DB_PASSWORD` e `LGPD_ENCRYPTION_KEY`: o histórico foi reescrito, mas segredos já expostos devem ser considerados comprometidos.
- **Refs de PR antigos** (20) ainda podem manter commits do histórico anterior acessíveis no GitHub; solicitar purge ao suporte do GitHub.
- **LGPD**: fundação entregue (AES-256-GCM em colunas sensíveis de funcionário com blind index de CPF, mascaramento por perfil, auditoria de leitura, migração automática de legado e rotina de anonimização opt-in). Pendentes: revisão jurídica do prazo/campos de retenção, rotação de chaves, exportação/eliminação a pedido do titular e ampliação para saúde/afastamentos/documentos.
- **Retenção/anonimização** de ex-funcionários e candidatos existe, mas está desabilitada por padrão (`LGPD_RETENCAO_HABILITADA=false`, `LGPD_RETENCAO_CANDIDATOS_HABILITADA=false`) até validação jurídica.

### Plataforma e qualidade
- **Spring Boot 4**: hoje na 3.5.5, última linha 3.x (fora do suporte OSS).
- **Cobertura de testes**: 28,41% linhas e 4,28% branches (gate JaCoCo em 28%/4%, meta 70%), priorizando `modulofinanceiro` e `modulo_comissoes`.
- **16 `catch (Exception)`** a revisar (destaque: `VendaService` tem catch vazio; `FolhaPagamentoService` captura exceção em fluxo transacional).
- **Análise estática**: zerar violações de PMD/SpotBugs/Checkstyle e então ligar `fail-on-violation`.
- **Módulos de expansão**: Módulo 1 (ATS/recrutamento) com fundação backend entregue (vagas, candidatos, candidaturas/kanban, entrevistas, indicadores, CSV, aprovação/admissão, filtros por busca, paginação (`/paginado`), template de etapas por vaga, gestão de etapas por candidatura, upload de currículo, trilha de consentimento LGPD com evidência, versionamento de anexos do candidato (hash/metadados) e retenção LGPD). Pendentes M1: UI frontend ATS, armazenamento externo (S3/compatível) e regras jurídicas avançadas de consentimento/termo.
- **Módulo 2 (discadora/produtividade) — fundação iniciada**: V28/V29 + entidades locais (`discador_sessoes/pausas/chamadas`), mapeamento agente→funcionário, classificação NR-17 básica de pausas, conciliação discador×ponto, adapter `MirrorDbClient` (HTTP, por API), endpoints `/telefonia/*` (consulta local, registro manual, sync, indicadores, vínculo de agente, conciliação). **Bloqueio de contrato**: a API do MIRROR-DB ainda não expõe `login_history`/`work_break_history` (o sync retorna erro explícito de contrato pendente até exposição). Integração por API/adaptador, sem leitura direta do DB.
- **Módulo 3 (SST) — fundação iniciada**: V30 + ASO/exames, atestados, CAT e PCMSO (`/sst/*`, RBAC `ADMIN/RH/SST`), validação de ASO vigente/vencido, calendário/vencimentos e absenteísmo agregado por CID (sem expor indivíduo). Dados clínicos sensíveis criptografados em coluna (LGPD). **eSocial fora desta frente.**
- **Módulo 4 (qualidade/treinamento/desempenho) — fundação iniciada**: V31 + monitorias, feedbacks, PDI, treinamentos/certificações e scorecard (`/qualidade/*`). Bônus de qualidade é **sugestão por faixa**; fórmula final depende de validação do negócio.

### Operação e produto
- **Portaria 671 (AFD/AFDT)**: `AfdService` existe; faltam testes de aceitação se o ponto for usado para fins legais.
- **Telefonia** (TMA/TME/aderência), pausas NR-17, WebSocket e gamificação.
- **eSocial** permanece projeto separado.
- **Backup**: script em `scripts/backup-db.ps1`; falta agendamento e teste de restauração periódico.

## 🧪 Testes

### Backend

```bash
mvn test
```

A suíte atual cobre:

- **79 testes JUnit 5** (unitários + integração).
- **`FlywaySchemaIntegrationTest`**: sobe Postgres 15 via Testcontainers, aplica as migrações Flyway V1–V23 e valida todo o mapeamento JPA com `ddl-auto=validate`.
- **`ParametroFolhaIntegrationTest`** e **`FuncionarioCadastroIntegrationTest`**: validam em Postgres real as tabelas legais de INSS/IRRF 2025/2026, o cadastro completo de funcionário, a criptografia LGPD em repouso, o mascaramento por perfil e a migração de dados legados.
- **`OperacaoVerticalIntegrationTest`**: exercita o fluxo real via MockMvc e JWT: cliente → contrato → campanha → equipe → funcionário → alocação → venda → `/operacao/resumo` e `/operacao/indicadores`.
- **`ArquiteturaModularTest`**: regras ArchUnit (núcleo sem dependência de módulos, controllers sem repositórios diretos, módulos sem JDBC/MySQL direto, `modulorh` isolado e RabbitMQ proibido).
- Testes de rescisão, regras de comissão, JWT, cálculo de margem operacional, LGPD (criptografia, mascaramento, retenção) e configuração segura de produção.

Os testes de integração são **pulados automaticamente** quando não há Docker disponível. Para a verificação completa (testes + JaCoCo + PMD + Checkstyle + SpotBugs):

```bash
mvn verify
```

O `verify` executa os testes, o gate do JaCoCo (28% linhas / 4% branches) e os relatórios de PMD, Checkstyle e SpotBugs.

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

## 👥 Contribuindo

1. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
2. Commit suas mudanças (`git commit -m 'Adiciona nova feature'`)
3. Push para a branch (`git push origin feature/nova-feature`)
4. Abra um Pull Request

## 📝 Licença

Este projeto é proprietário e confidencial.

## 📧 Contato

Para dúvidas ou suporte, entre em contato com a equipe de desenvolvimento.








