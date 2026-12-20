package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.FeedbackDesempenho; import java.time.LocalDate; import java.util.UUID;
public record FeedbackResponse(UUID id, UUID funcionarioId, UUID avaliadorId, LocalDate dataFeedback, String tipo, String texto, String planoAcao) {
    public static FeedbackResponse from(FeedbackDesempenho f){ return new FeedbackResponse(f.getId(),f.getFuncionarioId(),f.getAvaliadorId(),f.getDataFeedback(),f.getTipo(),f.getTexto(),f.getPlanoAcao()); }
}
