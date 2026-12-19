-- Parametrização legal da folha com vigência (substitui alíquotas hardcoded).

CREATE TABLE parametro_folha (
    id              BIGSERIAL PRIMARY KEY,
    tipo            VARCHAR(20) NOT NULL,
    vigencia_inicio DATE        NOT NULL,
    vigencia_fim    DATE,
    CONSTRAINT ck_parametro_folha_tipo CHECK (tipo IN ('INSS', 'IRRF')),
    CONSTRAINT uk_parametro_folha_tipo_inicio UNIQUE (tipo, vigencia_inicio),
    CONSTRAINT ck_parametro_folha_vigencia CHECK (vigencia_fim IS NULL OR vigencia_fim >= vigencia_inicio)
);

CREATE TABLE parametro_folha_faixa (
    id               BIGSERIAL PRIMARY KEY,
    parametro_id     BIGINT        NOT NULL,
    limite_inferior  NUMERIC(14,2) NOT NULL,
    limite_superior  NUMERIC(14,2),
    aliquota         NUMERIC(7,4)  NOT NULL,
    deducao          NUMERIC(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_faixa_parametro FOREIGN KEY (parametro_id) REFERENCES parametro_folha (id) ON DELETE CASCADE,
    CONSTRAINT ck_faixa_limites CHECK (limite_superior IS NULL OR limite_superior > limite_inferior),
    CONSTRAINT ck_faixa_aliquota CHECK (aliquota >= 0 AND aliquota <= 1)
);

CREATE INDEX idx_faixa_parametro ON parametro_folha_faixa (parametro_id);

CREATE TABLE parametro_folha_valor (
    id           BIGSERIAL PRIMARY KEY,
    parametro_id BIGINT        NOT NULL,
    nome         VARCHAR(40)   NOT NULL,
    valor        NUMERIC(14,2) NOT NULL,
    CONSTRAINT fk_valor_parametro FOREIGN KEY (parametro_id) REFERENCES parametro_folha (id) ON DELETE CASCADE,
    CONSTRAINT uk_parametro_folha_valor UNIQUE (parametro_id, nome)
);

-- Valores de referência 2024 (os mesmos que estavam hardcoded em CalculoFolhaService).
-- Devem ser mantidos por um administrador a cada mudança legal.
INSERT INTO parametro_folha (tipo, vigencia_inicio, vigencia_fim)
VALUES ('INSS', DATE '2024-01-01', DATE '2024-12-31');

INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 0.00, 1412.00, 0.0750, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2024-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 1412.00, 2666.68, 0.0900, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2024-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2666.68, 4000.03, 0.1200, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2024-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 4000.03, 7786.02, 0.1400, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2024-01-01';

INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'SALARIO_MINIMO', 1412.00 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2024-01-01';

INSERT INTO parametro_folha (tipo, vigencia_inicio, vigencia_fim)
VALUES ('IRRF', DATE '2024-01-01', DATE '2024-12-31');

INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 0.00, 2259.20, 0.0000, 0 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2024-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2259.20, 2826.65, 0.0750, 169.44 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2024-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2826.65, 3751.05, 0.1500, 381.44 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2024-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 3751.05, 4664.68, 0.2250, 662.77 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2024-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 4664.68, NULL, 0.2750, 896.00 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2024-01-01';

INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DEDUCAO_DEPENDENTE', 189.59 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2024-01-01';
