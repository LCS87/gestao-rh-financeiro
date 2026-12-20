-- M1 ATS: versionamento/metadados de anexos do candidato (curriculo/evidencia LGPD)
CREATE TABLE IF NOT EXISTS candidato_documentos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    candidato_id UUID NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    tipo VARCHAR(40) NOT NULL,
    nome_arquivo VARCHAR(255) NOT NULL,
    caminho_arquivo VARCHAR(500) NOT NULL,
    tipo_mime VARCHAR(120),
    tamanho_bytes BIGINT,
    sha256 VARCHAR(64),
    versao INTEGER NOT NULL DEFAULT 1,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_candidato_documentos_candidato ON candidato_documentos(candidato_id);
CREATE INDEX IF NOT EXISTS idx_candidato_documentos_tipo ON candidato_documentos(candidato_id, tipo, ativo);
