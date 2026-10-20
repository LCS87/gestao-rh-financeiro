package br.com.callcenter.modulooperacao.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Indicadores de rentabilidade de uma campanha.
 *
 * A receita é rateada entre as campanhas do mesmo contrato e o custo é estimado
 * pela soma do salário base dos funcionários ativos alocados nas equipes da
 * campanha. Não inclui encargos, benefícios ou provisões.
 */
public record IndicadorCampanhaResponse(
        UUID campanhaId,
        String campanhaNome,
        String campanhaStatus,
        UUID contratoId,
        String contratoNumero,
        String clienteNome,
        long equipesAlocadas,
        long headcount,
        BigDecimal receitaMensalRateada,
        BigDecimal custoMensalEstimado,
        BigDecimal margemEstimada,
        BigDecimal margemPercentual,
        BigDecimal vendasMes,
        BigDecimal vendasTotal,
        BigDecimal metaVendasMensal,
        BigDecimal atingimentoMetaPercentual,
        String observacao
) {
}
