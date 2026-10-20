package br.com.callcenter.moduloclientes.api.dto;

import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContratoRequest(
        @NotNull(message = "Cliente é obrigatório")
        UUID clienteId,

        @NotBlank(message = "Número do contrato é obrigatório")
        @Size(max = 50, message = "Número do contrato deve ter no máximo 50 caracteres")
        String numero,

        @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
        String descricao,

        Contrato.ModeloCobranca modeloCobranca,

        @NotNull(message = "Valor mensal é obrigatório")
        @DecimalMin(value = "0.00", message = "Valor mensal não pode ser negativo")
        BigDecimal valorMensal,

        @NotNull(message = "Data de início é obrigatória")
        LocalDate dataInicio,

        LocalDate dataFim,

        @Size(max = 200, message = "SLA deve ter no máximo 200 caracteres")
        String sla,

        Contrato.StatusContrato status
) {
}
