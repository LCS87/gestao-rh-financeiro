package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.Entrevista;
import br.com.callcenter.modulorecrutamento.domain.entity.StatusEntrevista;
import br.com.callcenter.modulorecrutamento.domain.entity.TipoEntrevista;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record EntrevistaResponse(
        UUID id, UUID candidaturaId, UUID etapaId, LocalDateTime dataHora,
        TipoEntrevista tipo, String local, UUID entrevistadorId,
        StatusEntrevista status, String feedback, BigDecimal nota
) {
    public static EntrevistaResponse from(Entrevista e) {
        return new EntrevistaResponse(e.getId(), e.getCandidaturaId(), e.getEtapaId(), e.getDataHora(),
                e.getTipo(), e.getLocal(), e.getEntrevistadorId(), e.getStatus(), e.getFeedback(), e.getNota());
    }
}
