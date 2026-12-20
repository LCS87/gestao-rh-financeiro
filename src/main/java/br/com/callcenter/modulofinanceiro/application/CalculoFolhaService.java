package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.domain.entity.TipoParametroFolha;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Cálculo da folha de pagamento (CLT). Alíquotas e faixas vêm dos parâmetros
 * legais vigentes no banco ({@link ParametroFolhaService}), nunca do código.
 */
@Service
@Slf4j
public class CalculoFolhaService {

    private static final BigDecimal ALIQUOTA_FGTS = new BigDecimal("0.08");

    private final FuncionarioRepository funcionarioRepository;
    private final ParametroFolhaService parametroFolhaService;

    public CalculoFolhaService(FuncionarioRepository funcionarioRepository,
            ParametroFolhaService parametroFolhaService) {
        this.funcionarioRepository = funcionarioRepository;
        this.parametroFolhaService = parametroFolhaService;
    }

    public FolhaPagamento calcularFolha(UUID funcionarioId, YearMonth anoMes) {
        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
            .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        return FolhaPagamento.builder()
            .funcionarioId(funcionarioId)
            .anoMes(anoMes.format(DateTimeFormatter.ofPattern("yyyy-MM")))
            .salarioBase(funcionario.getSalarioBase() != null ?
                BigDecimal.valueOf(funcionario.getSalarioBase()) : BigDecimal.ZERO)
            .build();
    }

    public FolhaPagamento calcularINSS(FolhaPagamento folha) {
        TabelaFolha tabela = parametroFolhaService.buscarVigente(
            TipoParametroFolha.INSS, competencia(folha));
        folha.setInss(calcularINSS(folha.getSalarioBase(), tabela));
        return folha;
    }

