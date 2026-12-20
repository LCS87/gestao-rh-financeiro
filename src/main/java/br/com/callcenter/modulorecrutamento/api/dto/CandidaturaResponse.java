package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.Candidatura;
import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CandidaturaResponse(
        UUID id, UUID vagaId, UUID candidatoId, String candidatoNome, String vagaTitulo,
        CandidaturaStatus status, String etapaAtual, String origem, BigDecimal notaGeral,
        String observacoes, LocalDate dataInscricao, LocalDateTime dataUltimaMovimentacao,
        UUID funcionarioId, UUID admissaoId
) {
    public static CandidaturaResponse from(Candidatura c, String candidatoNome, String vagaTitulo) {
        return new CandidaturaResponse(c.getId(), c.getVagaId(), c.getCandidatoId(), candidatoNome, vagaTitulo,
                c.getStatus(), c.getEtapaAtual(), c.getOrigem(), c.getNotaGeral(), c.getObservacoes(),
                c.getDataInscricao(), c.getDataUltimaMovimentacao(), c.getFuncionarioId(), c.getAdmissaoId());
    }
}
