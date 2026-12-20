package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaStatus;

public record MoverCandidaturaRequest(
        CandidaturaStatus status,
        String etapaAtual,
        String observacoes
) {}
