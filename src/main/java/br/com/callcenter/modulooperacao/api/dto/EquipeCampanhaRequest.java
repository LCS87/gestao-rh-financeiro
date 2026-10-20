package br.com.callcenter.modulooperacao.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record EquipeCampanhaRequest(
        @NotNull(message = "Campanha é obrigatória")
        UUID campanhaId,

        @NotNull(message = "Equipe é obrigatória")
        UUID equipeId,

        @NotNull(message = "Data de início é obrigatória")
        LocalDate dataInicio,

        LocalDate dataFim
) {
}
