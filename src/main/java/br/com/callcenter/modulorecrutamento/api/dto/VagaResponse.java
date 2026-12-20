package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.Vaga;
import br.com.callcenter.modulorecrutamento.domain.entity.VagaStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record VagaResponse(
        UUID id, String titulo, UUID departamentoId, UUID cargoId, String descricao, String requisitos,
        Integer quantidadeVagas, String tipoContrato, String modalidade, String localidade,
        BigDecimal salarioMinimo, BigDecimal salarioMaximo, VagaStatus status,
        LocalDate dataAbertura, LocalDate dataFechamento, UUID responsavelId, String etapasTemplate
) {
    public static VagaResponse from(Vaga v) {
        return new VagaResponse(v.getId(), v.getTitulo(), v.getDepartamentoId(), v.getCargoId(), v.getDescricao(),
                v.getRequisitos(), v.getQuantidadeVagas(), v.getTipoContrato(), v.getModalidade(), v.getLocalidade(),
                v.getSalarioMinimo(), v.getSalarioMaximo(), v.getStatus(), v.getDataAbertura(), v.getDataFechamento(),
                v.getResponsavelId(), v.getEtapasTemplate());
    }
}
