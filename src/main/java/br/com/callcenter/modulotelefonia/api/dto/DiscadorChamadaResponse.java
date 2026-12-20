package br.com.callcenter.modulotelefonia.api.dto;
import java.time.LocalDateTime; import java.util.UUID;
public record DiscadorChamadaResponse(UUID id, String source, String externalId, String agentId, String agentName,
    UUID funcionarioId, String telefone, String direcao, String status, LocalDateTime inicioAt, LocalDateTime fimAt,
    Integer duracaoSegundos, String campanha, String qualificacao) {}
