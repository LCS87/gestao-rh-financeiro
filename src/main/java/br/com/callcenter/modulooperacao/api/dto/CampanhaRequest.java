package br.com.callcenter.modulooperacao.api.dto;

import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CampanhaRequest(
        @NotNull(message = "Contrato é obrigatório")
        UUID contratoId,

        @NotBlank(message = "Nome da campanha é obrigatório")
        @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
        String nome,

        @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
        String descricao,

        Campanha.StatusCampanha status,

        LocalDate dataInicio,

        LocalDate dataFim,

        @DecimalMin(value = "0.00", message = "Meta de vendas não pode ser negativa")
        BigDecimal metaVendasMensal
) {
}
