package br.com.callcenter.modulosst.api.dto;
import java.time.*; import java.util.UUID;
public record AtestadoRequest(UUID funcionarioId, LocalDate dataInicio, LocalDate dataFim, Integer diasAfastamento,
    String cidCodigo, String cidDescricao, String tipoAfastamento, String medicoNome, String crm, String observacoes) {}
