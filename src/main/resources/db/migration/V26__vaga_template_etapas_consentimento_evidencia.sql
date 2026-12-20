-- M1 ATS: template de etapas por vaga e evidencia de consentimento LGPD
ALTER TABLE vagas ADD COLUMN IF NOT EXISTS etapas_template TEXT;
ALTER TABLE candidatos ADD COLUMN IF NOT EXISTS consentimento_evidencia_url VARCHAR(500);
ALTER TABLE candidatos ADD COLUMN IF NOT EXISTS consentimento_evidencia_nome VARCHAR(255);
