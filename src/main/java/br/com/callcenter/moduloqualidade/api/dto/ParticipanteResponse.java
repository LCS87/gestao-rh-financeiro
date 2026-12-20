package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.TreinamentoParticipante; import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
public record ParticipanteResponse(UUID id, UUID treinamentoId, UUID funcionarioId, String status, BigDecimal nota, Boolean certificadoEmitido, String certificadoCodigo, LocalDate dataConclusao) {
    public static ParticipanteResponse from(TreinamentoParticipante p){ return new ParticipanteResponse(p.getId(),p.getTreinamentoId(),p.getFuncionarioId(),p.getStatus(),p.getNota(),p.getCertificadoEmitido(),p.getCertificadoCodigo(),p.getDataConclusao()); }
}
