package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.MonitoriaQualidade; import java.math.BigDecimal; import java.time.*; import java.util.UUID;
public record MonitoriaResponse(UUID id, UUID funcionarioId, UUID avaliadorId, LocalDate dataAvaliacao, String canal, String protocolo, BigDecimal nota, String criterioJson, String feedback, String observacoes) {
    public static MonitoriaResponse from(MonitoriaQualidade m){ return new MonitoriaResponse(m.getId(),m.getFuncionarioId(),m.getAvaliadorId(),m.getDataAvaliacao(),m.getCanal(),m.getProtocolo(),m.getNota(),m.getCriterioJson(),m.getFeedback(),m.getObservacoes()); }
}
