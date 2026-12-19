package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.domain.entity.TipoParametroFolha;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalculoFolhaServiceTest {

    private static final LocalDate COMPETENCIA = LocalDate.of(2024, 5, 31);

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private ParametroFolhaService parametroFolhaService;

    @InjectMocks
    private CalculoFolhaService service;

    @ParameterizedTest(name = "INSS sobre {0} = {1}")
    @CsvSource({
            "1412.00, 105.90",
            "3000.00, 258.82",
            "4000.03, 378.82",
            "7786.02, 908.86",
            "10000.00, 908.86"
    })
    void deveCalcularInssProgressivoComTeto(String salario, String esperado) {
        when(parametroFolhaService.buscarVigente(TipoParametroFolha.INSS, COMPETENCIA)).thenReturn(tabelaInss());

        FolhaPagamento folha = folha(salario, null);
        service.calcularINSS(folha);

        assertThat(folha.getInss()).isEqualByComparingTo(new BigDecimal(esperado));
    }

    @ParameterizedTest(name = "IRRF base {0} (INSS {1}, {2} dependentes) = {3}")
    @CsvSource({
            "2000.00, 0.00, 0, 0.00",
            "3000.00, 258.82, 0, 36.15",
            "3000.00, 258.82, 2, 7.71",
            "5000.00, 518.82, 0, 345.50",
            "10000.00, 908.86, 0, 1604.06"
    })
    void deveCalcularIrrfPorFaixaComDeducoes(String salario, String inss, int dependentes, String esperado) {
        when(parametroFolhaService.buscarVigente(TipoParametroFolha.IRRF, COMPETENCIA)).thenReturn(tabelaIrrf());

        FolhaPagamento folha = folha(salario, inss);
        service.calcularIRRF(folha, dependentes);

        assertThat(folha.getIrrf()).isEqualByComparingTo(new BigDecimal(esperado));
    }

    @Test
    void deveCalcularFgtsSobreSalarioEAdicionais() {
        FolhaPagamento folha = folha("2000.00", null);
        folha.setHorasExtras(new BigDecimal("100.00"));

        service.calcularFGTS(folha);

        assertThat(folha.getFgts()).isEqualByComparingTo(new BigDecimal("168.00"));
    }

    private FolhaPagamento folha(String salario, String inss) {
        return FolhaPagamento.builder()
                .anoMes("2024-05")
                .salarioBase(new BigDecimal(salario))
                .inss(inss == null ? null : new BigDecimal(inss))
                .build();
    }

    private TabelaFolha tabelaInss() {
        return new TabelaFolha(
                TipoParametroFolha.INSS,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31),
                List.of(
                        faixa("0.00", "1412.00", "0.0750", "0"),
                        faixa("1412.00", "2666.68", "0.0900", "0"),
                        faixa("2666.68", "4000.03", "0.1200", "0"),
                        faixa("4000.03", "7786.02", "0.1400", "0")),
                Map.of("SALARIO_MINIMO", new BigDecimal("1412.00")));
    }

    private TabelaFolha tabelaIrrf() {
        return new TabelaFolha(
                TipoParametroFolha.IRRF,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31),
                List.of(
                        faixa("0.00", "2259.20", "0.0000", "0"),
                        faixa("2259.20", "2826.65", "0.0750", "169.44"),
                        faixa("2826.65", "3751.05", "0.1500", "381.44"),
                        faixa("3751.05", "4664.68", "0.2250", "662.77"),
                        faixa("4664.68", null, "0.2750", "896.00")),
                Map.of("DEDUCAO_DEPENDENTE", new BigDecimal("189.59")));
    }

    private TabelaFolha.Faixa faixa(String inferior, String superior, String aliquota, String deducao) {
        return new TabelaFolha.Faixa(
                new BigDecimal(inferior),
                superior == null ? null : new BigDecimal(superior),
                new BigDecimal(aliquota),
                new BigDecimal(deducao));
    }
}
