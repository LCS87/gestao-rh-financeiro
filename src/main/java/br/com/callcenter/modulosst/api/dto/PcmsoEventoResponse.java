package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.*; import java.time.*; import java.util.UUID;
public record PcmsoEventoResponse(UUID id, UUID funcionarioId, String tipoEvento, String titulo, LocalDate dataPrevista, LocalDate dataRealizacao, StatusPcmsoEvento status, String responsavel, String observacoes) {
    public static PcmsoEventoResponse from(PcmsoEvento e){ return new PcmsoEventoResponse(e.getId(),e.getFuncionarioId(),e.getTipoEvento(),e.getTitulo(),e.getDataPrevista(),e.getDataRealizacao(),e.getStatus(),e.getResponsavel(),e.getObservacoes()); }
}
