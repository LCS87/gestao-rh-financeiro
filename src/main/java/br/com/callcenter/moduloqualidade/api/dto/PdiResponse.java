package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.*; import java.time.LocalDate; import java.util.UUID;
public record PdiResponse(UUID id, UUID funcionarioId, UUID responsavelId, String objetivo, String acao, LocalDate dataInicio, LocalDate dataFimPrevista, LocalDate dataConclusao, StatusPdi status, String resultado) {
    public static PdiResponse from(Pdi p){ return new PdiResponse(p.getId(),p.getFuncionarioId(),p.getResponsavelId(),p.getObjetivo(),p.getAcao(),p.getDataInicio(),p.getDataFimPrevista(),p.getDataConclusao(),p.getStatus(),p.getResultado()); }
}
