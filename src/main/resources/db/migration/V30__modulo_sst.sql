-- Módulo 3 (SST): exames/ASO, atestados, CAT, PCMSO. Dados clínicos sensíveis (LGPD).
-- Sem eSocial nesta frente.

CREATE TABLE IF NOT EXISTS sst_exames_aso (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    tipo_exame VARCHAR(40) NOT NULL, -- ADMISSIONAL, PERIODICO, DEMISSIONAL, RETORNO, MUDANCA_FUNCAO
    data_exame DATE NOT NULL,
    data_vencimento DATE,
    resultado VARCHAR(30) NOT NULL DEFAULT 'APTO', -- APTO, INAPTO, APTO_COM_RESTRICAO
    medico_nome VARCHAR(150),
    crm VARCHAR(30),
    clinica VARCHAR(150),
    observacoes TEXT,
    restricoes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sst_aso_funcionario ON sst_exames_aso(funcionario_id);
CREATE INDEX IF NOT EXISTS idx_sst_aso_vencimento ON sst_exames_aso(data_vencimento);

CREATE TABLE IF NOT EXISTS sst_atestados (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    data_inicio DATE NOT NULL,
    data_fim DATE NOT NULL,
    dias_afastamento INTEGER,
    cid_codigo TEXT,
    cid_descricao TEXT,
    tipo_afastamento VARCHAR(40),
    medico_nome VARCHAR(150),
    crm VARCHAR(30),
    observacoes TEXT,
    documento_nome VARCHAR(255),
    documento_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sst_atestados_funcionario ON sst_atestados(funcionario_id);
CREATE INDEX IF NOT EXISTS idx_sst_atestados_data ON sst_atestados(data_inicio);

CREATE TABLE IF NOT EXISTS sst_cat (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    data_acidente TIMESTAMP NOT NULL,
    tipo VARCHAR(40) NOT NULL, -- TIPICA, TRAJETO, DOENCA_OCUPACIONAL
    houve_afastamento BOOLEAN NOT NULL DEFAULT FALSE,
    local_acidente VARCHAR(255),
    descricao TEXT,
    parte_corpo_atingida VARCHAR(150),
    cid_codigo TEXT,
    cid_descricao TEXT,
    numero_cat VARCHAR(60),
    observacoes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sst_cat_funcionario ON sst_cat(funcionario_id);
CREATE INDEX IF NOT EXISTS idx_sst_cat_data ON sst_cat(data_acidente);

CREATE TABLE IF NOT EXISTS sst_pcmso_eventos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    funcionario_id UUID REFERENCES funcionarios(id),
    tipo_evento VARCHAR(60) NOT NULL, -- EXAME, TREINAMENTO, CAMPANHA, OUTRO
    titulo VARCHAR(150) NOT NULL,
    data_prevista DATE NOT NULL,
    data_realizacao DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE', -- PENDENTE, REALIZADO, CANCELADO, ATRASADO
    responsavel VARCHAR(150),
    observacoes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_sst_pcmso_data ON sst_pcmso_eventos(data_prevista);
CREATE INDEX IF NOT EXISTS idx_sst_pcmso_funcionario ON sst_pcmso_eventos(funcionario_id);
