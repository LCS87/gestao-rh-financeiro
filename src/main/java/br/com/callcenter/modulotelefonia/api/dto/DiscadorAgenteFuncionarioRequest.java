package br.com.callcenter.modulotelefonia.api.dto;
import java.util.UUID;
public record DiscadorAgenteFuncionarioRequest(String source, String agentId, String agentName, UUID funcionarioId, Boolean ativo, String observacoes) {}
