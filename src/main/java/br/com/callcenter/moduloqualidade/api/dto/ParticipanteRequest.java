package br.com.callcenter.moduloqualidade.api.dto;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
public record ParticipanteRequest(UUID funcionarioId, String status, BigDecimal nota, Boolean certificadoEmitido, String certificadoCodigo, LocalDate dataConclusao) {}
