package br.com.callcenter.modulotelefonia.api.dto;
import java.time.LocalDateTime; import java.util.UUID;
public record DiscadorSessaoResponse(UUID id, String source, String externalId, String agentId, String agentName,
    UUID funcionarioId, LocalDateTime loginAt, LocalDateTime logoutAt, Integer duracaoSegundos, String status) {}
