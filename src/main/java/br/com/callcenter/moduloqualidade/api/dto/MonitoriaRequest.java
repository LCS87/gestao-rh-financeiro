package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.MonitoriaQualidade; import java.math.BigDecimal; import java.time.*; import java.util.UUID;
public record MonitoriaRequest(UUID funcionarioId, UUID avaliadorId, LocalDate dataAvaliacao, String canal, String protocolo, BigDecimal nota, String criterioJson, String feedback, String observacoes) {}
