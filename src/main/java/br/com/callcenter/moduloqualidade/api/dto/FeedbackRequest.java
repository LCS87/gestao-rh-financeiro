package br.com.callcenter.moduloqualidade.api.dto;
import java.time.LocalDate; import java.util.UUID;
public record FeedbackRequest(UUID funcionarioId, UUID avaliadorId, LocalDate dataFeedback, String tipo, String texto, String planoAcao) {}
