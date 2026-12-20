package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.AtestadoMedico; import java.time.*; import java.util.UUID;
public record AtestadoResponse(UUID id, UUID funcionarioId, LocalDate dataInicio, LocalDate dataFim, Integer diasAfastamento,
    String cidCodigo, String cidDescricao, String tipoAfastamento, String medicoNome, String crm, String observacoes) {
    public static AtestadoResponse from(AtestadoMedico a){ return new AtestadoResponse(a.getId(),a.getFuncionarioId(),a.getDataInicio(),a.getDataFim(),a.getDiasAfastamento(),a.getCidCodigo(),a.getCidDescricao(),a.getTipoAfastamento(),a.getMedicoNome(),a.getCrm(),a.getObservacoes()); }
}
