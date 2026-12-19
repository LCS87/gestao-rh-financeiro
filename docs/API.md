# API

> Extraido do README em 19/12/2026.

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

