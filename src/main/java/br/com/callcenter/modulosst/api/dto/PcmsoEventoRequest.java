package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.StatusPcmsoEvento; import java.time.*; import java.util.UUID;
public record PcmsoEventoRequest(UUID funcionarioId, String tipoEvento, String titulo, LocalDate dataPrevista, LocalDate dataRealizacao, StatusPcmsoEvento status, String responsavel, String observacoes) {}
