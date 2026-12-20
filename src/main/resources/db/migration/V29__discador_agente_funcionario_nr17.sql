-- M2: mapeamento agente MIRROR-DB -> funcionario e classificação NR-17 básica para pausas
CREATE TABLE IF NOT EXISTS discador_agente_funcionario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source VARCHAR(30) NOT NULL DEFAULT 'MIRROR_DB',
    agent_id VARCHAR(80) NOT NULL,
    agent_name VARCHAR(150),
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    observacoes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_discador_agente_funcionario UNIQUE (source, agent_id)
);
CREATE INDEX IF NOT EXISTS idx_discador_agente_funcionario_func ON discador_agente_funcionario(funcionario_id);

ALTER TABLE discador_pausas ADD COLUMN IF NOT EXISTS classificacao_nr17 VARCHAR(40);
