# Sistema de Gestão de RH e Financeiro para Call Center

Sistema integrado de gestão de Recursos Humanos e Financeiro desenvolvido para empresas de call center com alta rotatividade, operando em ambiente on-premise.

## 📋 Visão Geral

### Capturas da aplicação

| Login | ATS - Vagas |
|---|---|
| ![Login](docs/screenshot-login.png) | ![ATS Vagas](docs/screenshot-ats-vagas.png) |

| ATS - Candidatos | ATS - Candidaturas/Kanban |
|---|---|
| ![ATS Candidatos](docs/screenshot-ats-candidatos.png) | ![ATS Kanban](docs/screenshot-ats-kanban.png) |

| ATS - Entrevistas |
|---|
| ![ATS Entrevistas](docs/screenshot-ats-entrevistas.png) |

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
- **Spring Boot 3.5.5**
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

## Status atual (resumo 2026-12-26)

Resumo executivo:
- **Feito (base):** Fase 0 (hardening de config/segredos, Flyway+validate, LGPD base, gates) e fundações backend M1-M4 entregues e no main.
- **Feito (sequência 1-7):** correções operacionais seguras; qualidade estática com fail-on-violation (PMD/Checkstyle/SpotBugs + ruleset); ampliação de testes (JaCoCo 91,69% linhas / 71,81% branches, gate 90,5%/70,5%); M2 produtividade/NR-17 com endpoints de resumo/conciliação; M3 anexos ASO/atestado + bloqueio opt-in por ASO vencido; M4 bônus configurável por parâmetros + critérios de monitoria; UI frontend ATS (MVP) em /recrutamento.
- **Falta:** manter cobertura acima de 90% linhas, aprofundar UI/fluxos M1-M4, e resolver pendências externas/decisões (item 8).

### O que falta (prioridade prática)
1. **Cobertura de testes (meta 80–90% superada)**: hoje 91,69% linhas / 71,81% branches (gate 90,5%/70,5%). Manter patamar e, se necessário, cobrir lacunas remanescentes (ContrachequeService, AdmissaoService, AvaliacaoDesempenhoService) e testes de integração/controllers.
2. **M1 (ATS) UI/fluxo**: MVP entregue (vagas/candidatos/kanban). Faltam entrevistas, aprovação/admissão na UI, consentimento LGPD, export CSV, paginação server-side e regras jurídicas avançadas.
3. **M2 (discadora/produtividade)**: sync real bloqueado por contrato MIRROR-DB (login_history/work_break_history). Integração deve seguir por API/adapter (sem leitura direta de DB).
4. **M3 (SST)**: fundação + anexos + bloqueio opt-in entregues. Faltam validação operacional da regra de bloqueio ASO, matriz final de acesso (mínimo necessário), fluxo eSocial permanece fora.
5. **M4 (qualidade)**: fórmula de bônus configurável entregue (defaults preservados), mas política final depende de validação do negócio; falta aprofundar critérios/scorecard e relatórios.
6. **Frontend/Operação**: ampliar testes FE (26 testes atuais), formulários admissão/demissão/holerite, e backlog (WebSocket, AFD/AFDT Portaria 671, escalas avançadas, gamificação).

### Pendências externas / decisões (item 8)
Detalhes acionáveis em [docs/STATUS.md](docs/STATUS.md#item-8---externos--decisões-acionável).

- **E1/E2 Segurança**: rotacionar segredos reais (JWT_SECRET, JASYPT_PASSWORD, DB_PASSWORD, LGPD_ENCRYPTION_KEY) e solicitar purge de refs históricos no GitHub. Não commitar .env.
- **E3 LGPD (jurídico/DPO)**: validar retenção/anonimização (prazo/campos/base legal/direitos do titular) antes de habilitar LGPD_RETENCAO_HABILITADA.
- **E4 Contábil**: homologar IRRF simplificado/redução (V21/2024-2026) com cenários reais.
- **E5 MIRROR-DB (produto/integrações)**: definir contrato/prazo/campos para login/pausa; mantém bloqueio explícito no sync.
- **E6 Comercial/Financeiro**: definir fonte/regra final de comissão.
- **E7 RH/Jurídico trabalhista**: validar regras/limiares NR-17.
- **E8 RH/SST**: decidir ativação do bloqueio ASO vencido (SST_BLOQUEAR_ASO_VENCIDO, default alse).
- **E9 RH/SST/DPO**: confirmar matriz de acesso a dados clínicos/anexos/CID.
- **E10 RH/Operação**: validar fórmula final do bônus M4 (QUALIDADE_BONUS_FAIXA*).
- **E11 RH/Jurídico**: decidir uso legal do ponto e requisitos de aceite Portaria 671 (AFD/AFDT).
## Testes

### Backend

`ash
mvn test
`

Estado atual (2026-12-26):
- mvn test / mvn verify passando no main.
- **Cobertura JaCoCo:** 91,69% linhas (6002/6546) / 71,81% branches (1582/2203), gate atual 90,5%/70,5% (meta 80–90% linhas superada; gerados Lombok excluídos via `lombok.config`).
- **Qualidade estática no erify:** PMD, Checkstyle e SpotBugs ativos com fail-on-violation; PMD usa config/pmd/ruleset.xml (exclusões deprecadas/ruidosas documentadas).

A suíte cobre (visão geral):
- Testes unitários de serviços (RH, financeiro/comissões, folha, ponto/escala/férias/afastamento, recrutamento, telefonia, SST, qualidade).
- Testes de integração com Testcontainers/Postgres real (Flyway + ddl-auto=validate, fluxos verticais, cadastro/LGPD, parâmetros de folha, módulos M1-M4).
- **ArquiteturaModularTest** (ArchUnit): isolamento modular, controllers sem repositório direto, sem JDBC/MySQL direto, RabbitMQ proibido.

Os testes de integração são pulados automaticamente quando não há Docker disponível. Para verificação completa:

`ash
mvn verify
`

Relatório de cobertura:

`ash
mvn jacoco:report
# target/site/jacoco/index.html
`

### Frontend

`ash
cd frontend
npm test -- --run
npm run build
`

- **26 testes** (Vitest + React Testing Library) cobrindo Clientes, Contratos, Campanhas, Equipes, Produtividade, Comissões, formatação e componentes compartilhados.
- Build de produção validado (
pm run build). MVP ATS disponível em /recrutamento.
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








