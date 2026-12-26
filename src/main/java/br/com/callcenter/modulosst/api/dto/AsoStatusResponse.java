package br.com.callcenter.modulosst.api.dto;
import java.time.LocalDate; import java.util.UUID;
public record AsoStatusResponse(UUID funcionarioId, boolean possuiAso, boolean vigente, boolean inapto, boolean vencido, LocalDate dataVencimento, String resultado, String mensagem) {}
