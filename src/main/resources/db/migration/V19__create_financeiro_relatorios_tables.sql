-- Migration V19: tabelas financeiras e de relatórios que existiam apenas
-- via Hibernate ddl-auto=update. Necessária para instalações novas via Flyway
-- e para o teste de integração com schema validado.

CREATE TABLE IF NOT EXISTS contas_pagar (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    descricao VARCHAR(255) NOT NULL,
    fornecedor VARCHAR(255) NOT NULL,
    valor_total NUMERIC(19, 2) NOT NULL,
    valor_pago NUMERIC(19, 2),
    data_vencimento DATE NOT NULL,
    data_pagamento DATE,
    status VARCHAR(50) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    observacoes VARCHAR(500),
    numero_documento VARCHAR(255),
    created_at DATE,
    updated_at DATE
);

CREATE INDEX IF NOT EXISTS idx_contas_pagar_vencimento ON contas_pagar(data_vencimento);
CREATE INDEX IF NOT EXISTS idx_contas_pagar_status ON contas_pagar(status);
CREATE INDEX IF NOT EXISTS idx_contas_pagar_categoria ON contas_pagar(categoria);
CREATE INDEX IF NOT EXISTS idx_contas_pagar_fornecedor ON contas_pagar(fornecedor);

CREATE TABLE IF NOT EXISTS contas_receber (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    descricao VARCHAR(255) NOT NULL,
    cliente VARCHAR(255) NOT NULL,
    valor_total NUMERIC(19, 2) NOT NULL,
    valor_recebido NUMERIC(19, 2),
    data_vencimento DATE NOT NULL,
    data_recebimento DATE,
    status VARCHAR(50) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    observacoes VARCHAR(500),
    numero_documento VARCHAR(255),
    created_at DATE,
    updated_at DATE
);

CREATE INDEX IF NOT EXISTS idx_contas_receber_vencimento ON contas_receber(data_vencimento);
CREATE INDEX IF NOT EXISTS idx_contas_receber_status ON contas_receber(status);
CREATE INDEX IF NOT EXISTS idx_contas_receber_categoria ON contas_receber(categoria);
CREATE INDEX IF NOT EXISTS idx_contas_receber_cliente ON contas_receber(cliente);

CREATE TABLE IF NOT EXISTS dre_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    periodo VARCHAR(7) NOT NULL,
    receita_vendas DOUBLE PRECISION,
    outras_receitas DOUBLE PRECISION,
    receita_total DOUBLE PRECISION,
    custo_vendas DOUBLE PRECISION,
    lucro_bruto DOUBLE PRECISION,
    despesas_administrativas DOUBLE PRECISION,
    despesas_comerciais DOUBLE PRECISION,
    despesas_financeiras DOUBLE PRECISION,
    outras_despesas DOUBLE PRECISION,
    despesas_total DOUBLE PRECISION,
    lucro_operacional DOUBLE PRECISION,
    resultado_financeiro DOUBLE PRECISION,
    lucro_antes_imposto DOUBLE PRECISION,
    impostos DOUBLE PRECISION,
    lucro_liquido DOUBLE PRECISION,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_dre_records_periodo ON dre_records(periodo);

CREATE TABLE IF NOT EXISTS fluxo_caixa_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    periodo VARCHAR(7) NOT NULL,
    data DATE NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    descricao TEXT,
    valor DOUBLE PRECISION NOT NULL,
    saldo_acumulado DOUBLE PRECISION,
    conta_bancaria VARCHAR(100),
    created_at DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE INDEX IF NOT EXISTS idx_fluxo_caixa_records_periodo ON fluxo_caixa_records(periodo);
CREATE INDEX IF NOT EXISTS idx_fluxo_caixa_records_data ON fluxo_caixa_records(data);

-- Percentuais de PDI/avaliação foram criados como NUMERIC no V15, mas o
-- mapeamento JPA usa Double (float(53)). Alinha o schema ao mapeamento.
ALTER TABLE metas_pdi
    ALTER COLUMN percentual_conclusao TYPE DOUBLE PRECISION
    USING percentual_conclusao::double precision;

ALTER TABLE planos_desenvolvimento_individual
    ALTER COLUMN percentual_conclusao TYPE DOUBLE PRECISION
    USING percentual_conclusao::double precision;

COMMENT ON TABLE contas_pagar IS 'Contas a pagar do módulo financeiro';
COMMENT ON TABLE contas_receber IS 'Contas a receber do módulo financeiro';
COMMENT ON TABLE dre_records IS 'Demonstrativo de resultado do exercício por período';
COMMENT ON TABLE fluxo_caixa_records IS 'Lançamentos de fluxo de caixa por período';
