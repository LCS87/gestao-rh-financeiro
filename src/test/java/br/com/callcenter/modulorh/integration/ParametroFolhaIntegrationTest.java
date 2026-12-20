package br.com.callcenter.modulorh.integration;

import br.com.callcenter.core.lgpd.LgpdCryptoService;
import br.com.callcenter.core.lgpd.LgpdStringCryptoConverter;
import br.com.callcenter.modulofinanceiro.application.CalculoFolhaService;
import br.com.callcenter.modulofinanceiro.application.ParametroFolhaService;
import br.com.callcenter.modulofinanceiro.application.TabelaFolha;
import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.domain.entity.TipoParametroFolha;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Valida os parametros legais da folha (V20 + V21) contra Postgres real:
 * vigencia por competencia, tabelas de 2025/2026 e calculo com reducao da
 * Lei 15.270/2025.
 */
@ExtendWith(DockerAvailableCondition.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ContextConfiguration(initializers = PostgresIntegrationTest.Initializer.class)
@Import({ParametroFolhaService.class, CalculoFolhaService.class,
        LgpdCryptoService.class, LgpdStringCryptoConverter.class})
class ParametroFolhaIntegrationTest {

    @Autowired
    private ParametroFolhaService parametroFolhaService;

    @Autowired
    private CalculoFolhaService calculoFolhaService;

    @Test
    @DisplayName("Competecias de 2025 e 2026 estao cadastradas e vigentes nas datas corretas")
    void tabelasVigentesPorCompetencia() {
        TabelaFolha irrfAbril2025 = parametroFolhaService.buscarVigente(
                TipoParametroFolha.IRRF, LocalDate.of(2025, 4, 30));
        assertThat(irrfAbril2025.vigenciaInicio()).isEqualTo(LocalDate.of(2025, 1, 1));
        assertThat(irrfAbril2025.valor("DEDUCAO_DEPENDENTE")).isEqualByComparingTo("189.59");
        assertThat(irrfAbril2025.faixas().get(1).deducao()).isEqualByComparingTo("169.44");

        TabelaFolha irrfMaio2025 = parametroFolhaService.buscarVigente(
                TipoParametroFolha.IRRF, LocalDate.of(2025, 5, 1));
        assertThat(irrfMaio2025.vigenciaInicio()).isEqualTo(LocalDate.of(2025, 5, 1));
        assertThat(irrfMaio2025.faixas().get(1).deducao()).isEqualByComparingTo("182.16");
        assertThat(irrfMaio2025.valor("DESCONTO_SIMPLIFICADO")).isEqualByComparingTo("607.20");

        TabelaFolha inss2025 = parametroFolhaService.buscarVigente(
                TipoParametroFolha.INSS, LocalDate.of(2025, 12, 31));
        assertThat(inss2025.valor("SALARIO_MINIMO")).isEqualByComparingTo("1518.00");
        assertThat(inss2025.faixas()).hasSize(4);

        TabelaFolha inss2026 = parametroFolhaService.buscarVigente(
                TipoParametroFolha.INSS, LocalDate.of(2026, 1, 1));
        assertThat(inss2026.vigenciaInicio()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(inss2026.valor("SALARIO_MINIMO")).isEqualByComparingTo("1621.00");
        assertThat(inss2026.faixas().get(3).limiteSuperior()).isEqualByComparingTo("8475.55");

        TabelaFolha irrf2026 = parametroFolhaService.buscarVigente(
                TipoParametroFolha.IRRF, LocalDate.of(2026, 1, 1));
        assertThat(irrf2026.vigenciaInicio()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(irrf2026.valor("REDUCAO_LIMITE_ISENCAO")).isEqualByComparingTo("5000.00");
        assertThat(irrf2026.valor("REDUCAO_LIMITE_PARCIAL")).isEqualByComparingTo("7350.00");
        assertThat(irrf2026.valor("REDUCAO_VALOR_FIXO")).isEqualByComparingTo("978.62");
        assertThat(irrf2026.valor("REDUCAO_FATOR")).isEqualByComparingTo("0.133145");
    }

    @Test
    @DisplayName("Calculo real de 2026 aplica tabela, desconto simplificado e reducao da Lei 15.270")
    void calculoIrrf2026ContraTabelasReais() {
        FolhaPagamento folha = FolhaPagamento.builder()
                .anoMes("2026-01")
                .salarioBase(new BigDecimal("6000.00"))
                .inss(new BigDecimal("649.60"))
                .build();

        calculoFolhaService.calcularIRRF(folha, 0);

        assertThat(folha.getIrrf()).isEqualByComparingTo("382.88");
    }

    @Test
    @DisplayName("Calculo real de INSS 2026 respeita faixas progressivas e teto")
    void calculoInss2026ContraTabelasReais() {
        FolhaPagamento folha = FolhaPagamento.builder()
                .anoMes("2026-01")
                .salarioBase(new BigDecimal("6000.00"))
                .build();

        calculoFolhaService.calcularINSS(folha);

        assertThat(folha.getInss()).isEqualByComparingTo("641.51");
    }
}
