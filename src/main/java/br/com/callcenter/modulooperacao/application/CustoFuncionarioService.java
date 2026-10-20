package br.com.callcenter.modulooperacao.application;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioBeneficioRepository;
import lombok.RequiredArgsConstructor;

/**
 * Calcula o custo mensal estimado de um funcionário para fins de margem
 * operacional. A composição é transparente e configurável em
 * {@code operacao.custo}:
 *
 * <ul>
 *   <li>salário base;</li>
 *   <li>encargos patronais;</li>
 *   <li>FGTS;</li>
 *   <li>provisões de 13º e férias;</li>
 *   <li>benefícios pagos pela empresa (quando habilitado).</li>
 * </ul>
 *
 * O resultado é uma estimativa gerencial, não um valor contábil de folha.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustoFuncionarioService {

    private static final BigDecimal CEM = new BigDecimal("100");
    private static final int ESCALA_RATEIO = 6;

    private final FuncionarioBeneficioRepository funcionarioBeneficioRepository;
    private final CustoOperacaoProperties properties;

    public BigDecimal calcularCustoMensal(Funcionario funcionario, LocalDate dataReferencia) {
        if (funcionario == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return calcularCustoMensal(List.of(funcionario), dataReferencia);
    }

    public BigDecimal calcularCustoMensal(List<Funcionario> funcionarios, LocalDate dataReferencia) {
        if (funcionarios == null || funcionarios.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        LocalDate referencia = dataReferencia != null ? dataReferencia : LocalDate.now();
        Map<UUID, BigDecimal> beneficiosPorFuncionario = carregarBeneficios(funcionarios, referencia);
        BigDecimal fator = fatorEncargos();

        return funcionarios.stream()
                .map(funcionario -> custoIndividual(
                        funcionario,
                        fator,
                        beneficiosPorFuncionario.getOrDefault(funcionario.getId(), BigDecimal.ZERO)))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal custoIndividual(
            Funcionario funcionario,
            BigDecimal fatorEncargos,
            BigDecimal beneficiosEmpresa) {
        BigDecimal salario = funcionario.getSalarioBase() == null
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(funcionario.getSalarioBase());
        BigDecimal custo = salario.multiply(fatorEncargos).add(beneficiosEmpresa);
        return custo.setScale(2, RoundingMode.HALF_UP);
    }

    private Map<UUID, BigDecimal> carregarBeneficios(List<Funcionario> funcionarios, LocalDate referencia) {
        if (!properties.isIncluirBeneficios()) {
            return Map.of();
        }

        List<UUID> ids = funcionarios.stream()
                .map(Funcionario::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        return funcionarioBeneficioRepository.sumValorEmpresaPorFuncionariosNaData(ids, referencia).stream()
                .collect(Collectors.toMap(
                        linha -> (UUID) linha[0],
                        linha -> dinheiro((Number) linha[1]),
                        BigDecimal::add));
    }

    private BigDecimal fatorEncargos() {
        BigDecimal totalPercentual = somar(
                properties.getEncargosPercentual(),
                properties.getFgtsPercentual(),
                properties.getDecimoTerceiroPercentual(),
                properties.getFeriasPercentual());
        return BigDecimal.ONE.add(
                totalPercentual.divide(CEM, ESCALA_RATEIO, RoundingMode.HALF_UP));
    }

    private BigDecimal somar(BigDecimal... valores) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal valor : valores) {
            if (valor != null) {
                total = total.add(valor);
            }
        }
        return total;
    }

    private BigDecimal dinheiro(Number valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        if (valor instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        return BigDecimal.valueOf(valor.doubleValue());
    }
}