    public FolhaPagamento calcularIRRF(FolhaPagamento folha, Integer numeroDependentes) {
        TabelaFolha tabela = parametroFolhaService.buscarVigente(
            TipoParametroFolha.IRRF, competencia(folha));

        int dependentes = numeroDependentes != null ? numeroDependentes : 0;
        BigDecimal rendimentos = rendimentosTributaveis(folha);
        BigDecimal inss = folha.getInss() != null ? folha.getInss() : BigDecimal.ZERO;

        BigDecimal baseLegal = rendimentos
            .subtract(inss)
            .subtract(tabela.valor("DEDUCAO_DEPENDENTE").multiply(BigDecimal.valueOf(dependentes)))
            .max(BigDecimal.ZERO);
        BigDecimal imposto = calcularImpostoComReducao(baseLegal, rendimentos, tabela);

        // O desconto simplificado substitui todas as deducoes legais; aplica-se
        // a opcao mais vantajosa ao contribuinte (Receita Federal).
        BigDecimal descontoSimplificado = tabela.valor("DESCONTO_SIMPLIFICADO");
        if (descontoSimplificado.signum() > 0) {
            BigDecimal baseSimplificada = rendimentos.subtract(descontoSimplificado).max(BigDecimal.ZERO);
            BigDecimal impostoSimplificado = calcularImpostoComReducao(baseSimplificada, rendimentos, tabela);
            imposto = imposto.min(impostoSimplificado);
        }

        folha.setIrrf(imposto.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        return folha;
    }

    private BigDecimal rendimentosTributaveis(FolhaPagamento folha) {
        return folha.getSalarioBase()
            .add(folha.getHorasExtras() != null ? folha.getHorasExtras() : BigDecimal.ZERO)
            .add(folha.getAdicionalNoturno() != null ? folha.getAdicionalNoturno() : BigDecimal.ZERO)
            .add(folha.getComissoes() != null ? folha.getComissoes() : BigDecimal.ZERO)
            .add(folha.getBonus() != null ? folha.getBonus() : BigDecimal.ZERO);
    }

    private BigDecimal calcularImpostoComReducao(BigDecimal baseCalculo, BigDecimal rendimentos,
            TabelaFolha tabela) {
        BigDecimal imposto = calcularIRRF(baseCalculo, tabela);
        BigDecimal reducao = calcularReducaoIRRF(rendimentos, imposto, tabela);
        return imposto.subtract(reducao).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Reducao do IRRF da Lei 15.270/2025 (vigente a partir de 2026).
     * Tabelas anteriores nao possuem os parametros REDUCAO_* e resultam em reducao zero.
     */
    private BigDecimal calcularReducaoIRRF(BigDecimal rendimentos, BigDecimal imposto, TabelaFolha tabela) {
        BigDecimal limiteIsencao = tabela.valor("REDUCAO_LIMITE_ISENCAO");
        BigDecimal limiteParcial = tabela.valor("REDUCAO_LIMITE_PARCIAL");
        BigDecimal valorMaximo = tabela.valor("REDUCAO_VALOR_MAXIMO");
        BigDecimal valorFixo = tabela.valor("REDUCAO_VALOR_FIXO");
        BigDecimal fator = tabela.valor("REDUCAO_FATOR");
        if (limiteIsencao.signum() <= 0 || limiteParcial.signum() <= 0
                || valorMaximo.signum() <= 0 || valorFixo.signum() <= 0 || fator.signum() <= 0) {
            return BigDecimal.ZERO;
        }

        if (rendimentos.compareTo(limiteIsencao) <= 0) {
            return imposto.min(valorMaximo);
        }
        if (rendimentos.compareTo(limiteParcial) > 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal reducao = valorFixo.subtract(fator.multiply(rendimentos));
        if (reducao.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        return reducao.min(imposto).setScale(2, RoundingMode.HALF_UP);
    }

    public FolhaPagamento calcularFGTS(FolhaPagamento folha) {
        BigDecimal baseFGTS = folha.getSalarioBase()
            .add(folha.getHorasExtras() != null ? folha.getHorasExtras() : BigDecimal.ZERO)
            .add(folha.getAdicionalNoturno() != null ? folha.getAdicionalNoturno() : BigDecimal.ZERO);

        folha.setFgts(baseFGTS.multiply(ALIQUOTA_FGTS).setScale(2, RoundingMode.HALF_UP));
        return folha;
    }

    private LocalDate competencia(FolhaPagamento folha) {
        String anoMes = folha.getAnoMes();
        if (anoMes != null && anoMes.matches("\\d{4}-\\d{2}")) {
            return YearMonth.parse(anoMes).atEndOfMonth();
        }
        return LocalDate.now();
    }

    private BigDecimal calcularINSS(BigDecimal salario, TabelaFolha tabela) {
        BigDecimal inss = BigDecimal.ZERO;

        for (TabelaFolha.Faixa faixa : tabela.faixas()) {
            if (salario.compareTo(faixa.limiteInferior()) <= 0) {
                break;
            }
            BigDecimal limiteSuperior = faixa.limiteSuperior() == null ? salario : faixa.limiteSuperior();
            BigDecimal baseFaixa = salario.min(limiteSuperior).subtract(faixa.limiteInferior());
            if (baseFaixa.signum() > 0) {
                inss = inss.add(baseFaixa.multiply(faixa.aliquota()));
            }
        }

        return inss.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularIRRF(BigDecimal baseCalculo, TabelaFolha tabela) {
        for (TabelaFolha.Faixa faixa : tabela.faixas()) {
            boolean acimaDoInferior = baseCalculo.compareTo(faixa.limiteInferior()) > 0;
            boolean abaixoDoSuperior = faixa.limiteSuperior() == null
                || baseCalculo.compareTo(faixa.limiteSuperior()) <= 0;

            if (acimaDoInferior && abaixoDoSuperior) {
                return baseCalculo.multiply(faixa.aliquota())
                    .subtract(faixa.deducao())
                    .max(BigDecimal.ZERO)
                    .setScale(2, RoundingMode.HALF_UP);
            }
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public record ResumoFolha(
        BigDecimal totalProventos,
        BigDecimal totalDescontos,
        BigDecimal totalLiquido,
        Long totalFuncionarios
    ) {}
}
