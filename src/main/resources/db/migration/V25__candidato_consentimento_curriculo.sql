-- M1 ATS: trilha de consentimento LGPD e metadados de curriculo
ALTER TABLE candidatos ADD COLUMN IF NOT EXISTS consentimento_origem VARCHAR(60);
ALTER TABLE candidatos ADD COLUMN IF NOT EXISTS consentimento_versao VARCHAR(60);
ALTER TABLE candidatos ADD COLUMN IF NOT EXISTS curriculo_nome VARCHAR(255);
