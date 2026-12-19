package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.modulofinanceiro.domain.entity.TipoParametroFolha;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Snapshot imutável dos parâmetros legais vigentes em uma competência.
 */
public record TabelaFolha(
        TipoParametroFolha tipo,
        LocalDate vigenciaInicio,
        LocalDate vigenciaFim,
        List<Faixa> faixas,
        Map<String, BigDecimal> valores) {

    public record Faixa(
            BigDecimal limiteInferior,
            BigDecimal limiteSuperior,
            BigDecimal aliquota,
            BigDecimal deducao) {
    }

    public BigDecimal valor(String nome) {
        return valores.getOrDefault(nome, BigDecimal.ZERO);
    }
}
