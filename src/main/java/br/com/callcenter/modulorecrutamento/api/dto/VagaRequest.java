package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.VagaStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record VagaRequest(
        @NotBlank @Size(max = 150) String titulo,
        UUID departamentoId,
        UUID cargoId,
        String descricao,
        String requisitos,
        @NotNull Integer quantidadeVagas,
        @Size(max = 30) String tipoContrato,
        @Size(max = 30) String modalidade,
        @Size(max = 120) String localidade,
        BigDecimal salarioMinimo,
        BigDecimal salarioMaximo,
        VagaStatus status,
        LocalDate dataAbertura,
        LocalDate dataFechamento,
        UUID responsavelId,
        String etapasTemplate
) {}
