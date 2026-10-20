package br.com.callcenter.moduloclientes.api.dto;

import br.com.callcenter.moduloclientes.domain.entity.Contrato;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContratoResponse(
        UUID id,
        UUID clienteId,
        String clienteNome,
        String numero,
        String descricao,
        Contrato.ModeloCobranca modeloCobranca,
        BigDecimal valorMensal,
        LocalDate dataInicio,
        LocalDate dataFim,
        String sla,
        Contrato.StatusContrato status
) {
    public static ContratoResponse from(Contrato contrato, String clienteNome) {
        return new ContratoResponse(
                contrato.getId(),
                contrato.getClienteId(),
                clienteNome,
                contrato.getNumero(),
                contrato.getDescricao(),
                contrato.getModeloCobranca(),
                contrato.getValorMensal(),
                contrato.getDataInicio(),
                contrato.getDataFim(),
                contrato.getSla(),
                contrato.getStatus()
        );
    }
}
