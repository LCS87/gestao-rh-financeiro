# Seguranca e requisitos nao-funcionais

> Extraido do README em 19/12/2026.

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

