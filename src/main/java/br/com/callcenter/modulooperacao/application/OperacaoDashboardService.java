package br.com.callcenter.modulooperacao.application;

import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;
import br.com.callcenter.modulooperacao.api.dto.IndicadorCampanhaResponse;
import br.com.callcenter.modulooperacao.api.dto.OperacaoResumoResponse;
import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import br.com.callcenter.modulooperacao.domain.entity.EquipeCampanha;
import br.com.callcenter.modulooperacao.domain.repository.CampanhaRepository;
import br.com.callcenter.modulooperacao.domain.repository.EquipeCampanhaRepository;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import br.com.callcenter.modulorh.infrastructure.repository.VendaRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Consolida indicadores operacionais e de rentabilidade usando apenas dados
 * existentes no sistema (contratos, alocações, salários base e vendas).
 *
 * Nenhum indicador de telefonia (TMA, TME, nível de serviço) é estimado aqui:
 * esses dados exigem integração com discador/PABX e importação própria.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OperacaoDashboardService {

    private static final String OBSERVACAO_CUSTO =
            "Custo estimado pela soma do salário base dos funcionários ativos alocados; "
                    + "não inclui encargos, benefícios ou provisões.";

    private final ClienteRepository clienteRepository;
    private final ContratoRepository contratoRepository;
    private final CampanhaRepository campanhaRepository;
    private final EquipeCampanhaRepository equipeCampanhaRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final VendaRepository vendaRepository;

    public OperacaoResumoResponse resumo() {
        List<Contrato> contratos = contratoRepository.findAll();
        List<Campanha> campanhas = campanhaRepository.findAll();
        Set<UUID> campanhasAtivas = campanhas.stream()
                .filter(campanha -> campanha.getStatus() == Campanha.StatusCampanha.ATIVA)
                .map(Campanha::getId)
                .collect(Collectors.toSet());
        LocalDate hoje = LocalDate.now();
        List<EquipeCampanha> alocacoes = equipeCampanhaRepository.findAll().stream()
                .filter(alocacao -> campanhasAtivas.contains(alocacao.getCampanhaId()))
                .filter(alocacao -> alocacaoVigente(alocacao, hoje))
                .toList();
        Set<UUID> equipesAlocadas = alocacoes.stream()
                .map(EquipeCampanha::getEquipeId)
                .collect(Collectors.toSet());
        List<Funcionario> headcount = funcionariosAlocados(equipesAlocadas);

        BigDecimal receitaContratada = contratos.stream()
                .filter(contrato -> contrato.getStatus() == Contrato.StatusContrato.ATIVO)
                .map(Contrato::getValorMensal)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<UUID, Contrato> contratosPorId = contratos.stream()
                .collect(Collectors.toMap(Contrato::getId, Function.identity()));
        Map<UUID, Long> campanhasPorContrato = campanhas.stream()
                .collect(Collectors.groupingBy(Campanha::getContratoId, Collectors.counting()));
        BigDecimal receitaOperacional = campanhas.stream()
                .filter(campanha -> campanha.getStatus() == Campanha.StatusCampanha.ATIVA)
                .map(campanha -> receitaRateada(
                        contratosPorId.get(campanha.getContratoId()),
                        campanhasPorContrato.getOrDefault(campanha.getContratoId(), 1L)
                ))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal custoEstimado = somarSalarios(headcount);
        BigDecimal margem = receitaOperacional.subtract(custoEstimado);

        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime fimMes = LocalDate.now().atTime(LocalTime.MAX);
        BigDecimal vendasMes = dinheiro(vendaRepository.sumValorByPeriodo(inicioMes, fimMes));

        long campanhasSemMeta = campanhas.stream()
                .filter(campanha -> campanha.getStatus() != Campanha.StatusCampanha.ENCERRADA)
                .filter(campanha -> campanha.getMetaVendasMensal() == null
                        || campanha.getMetaVendasMensal().compareTo(BigDecimal.ZERO) <= 0)
                .count();

        return new OperacaoResumoResponse(
                clienteRepository.countByStatus(Cliente.StatusCliente.ATIVO),
                contratoRepository.countByStatus(Contrato.StatusContrato.ATIVO),
                campanhaRepository.countByStatus(Campanha.StatusCampanha.ATIVA),
                equipesAlocadas.size(),
                headcount.size(),
                receitaContratada,
                receitaOperacional,
                custoEstimado,
                margem,
                percentual(margem, receitaOperacional),
                vendasMes,
                campanhasSemMeta
        );
    }

    public List<IndicadorCampanhaResponse> indicadoresPorCampanha() {
        List<Campanha> campanhas = campanhaRepository.findAllByOrderByNomeAsc();
        if (campanhas.isEmpty()) {
            return List.of();
        }

        List<Contrato> contratos = contratoRepository.findAll();
        Map<UUID, Contrato> contratosPorId = contratos.stream()
                .collect(Collectors.toMap(Contrato::getId, Function.identity()));
        Map<UUID, String> clientesPorId = clienteRepository.findAll().stream()
                .collect(Collectors.toMap(Cliente::getId, Cliente::getRazaoSocial));
        Map<UUID, Long> campanhasPorContrato = campanhas.stream()
                .collect(Collectors.groupingBy(Campanha::getContratoId, Collectors.counting()));

        Map<UUID, List<EquipeCampanha>> alocacoesPorCampanha = equipeCampanhaRepository.findAll().stream()
                .collect(Collectors.groupingBy(EquipeCampanha::getCampanhaId));

        List<Funcionario> funcionariosAtivos = funcionarioRepository.findAll().stream()
                .filter(funcionario -> funcionario.getStatus() == Funcionario.StatusFuncionario.ATIVO)
                .filter(funcionario -> funcionario.getEquipeId() != null)
                .toList();
        Map<UUID, List<Funcionario>> funcionariosPorEquipe = funcionariosAtivos.stream()
                .collect(Collectors.groupingBy(Funcionario::getEquipeId));

        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime fimMes = LocalDate.now().atTime(LocalTime.MAX);
        Map<UUID, BigDecimal> vendasMes = totaisPorCampanha(
                vendaRepository.sumValorGroupByCampanhaAndPeriodo(inicioMes, fimMes)
        );
        Map<UUID, BigDecimal> vendasTotais = totaisPorCampanha(
                vendaRepository.sumValorGroupByCampanha()
        );

        List<IndicadorCampanhaResponse> indicadores = new ArrayList<>();
        for (Campanha campanha : campanhas) {
            Contrato contrato = contratosPorId.get(campanha.getContratoId());
            long campanhasDoContrato = campanhasPorContrato.getOrDefault(campanha.getContratoId(), 1L);
            BigDecimal receitaRateada = receitaRateada(contrato, campanhasDoContrato);

            List<EquipeCampanha> alocacoes = alocacoesPorCampanha.getOrDefault(campanha.getId(), List.of());
            Set<UUID> equipes = alocacoes.stream()
                    .map(EquipeCampanha::getEquipeId)
                    .collect(Collectors.toCollection(HashSet::new));

            List<Funcionario> headcount = equipes.stream()
                    .flatMap(equipeId -> funcionariosPorEquipe.getOrDefault(equipeId, List.of()).stream())
                    .distinct()
                    .toList();

            BigDecimal custo = somarSalarios(headcount);
            BigDecimal margem = receitaRateada.subtract(custo);
            BigDecimal vendasDoMes = vendasMes.getOrDefault(campanha.getId(), BigDecimal.ZERO);
            BigDecimal totalVendido = vendasTotais.getOrDefault(campanha.getId(), BigDecimal.ZERO);

            String observacao = OBSERVACAO_CUSTO;
            if (contrato == null) {
                observacao = "Contrato da campanha não encontrado. " + OBSERVACAO_CUSTO;
            } else if (campanhasDoContrato > 1) {
                observacao = "Receita do contrato rateada entre " + campanhasDoContrato
                        + " campanhas. " + OBSERVACAO_CUSTO;
            }

            UUID clienteId = contrato != null ? contrato.getClienteId() : null;
            String clienteNome = clienteId != null
                    ? clientesPorId.getOrDefault(clienteId, "Cliente removido")
                    : "Cliente removido";

            indicadores.add(new IndicadorCampanhaResponse(
                    campanha.getId(),
                    campanha.getNome(),
                    campanha.getStatus() != null ? campanha.getStatus().name() : null,
                    campanha.getContratoId(),
                    contrato != null ? contrato.getNumero() : "Contrato removido",
                    clienteNome,
                    equipes.size(),
                    headcount.size(),
                    receitaRateada,
                    custo,
                    margem,
                    percentual(margem, receitaRateada),
                    vendasDoMes,
                    totalVendido,
                    campanha.getMetaVendasMensal(),
                    percentual(vendasDoMes, campanha.getMetaVendasMensal()),
                    observacao
            ));
        }
        return indicadores;
    }

    private List<Funcionario> funcionariosAlocados(Set<UUID> equipeIds) {
        if (equipeIds.isEmpty()) {
            return List.of();
        }
        return funcionarioRepository.findAll().stream()
                .filter(funcionario -> funcionario.getStatus() == Funcionario.StatusFuncionario.ATIVO)
                .filter(funcionario -> funcionario.getEquipeId() != null)
                .filter(funcionario -> equipeIds.contains(funcionario.getEquipeId()))
                .toList();
    }

    private boolean alocacaoVigente(EquipeCampanha alocacao, LocalDate hoje) {
        if (alocacao.getDataInicio() != null && alocacao.getDataInicio().isAfter(hoje)) {
            return false;
        }
        return alocacao.getDataFim() == null || !alocacao.getDataFim().isBefore(hoje);
    }

    private BigDecimal receitaRateada(Contrato contrato, long campanhasDoContrato) {
        if (contrato == null || contrato.getValorMensal() == null || campanhasDoContrato <= 0) {
            return BigDecimal.ZERO;
        }
        return contrato.getValorMensal().divide(
                BigDecimal.valueOf(campanhasDoContrato),
                2,
                RoundingMode.HALF_UP
        );
    }

    private BigDecimal somarSalarios(List<Funcionario> funcionarios) {
        return funcionarios.stream()
                .map(Funcionario::getSalarioBase)
                .filter(salario -> salario != null)
                .map(BigDecimal::valueOf)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<UUID, BigDecimal> totaisPorCampanha(List<Object[]> resultados) {
        Map<UUID, BigDecimal> totais = new HashMap<>();
        for (Object[] resultado : resultados) {
            UUID campanhaId = (UUID) resultado[0];
            totais.put(campanhaId, dinheiro((Number) resultado[1]));
        }
        return totais;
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

    private BigDecimal percentual(BigDecimal numerador, BigDecimal denominador) {
        if (denominador == null || denominador.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return numerador.multiply(BigDecimal.valueOf(100))
                .divide(denominador, 2, RoundingMode.HALF_UP);
    }
}
