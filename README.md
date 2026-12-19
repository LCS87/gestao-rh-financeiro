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
- **Rotacionar** `JWT_SECRET`, `JASYPT_PASSWORD` e `DB_PASSWORD`: o histórico foi reescrito, mas segredos já expostos devem ser considerados comprometidos.
- **Refs de PR antigos** (20) ainda podem manter commits do histórico anterior acessíveis no GitHub; solicitar purge ao suporte do GitHub.
- **Criptografia de colunas** sensíveis (CPF, dados bancários, PIS) e **mascaramento** nas respostas (exige separar DTOs de request/response).
- **Retenção/anonimização** dos dados de ex-funcionários.

### Plataforma e qualidade
- **Spring Boot 4**: hoje na 3.5.5, última linha 3.x (fora do suporte OSS).
- **Cobertura de testes**: ~21% (gate JaCoCo em 20%, meta 70%), priorizando `modulofinanceiro` e `modulo_comissoes`.
- **16 `catch (Exception)`** a revisar (destaque: `VendaService` tem catch vazio; `FolhaPagamentoService` captura exceção em fluxo transacional).
- **Análise estática**: zerar violações de PMD/SpotBugs/Checkstyle e então ligar `fail-on-violation`.

### Operação e produto
- **Portaria 671 (AFD/AFDT)**: `AfdService` existe; faltam testes de aceitação se o ponto for usado para fins legais.
- **Telefonia** (TMA/TME/aderência), pausas NR-17, WebSocket e gamificação.
- **Backup**: script em `scripts/backup-db.ps1`; falta agendamento e teste de restauração periódico.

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

