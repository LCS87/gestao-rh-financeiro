package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaEtapa;
import br.com.callcenter.modulorecrutamento.domain.entity.EtapaCandidaturaStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record CandidaturaEtapaResponse(
        UUID id, UUID candidaturaId, String nome, Integer ordem,
        EtapaCandidaturaStatus status, String resultado, String observacoes,
        LocalDateTime dataInicio, LocalDateTime dataFim, UUID responsavelId
) {
    public static CandidaturaEtapaResponse from(CandidaturaEtapa e) {
        return new CandidaturaEtapaResponse(e.getId(), e.getCandidaturaId(), e.getNome(), e.getOrdem(),
                e.getStatus(), e.getResultado(), e.getObservacoes(), e.getDataInicio(), e.getDataFim(), e.getResponsavelId());
    }
}
