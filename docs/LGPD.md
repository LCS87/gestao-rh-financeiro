# LGPD e dados sensíveis

Status atual do tratamento de dados pessoais no sistema e o que falta para conformidade.

## Inventário de dados sensíveis

| Dado | Onde fica | Observação |
| --- | --- | --- |
| CPF, RG, data de nascimento | `funcionarios` | identifica o titular; CPF, RG e documentos estão cifrados |
| Dados bancários (banco, agência, conta, PIX) | `funcionarios` | usados para pagamento; cifrados em repouso |
| PIS, CTPS, título de eleitor, CNH, reservista | `funcionarios` | vínculo trabalhista; PIS, título e CNH cifrados |
| Deficiência, plano de saúde, restrição alimentar | `funcionarios` | dado sensível de saúde; cifrados em repouso |
| Contato, endereço, nome de familiares | `funcionarios` | PII; removidos na anonimização por retenção |
| Afastamentos e exames | `afastamentos`, `documentos` | podem revelar dados de saúde; ainda em texto claro |
| Salário, comissões, rescisão | folha e financeiro | dado financeiro pessoal; ainda em texto claro |

## O que já existe

- Acesso autenticado por JWT e RBAC (`@PreAuthorize` em 179 pontos).
- Log de auditoria (`auditoria_logs`) com usuário, IP, ação, tabela e registro.
- Auditoria de **leitura** em endpoints sensíveis de funcionários e documentos (`@Audited(acao = "READ")`).
- Erros genéricos não devolvem a mensagem interna ao cliente (evita vazamento em stack trace).
- **Criptografia em repouso (AES-256-GCM)**: `LgpdStringCryptoConverter` cifra as colunas `cpf`, `rg`, `deficiencia`, `pis`, `titulo_eleitor`, `cnh`, `banco`, `agencia`, `conta`, `chave_pix`, `plano_saude` e `restricao_alimentar` da tabela `funcionarios` (V23). O formato é `ENCv1:<base64url(iv||ciphertext+tag)>`, com IV aleatório de 12 bytes.
- **Blind index de CPF**: `cpf_hash` (HMAC-SHA256, 64 hex, único) permite busca e unicidade sem armazenar CPF em texto claro. A constraint única antiga sobre `cpf` foi removida.
- **Chave e validação**: `app.lgpd.encryption-key` (env `LGPD_ENCRYPTION_KEY`, mínimo 32 bytes) é obrigatória em produção; `ProducaoConfigValidator` rejeita ausência, placeholder e valor de desenvolvimento.
- **Migração de legado**: `LgpdDadosSensiveisMigracao` roda no `ApplicationReadyEvent` (controlada por `app.lgpd.migracao-automatica`, default `true`), cifra valores em texto claro e preenche `cpf_hash` de forma idempotente, sem logar valores. A leitura também aceita valores legados sem prefixo durante a transição.
- **Mascaramento por perfil**: `FuncionarioResponse` é separado de `FuncionarioDto` (request). `LgpdAcessoService` devolve dados integrais apenas para `ROLE_ADMIN`/`ROLE_RH`; os demais perfis recebem CPF/RG/PIS/título/CNH, agência, conta, PIX e dados de saúde mascarados/ocultos. Sem autenticação, o padrão é mascarar.
- **Retenção/anonimização (opt-in)**: `LgpdRetencaoService` agenda diariamente (`0 30 2 * * *`, `America/Sao_Paulo`) a anonimização de ex-funcionários com `data_demissao` anterior ao prazo configurado (`app.lgpd.retencao.anos`, default 5). Remove identificação, contato, documentos, banco, saúde e terceiros, preserva datas/status/salário anonimizados e marca `anonimizado_em`. Fica desabilitado por padrão (`LGPD_RETENCAO_HABILITADA=false`) até validação jurídica.
- **Logs**: geração automática de folha passou a logar IDs em vez de nomes de funcionários. Perfis `prod`/`production` mantêm SQL/Hibernate em `WARN`.
- **Testes**: unitários de criptografia/mascaramento/retenção e integração em Postgres real cobrindo ciphertext no banco, blind index, leitura/escrita via API, mascaramento para `supervisor` e migração idempotente de legado.

## Lacunas conhecidas

1. **Escopo da criptografia**: contato, endereço, salário e tabelas de saúde/afastamentos/documentos/folha ainda não estão cifrados. O Módulo 3 (SST) exige cifragem de coluna, role restrita e auditoria de leitura específicas por CID.
2. **Retenção**: prazo de 5 anos, campos preservados e anonimização precisam de validação jurídica/contábil. A rotina está implementada, porém desabilitada por padrão; revisar também `auditoria_logs` e documentos.
3. **Direitos do titular**: não há fluxo de exportação/eliminação de dados mediante solicitação.
4. **Consentimento/base legal**: documentar a base legal de cada tratamento (execução de contrato, obrigação legal, legítimo interesse).
5. **Gestão de chaves**: não há rotação versionada de chaves, HSM/KMS nem plano de reencriptação. Trocar `LGPD_ENCRYPTION_KEY` sem migração torna os dados ilegíveis. O blind index muda junto com a chave, exigindo recálculo de `cpf_hash`.
6. **MIRROR-DB e terceiros**: definir controlador/operador, contrato, retenção e logs da discadora (Módulo 2). Logs de telefonia não substituem ponto/AFD-AFDT.

## Recomendações priorizadas

1. Validação jurídica do prazo/campos de retenção e habilitação controlada da rotina.
2. Plano de rotação/versão de chave e migração de ciphertext (`ENCv1` → `ENCv2`) antes de produção.
3. Implementar exportação/eliminação de dados do titular com trilha de auditoria.
4. Ampliar criptografia/mascaramento para saúde, afastamentos, documentos e folha, com roles específicas (SST) e agregação mínima por CID.
5. Registrar bases legais e RIPD/DPIA para dados de saúde e telefonia.
