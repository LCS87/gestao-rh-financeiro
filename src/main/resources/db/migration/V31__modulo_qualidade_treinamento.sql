-- Módulo 4 (Qualidade/Treinamento/Desempenho): monitorias, feedback, PDI, treinamentos, certificações, scorecard.
-- Fórmula de bônus de qualidade deve ser validada com negócio (campo/configuração base).

CREATE TABLE IF NOT EXISTS qa_monitorias (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    avaliador_id UUID REFERENCES funcionarios(id),
    data_avaliacao DATE NOT NULL,
    canal VARCHAR(30),
    protocolo VARCHAR(80),
    nota NUMERIC(5,2) NOT NULL,
    criterio_json TEXT,
    feedback TEXT,
    observacoes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_qa_monitorias_funcionario ON qa_monitorias(funcionario_id);
CREATE INDEX IF NOT EXISTS idx_qa_monitorias_data ON qa_monitorias(data_avaliacao);

CREATE TABLE IF NOT EXISTS qa_feedbacks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    avaliador_id UUID REFERENCES funcionarios(id),
    data_feedback DATE NOT NULL,
    tipo VARCHAR(30) NOT NULL DEFAULT 'FEEDBACK',
    texto TEXT NOT NULL,
    plano_acao TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_qa_feedbacks_funcionario ON qa_feedbacks(funcionario_id);

CREATE TABLE IF NOT EXISTS qa_pdis (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    responsavel_id UUID REFERENCES funcionarios(id),
    objetivo TEXT NOT NULL,
    acao TEXT,
    data_inicio DATE NOT NULL,
    data_fim_prevista DATE,
    data_conclusao DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'ABERTO',
    resultado TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_qa_pdis_funcionario ON qa_pdis(funcionario_id);

CREATE TABLE IF NOT EXISTS qa_treinamentos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    titulo VARCHAR(150) NOT NULL,
    descricao TEXT,
    instrutor VARCHAR(150),
    data_inicio DATE,
    data_fim DATE,
    carga_horaria INTEGER,
    status VARCHAR(30) NOT NULL DEFAULT 'PLANEJADO',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS qa_treinamento_participantes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    treinamento_id UUID NOT NULL REFERENCES qa_treinamentos(id) ON DELETE CASCADE,
    funcionario_id UUID NOT NULL REFERENCES funcionarios(id),
    status VARCHAR(30) NOT NULL DEFAULT 'INSCRITO',
    nota NUMERIC(5,2),
    certificado_emitido BOOLEAN NOT NULL DEFAULT FALSE,
    certificado_codigo VARCHAR(80),
    data_conclusao DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_treinamento_funcionario UNIQUE (treinamento_id, funcionario_id)
);
CREATE INDEX IF NOT EXISTS idx_qa_treinamento_part_func ON qa_treinamento_participantes(funcionario_id);
