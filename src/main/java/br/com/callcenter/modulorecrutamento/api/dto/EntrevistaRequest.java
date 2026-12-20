package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.TipoEntrevista;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record EntrevistaRequest(
        @NotNull UUID candidaturaId,
        UUID etapaId,
        @NotNull LocalDateTime dataHora,
        TipoEntrevista tipo,
        String local,
        UUID entrevistadorId,
        String feedback
) {}
