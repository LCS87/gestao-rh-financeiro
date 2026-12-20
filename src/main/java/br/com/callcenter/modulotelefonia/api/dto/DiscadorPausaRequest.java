package br.com.callcenter.modulotelefonia.api.dto;
import java.time.LocalDateTime; import java.util.UUID;
public record DiscadorPausaRequest(String externalId, String agentId, String agentName, UUID funcionarioId,
    String tipoPausa, LocalDateTime inicioAt, LocalDateTime fimAt, Integer duracaoSegundos) {}
