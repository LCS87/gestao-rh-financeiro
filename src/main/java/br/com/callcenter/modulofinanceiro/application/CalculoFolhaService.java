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
        BigDecimal baseCalculo = folha.getSalarioBase()
            .add(folha.getHorasExtras() != null ? folha.getHorasExtras() : BigDecimal.ZERO)
            .add(folha.getAdicionalNoturno() != null ? folha.getAdicionalNoturno() : BigDecimal.ZERO)
            .add(folha.getComissoes() != null ? folha.getComissoes() : BigDecimal.ZERO)
            .add(folha.getBonus() != null ? folha.getBonus() : BigDecimal.ZERO)
            .subtract(folha.getInss() != null ? folha.getInss() : BigDecimal.ZERO)
            .subtract(tabela.valor("DEDUCAO_DEPENDENTE").multiply(BigDecimal.valueOf(dependentes)));

        folha.setIrrf(calcularIRRF(baseCalculo, tabela));
        return folha;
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
