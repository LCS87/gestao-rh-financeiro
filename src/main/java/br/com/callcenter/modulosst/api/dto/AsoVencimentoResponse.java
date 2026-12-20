package br.com.callcenter.modulosst.api.dto;
import java.time.LocalDate; import java.util.UUID;
public record AsoVencimentoResponse(UUID funcionarioId, UUID asoId, LocalDate dataVencimento, String tipoExame, String resultado) {}
