-- Parametrizacao legal da folha: competencias 2025 e 2026.
-- Fontes:
--   INSS 2025: Portaria Interministerial MPS/MF n. 6/2025 (faixas 1.518,00 / 2.793,88 / 4.190,83 / 8.157,41).
--   INSS 2026: Portaria Interministerial MPS/MF n. 13/2026 (faixas 1.621,00 / 2.902,84 / 4.354,27 / 8.475,55).
--   IRRF 2025 jan-abr: tabela vigente ate abril/2025 (Lei 14.848/2024).
--   IRRF 2025 mai-dez: tabela a partir de maio/2025 (Lei 14.848/2024; Receita Federal).
--   IRRF 2026: tabela mensal + reducao da Lei 15.270/2025 (Receita Federal, Tabelas 2026).

-- A coluna de valor precisa suportar o fator de reducao com 6 casas decimais (0.133145).
ALTER TABLE parametro_folha_valor ALTER COLUMN valor TYPE NUMERIC(20,6);

-- ============================================================================
-- INSS 2025
-- ============================================================================
INSERT INTO parametro_folha (tipo, vigencia_inicio, vigencia_fim)
VALUES ('INSS', DATE '2025-01-01', DATE '2025-12-31');

INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 0.00, 1518.00, 0.0750, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 1518.00, 2793.88, 0.0900, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2793.88, 4190.83, 0.1200, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 4190.83, 8157.41, 0.1400, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2025-01-01';

INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'SALARIO_MINIMO', 1518.00 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2025-01-01';

-- ============================================================================
-- INSS 2026
-- ============================================================================
INSERT INTO parametro_folha (tipo, vigencia_inicio, vigencia_fim)
VALUES ('INSS', DATE '2026-01-01', DATE '2026-12-31');

INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 0.00, 1621.00, 0.0750, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 1621.00, 2902.84, 0.0900, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2902.84, 4354.27, 0.1200, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 4354.27, 8475.55, 0.1400, 0 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2026-01-01';

INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'SALARIO_MINIMO', 1621.00 FROM parametro_folha WHERE tipo = 'INSS' AND vigencia_inicio = DATE '2026-01-01';

-- ============================================================================
-- IRRF 2025 (janeiro a abril) - mesma tabela de 2024
-- ============================================================================
INSERT INTO parametro_folha (tipo, vigencia_inicio, vigencia_fim)
VALUES ('IRRF', DATE '2025-01-01', DATE '2025-04-30');

INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 0.00, 2259.20, 0.0000, 0 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2259.20, 2826.65, 0.0750, 169.44 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2826.65, 3751.05, 0.1500, 381.44 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 3751.05, 4664.68, 0.2250, 662.77 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 4664.68, NULL, 0.2750, 896.00 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-01-01';

INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DEDUCAO_DEPENDENTE', 189.59 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-01-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DESCONTO_SIMPLIFICADO', 564.80 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-01-01';

-- ============================================================================
-- IRRF 2025 (maio a dezembro) - nova tabela a partir de maio/2025
-- ============================================================================
INSERT INTO parametro_folha (tipo, vigencia_inicio, vigencia_fim)
VALUES ('IRRF', DATE '2025-05-01', DATE '2025-12-31');

INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 0.00, 2428.80, 0.0000, 0 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-05-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2428.80, 2826.65, 0.0750, 182.16 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-05-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2826.65, 3751.05, 0.1500, 394.16 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-05-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 3751.05, 4664.68, 0.2250, 675.49 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-05-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 4664.68, NULL, 0.2750, 908.73 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-05-01';

INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DEDUCAO_DEPENDENTE', 189.59 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-05-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DESCONTO_SIMPLIFICADO', 607.20 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2025-05-01';

-- ============================================================================
-- IRRF 2026 - tabela mensal + reducao da Lei 15.270/2025
-- ============================================================================
INSERT INTO parametro_folha (tipo, vigencia_inicio, vigencia_fim)
VALUES ('IRRF', DATE '2026-01-01', DATE '2026-12-31');

INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 0.00, 2428.80, 0.0000, 0 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2428.80, 2826.65, 0.0750, 182.16 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 2826.65, 3751.05, 0.1500, 394.16 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 3751.05, 4664.68, 0.2250, 675.49 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_faixa (parametro_id, limite_inferior, limite_superior, aliquota, deducao)
SELECT id, 4664.68, NULL, 0.2750, 908.73 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';

INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DEDUCAO_DEPENDENTE', 189.59 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DESCONTO_SIMPLIFICADO', 607.20 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'REDUCAO_LIMITE_ISENCAO', 5000.00 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'REDUCAO_LIMITE_PARCIAL', 7350.00 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'REDUCAO_VALOR_MAXIMO', 312.89 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'REDUCAO_VALOR_FIXO', 978.62 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'REDUCAO_FATOR', 0.133145 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2026-01-01';

-- ============================================================================
-- Desconto simplificado mensal tambem vigente em 2024 (parametro retroativo
-- usado apenas no calculo, sem alterar valores historicos ja persistidos).
-- ============================================================================
INSERT INTO parametro_folha_valor (parametro_id, nome, valor)
SELECT id, 'DESCONTO_SIMPLIFICADO', 564.80 FROM parametro_folha WHERE tipo = 'IRRF' AND vigencia_inicio = DATE '2024-01-01';
