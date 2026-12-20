package br.com.callcenter.modulorecrutamento.api.dto;

import java.util.Map;
import java.util.UUID;

public record IndicadoresRecrutamentoResponse(
        long totalVagasAbertas,
        long totalCandidatos,
        long totalCandidaturas,
        long totalBancoTalentos,
        Map<String, Long> candidaturasPorStatus
) {}
