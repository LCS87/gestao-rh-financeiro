package br.com.callcenter.modulooperacao.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record EquipeCampanhaResponse(
        UUID id,
        UUID campanhaId,
        String campanhaNome,
        UUID equipeId,
        String equipeNome,
        UUID supervisorId,
        String supervisorNome,
        LocalDate dataInicio,
        LocalDate dataFim
) {
}
