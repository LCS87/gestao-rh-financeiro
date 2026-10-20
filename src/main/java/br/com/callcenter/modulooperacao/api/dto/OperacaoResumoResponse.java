package br.com.callcenter.modulooperacao.api.dto;

import java.math.BigDecimal;

public record OperacaoResumoResponse(
        long clientesAtivos,
        long contratosAtivos,
        long campanhasAtivas,
        long equipesAlocadas,
        long headcountAlocado,
        BigDecimal receitaContratadaMes,
        BigDecimal receitaOperacionalMes,
        BigDecimal custoEstimadoMes,
        BigDecimal margemEstimada,
        BigDecimal margemPercentual,
        BigDecimal vendasMes,
        long campanhasSemMeta
) {
}
