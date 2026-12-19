# LGPD e dados sensíveis

Status atual do tratamento de dados pessoais no sistema e o que falta para conformidade.

## Inventário de dados sensíveis

| Dado | Onde fica | Observação |
| --- | --- | --- |
| CPF, RG, data de nascimento | `funcionarios` | identifica o titular |
| Dados bancários (banco, agência, conta) | `folha_pagamento` | usados para pagamento |
| PIS | entidades de RH/financeiro | vínculo trabalhista |
| Afastamentos e exames | `afastamentos`, `documentos` | podem revelar dados de saúde |
| Salário, comissões, rescisão | folha e financeiro | dado financeiro pessoal |

## O que já existe

- Acesso autenticado por JWT e RBAC (`@PreAuthorize` em 179 pontos).
- Log de auditoria (`auditoria_logs`) com usuário, IP, ação, tabela e registro.
- Auditoria de **leitura** adicionada em endpoints sensíveis de funcionários e documentos (`@Audited(acao = "READ")`).
- Erros genéricos não devolvem mais a mensagem interna ao cliente (evita vazamento em stack trace).

## Lacunas conhecidas

1. **Criptografia em repouso**: o Jasypt cobre apenas propriedades (`application.yml`), **não colunas**. CPF, dados bancários e PIS estão em texto claro no banco. A recomendação é um `AttributeConverter` AES-GCM com chave em variável de ambiente, aplicado coluna a coluna, com plano de migração (não implementado).
2. **Mascaramento nas respostas**: `FuncionarioDto` é usado para entrada e saída; mascarar o CPF no mesmo DTO impediria edições. É necessário separar DTOs de request/response antes de mascarar (não implementado).
3. **Retenção**: não há política automatizada para ex-funcionários. Sugestão: manter dados trabalhistas pelo prazo legal (até 5 anos após rescisão, conforme obrigações fiscais/trabalhistas), anonimizar os demais e revisar anualmente.
4. **Direitos do titular**: não há fluxo de exportação/eliminação de dados mediante solicitação.
5. **Consentimento/base legal**: documentar a base legal de cada tratamento (execução de contrato, obrigação legal, legítimo interesse).

## Recomendações priorizadas

1. Separar DTOs de request e response e mascarar CPF/conta nas saídas (P1).
2. Criptografar colunas sensíveis com converter + migration (P1).
3. Criar rotina de retenção/anonimização para ex-funcionários (P2).
4. Registrar acessos de leitura em todos os módulos que expõem dado sensível (P2).
5. Revisar logs para nunca imprimir CPF, conta ou payload completo (P2).
