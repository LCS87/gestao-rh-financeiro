package br.com.callcenter.modulotelefonia.api.dto;
import java.time.LocalDate; import java.time.LocalDateTime; import java.util.UUID;
public record ConciliacaoPontoDiscadorResponse(
    UUID funcionarioId, String agentId, LocalDate data,
    LocalDateTime primeiroLoginDiscador, LocalDateTime ultimoLogoutDiscador,
    String horaEntradaPonto, String horaSaidaPonto,
    long minutosPausaDiscador, long totalChamadas, String observacao
) {}
