-- LGPD: colunas sensiveis passam a armazenar ciphertext AES-GCM (TEXT),
-- CPF ganha blind index HMAC para busca/unicidade e ex-funcionarios ganham
-- marca de anonimizacao. A migracao dos valores legados em texto claro e
-- feita de forma idempotente por LgpdDadosSensiveisMigracao na inicializacao.

ALTER TABLE funcionarios
    ADD COLUMN IF NOT EXISTS cpf_hash VARCHAR(64),
    ADD COLUMN IF NOT EXISTS anonimizado_em DATE;

ALTER TABLE funcionarios ALTER COLUMN data_nascimento DROP NOT NULL;

ALTER TABLE funcionarios
    ALTER COLUMN cpf TYPE TEXT,
    ALTER COLUMN rg TYPE TEXT,
    ALTER COLUMN deficiencia TYPE TEXT,
    ALTER COLUMN pis TYPE TEXT,
    ALTER COLUMN titulo_eleitor TYPE TEXT,
    ALTER COLUMN cnh TYPE TEXT,
    ALTER COLUMN banco TYPE TEXT,
    ALTER COLUMN agencia TYPE TEXT,
    ALTER COLUMN conta TYPE TEXT,
    ALTER COLUMN chave_pix TYPE TEXT,
    ALTER COLUMN plano_saude TYPE TEXT,
    ALTER COLUMN restricao_alimentar TYPE TEXT;

-- A unicidade do CPF deixa de ser sobre o ciphertext (IV aleatorio) e passa
-- a ser garantida pelo blind index deterministico.
ALTER TABLE funcionarios DROP CONSTRAINT IF EXISTS funcionarios_cpf_key;
CREATE UNIQUE INDEX IF NOT EXISTS uk_funcionarios_cpf_hash ON funcionarios (cpf_hash);
