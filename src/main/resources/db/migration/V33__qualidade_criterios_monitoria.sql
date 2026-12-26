CREATE TABLE IF NOT EXISTS qualidade_criterios_monitoria (
    id UUID PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    descricao VARCHAR(500),
    peso NUMERIC(5,2) NOT NULL DEFAULT 1,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    ordem INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_qualidade_criterios_ativo ON qualidade_criterios_monitoria(ativo, ordem);
