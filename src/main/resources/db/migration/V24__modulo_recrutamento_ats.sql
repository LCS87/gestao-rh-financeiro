-- Modulo 1 (ATS/Recrutamento): vagas, candidatos, candidaturas, pipeline e entrevistas.
-- Dados pessoais de candidatos seguem LGPD (consentimento, retenção/anonimização).

CREATE TABLE IF NOT EXISTS vagas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    titulo VARCHAR(150) NOT NULL,
    departamento_id UUID REFERENCES departamentos(id),
    cargo_id UUID REFERENCES cargos(id),
    descricao TEXT,
    requisitos TEXT,
    quantidade_vagas INTEGER NOT NULL DEFAULT 1,
    tipo_contrato VARCHAR(30),
    modalidade VARCHAR(30),
    localidade VARCHAR(120),
    salario_minimo NUMERIC(10,2),
    salario_maximo NUMERIC(10,2),
    status VARCHAR(30) NOT NULL DEFAULT 'ABERTA',
    data_abertura DATE NOT NULL DEFAULT CURRENT_DATE,
    data_fechamento DATE,
    responsavel_id UUID REFERENCES funcionarios(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_vagas_status ON vagas(status);
CREATE INDEX IF NOT EXISTS idx_vagas_departamento ON vagas(departamento_id);

CREATE TABLE IF NOT EXISTS candidatos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(255) NOT NULL,
    cpf TEXT,
    cpf_hash VARCHAR(64),
    email VARCHAR(255),
    telefone VARCHAR(20),
    cidade VARCHAR(100),
    estado VARCHAR(2),
    linkedin_url VARCHAR(500),
    curriculo_url VARCHAR(500),
    fonte VARCHAR(60),
    observacoes TEXT,
    banco_talentos BOOLEAN NOT NULL DEFAULT FALSE,
    consentimento_lgpd BOOLEAN NOT NULL DEFAULT FALSE,
    consentimento_em TIMESTAMP,
    anonimizado_em DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_candidatos_cpf_hash ON candidatos(cpf_hash);
CREATE INDEX IF NOT EXISTS idx_candidatos_nome ON candidatos(nome);
CREATE INDEX IF NOT EXISTS idx_candidatos_banco_talentos ON candidatos(banco_talentos);

CREATE TABLE IF NOT EXISTS candidaturas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vaga_id UUID NOT NULL REFERENCES vagas(id),
    candidato_id UUID NOT NULL REFERENCES candidatos(id),
    status VARCHAR(40) NOT NULL DEFAULT 'TRIAGEM',
    etapa_atual VARCHAR(60) NOT NULL DEFAULT 'TRIAGEM',
    origem VARCHAR(60),
    nota_geral NUMERIC(5,2),
    observacoes TEXT,
    data_inscricao DATE NOT NULL DEFAULT CURRENT_DATE,
    data_ultima_movimentacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    funcionario_id UUID REFERENCES funcionarios(id),
    admissao_id UUID REFERENCES admissoes(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_candidatura_vaga_candidato UNIQUE (vaga_id, candidato_id)
);

CREATE INDEX IF NOT EXISTS idx_candidaturas_vaga ON candidaturas(vaga_id);
CREATE INDEX IF NOT EXISTS idx_candidaturas_status ON candidaturas(status);
CREATE INDEX IF NOT EXISTS idx_candidaturas_candidato ON candidaturas(candidato_id);

CREATE TABLE IF NOT EXISTS candidatura_etapas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidatura_id UUID NOT NULL REFERENCES candidaturas(id) ON DELETE CASCADE,
    nome VARCHAR(60) NOT NULL,
    ordem INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    resultado VARCHAR(30),
    observacoes TEXT,
    data_inicio TIMESTAMP,
    data_fim TIMESTAMP,
    responsavel_id UUID REFERENCES funcionarios(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_candidatura_etapas_candidatura ON candidatura_etapas(candidatura_id);

CREATE TABLE IF NOT EXISTS entrevistas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidatura_id UUID NOT NULL REFERENCES candidaturas(id) ON DELETE CASCADE,
    etapa_id UUID REFERENCES candidatura_etapas(id) ON DELETE SET NULL,
    data_hora TIMESTAMP NOT NULL,
    tipo VARCHAR(30) NOT NULL DEFAULT 'ONLINE',
    local VARCHAR(255),
    entrevistador_id UUID REFERENCES funcionarios(id),
    status VARCHAR(30) NOT NULL DEFAULT 'AGENDADA',
    feedback TEXT,
    nota NUMERIC(5,2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_entrevistas_candidatura ON entrevistas(candidatura_id);
CREATE INDEX IF NOT EXISTS idx_entrevistas_data_hora ON entrevistas(data_hora);
