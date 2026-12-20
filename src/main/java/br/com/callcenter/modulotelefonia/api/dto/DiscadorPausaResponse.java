package br.com.callcenter.modulotelefonia.api.dto;
import java.time.LocalDateTime; import java.util.UUID;
public record DiscadorPausaResponse(UUID id, String source, String externalId, String agentId, String agentName,
    UUID funcionarioId, String tipoPausa, String classificacaoNr17, LocalDateTime inicioAt, LocalDateTime fimAt, Integer duracaoSegundos) {}
