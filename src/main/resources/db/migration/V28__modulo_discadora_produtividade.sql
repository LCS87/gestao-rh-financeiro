-- Módulo 2 (Discadora/Produtividade): espelho local de dados sincronizados do MIRROR-DB via API/adaptador.
-- NÃO lê o MySQL do RH diretamente. login_history/work_break_history dependem de contrato da API MIRROR-DB.

CREATE TABLE IF NOT EXISTS discador_sessoes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source VARCHAR(30) NOT NULL DEFAULT 'MIRROR_DB',
    external_id VARCHAR(120),
    agent_id VARCHAR(80),
    agent_name VARCHAR(150),
    funcionario_id UUID REFERENCES funcionarios(id),
    login_at TIMESTAMP,
    logout_at TIMESTAMP,
    duracao_segundos INTEGER,
    status VARCHAR(30) NOT NULL DEFAULT 'IMPORTADO',
    payload_hash VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_discador_sessoes_agent ON discador_sessoes(agent_id);
CREATE INDEX IF NOT EXISTS idx_discador_sessoes_funcionario ON discador_sessoes(funcionario_id);
CREATE INDEX IF NOT EXISTS idx_discador_sessoes_login ON discador_sessoes(login_at);
CREATE UNIQUE INDEX IF NOT EXISTS uk_discador_sessoes_source_external ON discador_sessoes(source, external_id) WHERE external_id IS NOT NULL;

CREATE TABLE IF NOT EXISTS discador_pausas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source VARCHAR(30) NOT NULL DEFAULT 'MIRROR_DB',
    external_id VARCHAR(120),
    agent_id VARCHAR(80),
    agent_name VARCHAR(150),
    funcionario_id UUID REFERENCES funcionarios(id),
    tipo_pausa VARCHAR(60),
    inicio_at TIMESTAMP,
    fim_at TIMESTAMP,
    duracao_segundos INTEGER,
    payload_hash VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_discador_pausas_agent ON discador_pausas(agent_id);
CREATE INDEX IF NOT EXISTS idx_discador_pausas_funcionario ON discador_pausas(funcionario_id);
CREATE INDEX IF NOT EXISTS idx_discador_pausas_inicio ON discador_pausas(inicio_at);
CREATE UNIQUE INDEX IF NOT EXISTS uk_discador_pausas_source_external ON discador_pausas(source, external_id) WHERE external_id IS NOT NULL;

CREATE TABLE IF NOT EXISTS discador_chamadas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source VARCHAR(30) NOT NULL DEFAULT 'MIRROR_DB',
    external_id VARCHAR(120),
    agent_id VARCHAR(80),
    agent_name VARCHAR(150),
    funcionario_id UUID REFERENCES funcionarios(id),
    telefone VARCHAR(40),
    direcao VARCHAR(20),
    status VARCHAR(40),
    inicio_at TIMESTAMP,
    fim_at TIMESTAMP,
    duracao_segundos INTEGER,
    campanha VARCHAR(120),
    qualificacao VARCHAR(80),
    payload_hash VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_discador_chamadas_agent ON discador_chamadas(agent_id);
CREATE INDEX IF NOT EXISTS idx_discador_chamadas_funcionario ON discador_chamadas(funcionario_id);
CREATE INDEX IF NOT EXISTS idx_discador_chamadas_inicio ON discador_chamadas(inicio_at);
CREATE UNIQUE INDEX IF NOT EXISTS uk_discador_chamadas_source_external ON discador_chamadas(source, external_id) WHERE external_id IS NOT NULL;
