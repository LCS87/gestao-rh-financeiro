package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.CriterioMonitoria;
import java.math.BigDecimal; import java.util.UUID;
public record CriterioMonitoriaRequest(String nome, String descricao, BigDecimal peso, Boolean ativo, Integer ordem) {}
