package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.EtapaCandidaturaStatus;
import java.util.UUID;

public record EtapaUpdateRequest(
        String nome,
        Integer ordem,
        EtapaCandidaturaStatus status,
        String resultado,
        String observacoes,
        UUID responsavelId
) {}
