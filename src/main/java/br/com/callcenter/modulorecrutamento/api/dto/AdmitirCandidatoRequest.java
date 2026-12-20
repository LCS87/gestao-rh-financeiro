package br.com.callcenter.modulorecrutamento.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import br.com.callcenter.modulorh.api.dto.FuncionarioDto;

public record AdmitirCandidatoRequest(
        @NotNull @Valid FuncionarioDto funcionario,
        Boolean marcarBancoTalentos
) {}
