package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaStatus;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CandidaturaRequest(
        @NotNull UUID vagaId,
        @NotNull UUID candidatoId,
        String origem,
        String observacoes
) {}

