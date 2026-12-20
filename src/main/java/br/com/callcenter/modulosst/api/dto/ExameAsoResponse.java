package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.*; import java.time.*; import java.util.UUID;
public record ExameAsoResponse(UUID id, UUID funcionarioId, TipoExameAso tipoExame, LocalDate dataExame, LocalDate dataVencimento,
    ResultadoAso resultado, String medicoNome, String crm, String clinica, String observacoes, String restricoes) {
    public static ExameAsoResponse from(ExameAso e){ return new ExameAsoResponse(e.getId(),e.getFuncionarioId(),e.getTipoExame(),e.getDataExame(),e.getDataVencimento(),e.getResultado(),e.getMedicoNome(),e.getCrm(),e.getClinica(),e.getObservacoes(),e.getRestricoes()); }
}
