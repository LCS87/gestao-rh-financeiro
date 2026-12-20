package br.com.callcenter.modulotelefonia.api.dto;
import java.time.LocalDate;
import java.util.UUID;
public record Nr17ResumoResponse(
        UUID funcionarioId,
        String agentId,
        LocalDate dia,
        long qtdPausasDescanso,
        long minutosPausaDescanso,
        long qtdPausasOutras,
        long minutosPausaOutras,
        String observacao
) {}
