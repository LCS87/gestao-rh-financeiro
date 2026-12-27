package br.com.callcenter.moduloqualidade.api.dto;
import java.math.BigDecimal; import java.util.UUID;
public record ScorecardQualidadeResponse(UUID funcionarioId, long totalMonitorias, BigDecimal mediaNota, long totalFeedbacks, long pdisAbertos, long treinamentosConcluidos, BigDecimal bonusQualidadeSugerido, String observacaoFormula, long criteriosAtivos) {}
