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

    @Test
    void deveAplicarDescontoSimplificadoQuandoMaisVantajosoNaTabelaDeMaio2025() {
        LocalDate competencia = LocalDate.of(2025, 5, 31);
        when(parametroFolhaService.buscarVigente(TipoParametroFolha.IRRF, competencia))
                .thenReturn(tabelaIrrfMaio2025());

        FolhaPagamento folha = FolhaPagamento.builder()
                .anoMes("2025-05")
                .salarioBase(new BigDecimal("5000.00"))
                .inss(new BigDecimal("509.60"))
                .build();

        service.calcularIRRF(folha, 0);

        // Legal: 4490,40 x 22,5% - 675,49 = 334,85; simplificado: 4392,80 x 22,5% - 675,49 = 312,89
        assertThat(folha.getIrrf()).isEqualByComparingTo("312.89");
    }

    @ParameterizedTest(name = "IRRF 2026 rendimentos {0}, INSS {1} = {2}")
    @CsvSource({
            "6000.00, 649.60, 382.88", // Exemplo 4 da Receita Federal (reducao parcial)
            "5000.00, 509.60, 0.00",   // Exemplo 3 (simplificado + reducao integral)
            "7607.20, 0.00, 1016.27"   // Exemplo 5 (acima de 7350, sem reducao, simplificado)
    })
    void deveCalcularIrrf2026ComReducaoDaLei15270(String salario, String inss, String esperado) {
        LocalDate competencia = LocalDate.of(2026, 1, 31);
        when(parametroFolhaService.buscarVigente(TipoParametroFolha.IRRF, competencia))
                .thenReturn(tabelaIrrf2026());

        FolhaPagamento folha = FolhaPagamento.builder()
                .anoMes("2026-01")
                .salarioBase(new BigDecimal(salario))
                .inss(new BigDecimal(inss))
                .build();

        service.calcularIRRF(folha, 0);

        assertThat(folha.getIrrf()).isEqualByComparingTo(new BigDecimal(esperado));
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

    private TabelaFolha tabelaIrrfMaio2025() {
        return new TabelaFolha(
                TipoParametroFolha.IRRF,
                LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 12, 31),
                List.of(
                        faixa("0.00", "2428.80", "0.0000", "0"),
                        faixa("2428.80", "2826.65", "0.0750", "182.16"),
                        faixa("2826.65", "3751.05", "0.1500", "394.16"),
                        faixa("3751.05", "4664.68", "0.2250", "675.49"),
                        faixa("4664.68", null, "0.2750", "908.73")),
                Map.of(
                        "DEDUCAO_DEPENDENTE", new BigDecimal("189.59"),
                        "DESCONTO_SIMPLIFICADO", new BigDecimal("607.20")));
    }

    private TabelaFolha tabelaIrrf2026() {
        return new TabelaFolha(
                TipoParametroFolha.IRRF,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                List.of(
                        faixa("0.00", "2428.80", "0.0000", "0"),
                        faixa("2428.80", "2826.65", "0.0750", "182.16"),
                        faixa("2826.65", "3751.05", "0.1500", "394.16"),
                        faixa("3751.05", "4664.68", "0.2250", "675.49"),
                        faixa("4664.68", null, "0.2750", "908.73")),
                Map.of(
                        "DEDUCAO_DEPENDENTE", new BigDecimal("189.59"),
                        "DESCONTO_SIMPLIFICADO", new BigDecimal("607.20"),
                        "REDUCAO_LIMITE_ISENCAO", new BigDecimal("5000.00"),
                        "REDUCAO_LIMITE_PARCIAL", new BigDecimal("7350.00"),
                        "REDUCAO_VALOR_MAXIMO", new BigDecimal("312.89"),
                        "REDUCAO_VALOR_FIXO", new BigDecimal("978.62"),
                        "REDUCAO_FATOR", new BigDecimal("0.133145")));
    }

    private TabelaFolha.Faixa faixa(String inferior, String superior, String aliquota, String deducao) {
        return new TabelaFolha.Faixa(
                new BigDecimal(inferior),
                superior == null ? null : new BigDecimal(superior),
                new BigDecimal(aliquota),
                new BigDecimal(deducao));
    }
}
