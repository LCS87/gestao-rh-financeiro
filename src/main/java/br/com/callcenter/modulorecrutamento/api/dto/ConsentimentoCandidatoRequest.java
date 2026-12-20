package br.com.callcenter.modulorecrutamento.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConsentimentoCandidatoRequest(
        @NotNull Boolean consentimentoLgpd,
        @Size(max = 60) String origem,
        @Size(max = 60) String versao
) {}
