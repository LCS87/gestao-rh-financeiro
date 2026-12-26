CREATE TABLE IF NOT EXISTS sst_anexos (
    id UUID PRIMARY KEY,
    referencia_tipo VARCHAR(20) NOT NULL,
    referencia_id UUID NOT NULL,
    funcionario_id UUID,
    nome_arquivo VARCHAR(255) NOT NULL,
    caminho_arquivo VARCHAR(500) NOT NULL,
    tipo_mime VARCHAR(120),
    tamanho_bytes BIGINT,
    uploaded_by UUID,
    observacoes TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_sst_anexos_referencia ON sst_anexos(referencia_tipo, referencia_id);
CREATE INDEX IF NOT EXISTS idx_sst_anexos_funcionario ON sst_anexos(funcionario_id);
