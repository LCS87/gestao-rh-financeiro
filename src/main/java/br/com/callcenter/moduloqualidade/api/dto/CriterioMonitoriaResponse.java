package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.CriterioMonitoria;
import java.math.BigDecimal; import java.util.UUID;
public record CriterioMonitoriaResponse(UUID id, String nome, String descricao, BigDecimal peso, Boolean ativo, Integer ordem) {
    public static CriterioMonitoriaResponse from(CriterioMonitoria c) {
        return new CriterioMonitoriaResponse(c.getId(), c.getNome(), c.getDescricao(), c.getPeso(), c.getAtivo(), c.getOrdem());
    }
}
