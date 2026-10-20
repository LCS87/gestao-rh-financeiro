-- Migration V18: Clientes, Contratos, Campanhas e alocação de equipes
-- Data: 20/10/2026
-- Objetivo: criar a base comercial da operação (cliente -> contrato -> campanha)
-- e vincular vendas a campanhas sem quebrar os registros existentes.

-- ── Clientes contratantes ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS clientes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    razao_social VARCHAR(200) NOT NULL,
    nome_fantasia VARCHAR(200),
    cnpj VARCHAR(18) NOT NULL,
    email VARCHAR(200),
    telefone VARCHAR(30),
    contato_responsavel VARCHAR(150),
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    observacoes VARCHAR(1000),
    created_at DATE NOT NULL DEFAULT CURRENT_DATE,
    updated_at DATE NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT uk_clientes_cnpj UNIQUE (cnpj),
    CONSTRAINT chk_clientes_status CHECK (status IN ('ATIVO', 'INATIVO', 'PROSPECTO'))
);

CREATE INDEX IF NOT EXISTS idx_clientes_status ON clientes(status);
CREATE INDEX IF NOT EXISTS idx_clientes_razao_social ON clientes(razao_social);

-- ── Contratos comerciais ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS contratos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cliente_id UUID NOT NULL,
    numero VARCHAR(50) NOT NULL,
    descricao VARCHAR(500),
    modelo_cobranca VARCHAR(30) NOT NULL DEFAULT 'POSICAO',
    valor_mensal DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    sla VARCHAR(200),
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    created_at DATE NOT NULL DEFAULT CURRENT_DATE,
    updated_at DATE NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT uk_contratos_numero UNIQUE (numero),
    CONSTRAINT fk_contratos_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes(id) ON DELETE RESTRICT,
    CONSTRAINT chk_contratos_modelo CHECK (modelo_cobranca IN ('POSICAO', 'HORA', 'ATENDIMENTO', 'VENDA', 'MISTO')),
    CONSTRAINT chk_contratos_status CHECK (status IN ('ATIVO', 'SUSPENSO', 'ENCERRADO'))
);

CREATE INDEX IF NOT EXISTS idx_contratos_cliente ON contratos(cliente_id);
CREATE INDEX IF NOT EXISTS idx_contratos_status ON contratos(status);

-- ── Campanhas operacionais ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS campanhas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    contrato_id UUID NOT NULL,
    nome VARCHAR(150) NOT NULL,
    descricao VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PLANEJADA',
    data_inicio DATE,
    data_fim DATE,
    meta_vendas_mensal DECIMAL(15, 2),
    created_at DATE NOT NULL DEFAULT CURRENT_DATE,
    updated_at DATE NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT fk_campanhas_contrato FOREIGN KEY (contrato_id)
        REFERENCES contratos(id) ON DELETE RESTRICT,
    CONSTRAINT chk_campanhas_status CHECK (status IN ('PLANEJADA', 'ATIVA', 'PAUSADA', 'ENCERRADA'))
);

CREATE INDEX IF NOT EXISTS idx_campanhas_contrato ON campanhas(contrato_id);
CREATE INDEX IF NOT EXISTS idx_campanhas_status ON campanhas(status);

-- ── Alocação de equipes em campanhas ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS equipe_campanha (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campanha_id UUID NOT NULL,
    equipe_id UUID NOT NULL,
    data_inicio DATE NOT NULL DEFAULT CURRENT_DATE,
    data_fim DATE,
    created_at DATE NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT uk_equipe_campanha UNIQUE (campanha_id, equipe_id),
    CONSTRAINT fk_equipe_campanha_campanha FOREIGN KEY (campanha_id)
        REFERENCES campanhas(id) ON DELETE CASCADE,
    CONSTRAINT fk_equipe_campanha_equipe FOREIGN KEY (equipe_id)
        REFERENCES equipes(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_equipe_campanha_campanha ON equipe_campanha(campanha_id);
CREATE INDEX IF NOT EXISTS idx_equipe_campanha_equipe ON equipe_campanha(equipe_id);

-- ── Vínculo opcional de vendas com campanhas ─────────────────────────────
ALTER TABLE vendas ADD COLUMN IF NOT EXISTS campanha_id UUID;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'fk_vendas_campanha'
    ) THEN
        ALTER TABLE vendas
            ADD CONSTRAINT fk_vendas_campanha FOREIGN KEY (campanha_id)
            REFERENCES campanhas(id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_vendas_campanha ON vendas(campanha_id);

COMMENT ON TABLE clientes IS 'Clientes contratantes da operação (empresas que compram o serviço)';
COMMENT ON TABLE contratos IS 'Contratos comerciais firmados com os clientes contratantes';
COMMENT ON TABLE campanhas IS 'Campanhas/operações executadas dentro de um contrato';
COMMENT ON TABLE equipe_campanha IS 'Alocação de equipes operacionais em campanhas';
COMMENT ON COLUMN vendas.campanha_id IS 'Campanha à qual a venda pertence (opcional para vendas legadas)';
