package br.com.callcenter.modulorecrutamento.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CandidatoRequest(
        @NotBlank @Size(max = 255) String nome,
        @Size(max = 20) String cpf,
        @Size(max = 255) String email,
        @Size(max = 20) String telefone,
        @Size(max = 100) String cidade,
        @Size(max = 2) String estado,
        @Size(max = 500) String linkedinUrl,
        @Size(max = 500) String curriculoUrl,
        @Size(max = 60) String fonte,
        String observacoes,
        Boolean bancoTalentos,
        Boolean consentimentoLgpd,
        @Size(max = 60) String consentimentoOrigem,
        @Size(max = 60) String consentimentoVersao
) {}
