package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.FolhaPagamentoRepository;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@Slf4j
public class AgendamentoFolhaService {

    private final FolhaPagamentoRepository folhaPagamentoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final FolhaPagamentoService folhaPagamentoService;
    private final CalculoFolhaService calculoFolhaService;
    private final TransactionTemplate transactionTemplate;

    public AgendamentoFolhaService(FolhaPagamentoRepository folhaPagamentoRepository,
                                   FuncionarioRepository funcionarioRepository,
                                   FolhaPagamentoService folhaPagamentoService,
                                   CalculoFolhaService calculoFolhaService,
                                   PlatformTransactionManager txManager) {
        this.folhaPagamentoRepository = folhaPagamentoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.folhaPagamentoService = folhaPagamentoService;
        this.calculoFolhaService = calculoFolhaService;
        this.transactionTemplate = new TransactionTemplate(txManager);
        this.transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Agenda automatico: Gera folhas do mes anterior no dia 1 de cada mes as 02:00
     */
    @Scheduled(cron = "0 0 2 1 * ?")
    @Transactional
    public void gerarFolhasMensais() {
        log.info("Iniciando geracao automatica de folhas de pagamento");

        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        String anoMes = mesAnterior.toString();

        List<Funcionario> funcionariosAtivos = funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO);

        int[] geradas = {0};
        int[] ignoradas = {0};

        for (Funcionario funcionario : funcionariosAtivos) {
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    if (!folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(funcionario.getId(), anoMes)) {
                        if (funcionarioEstavaAtivoNoPeriodo(funcionario, mesAnterior)) {
                            folhaPagamentoService.criarFolhaFuncionario(funcionario.getId(), mesAnterior);
                            geradas[0]++;
                            log.info("Folha gerada para funcionario {} - periodo {}", funcionario.getId(), anoMes);
                        } else {
                            ignoradas[0]++;
                            log.debug("Funcionario {} nao estava ativo no periodo {}", funcionario.getId(), anoMes);
                        }
                    } else {
                        ignoradas[0]++;
                        log.debug("Folha ja existe para funcionario {} - periodo {}", funcionario.getId(), anoMes);
                    }
                });
            } catch (RuntimeException e) {
                log.error("Erro ao gerar folha para funcionarioId={}", funcionario.getId(), e);
            }
        }

        log.info("Geracao de folhas concluida: {} geradas, {} ignoradas", geradas[0], ignoradas[0]);
    }

    /**
     * Processamento automatico: Processa folhas pendentes no dia 5 de cada mes as 03:00
     */
    @Scheduled(cron = "0 0 3 5 * ?")
    @Transactional
    public void processarFolhasPendentes() {
        log.info("Iniciando processamento automatico de folhas pendentes");

        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        List<FolhaPagamento> folhasPendentes = folhaPagamentoRepository.findByAnoMes(mesAnterior.toString());

        int[] processadas = {0};
        int[] erros = {0};

        for (FolhaPagamento folha : folhasPendentes) {
            if (folha.getStatus() == FolhaPagamento.StatusFolha.PROCESSANDO) {
                try {
                    transactionTemplate.executeWithoutResult(status -> {
                        // Assume 0 dependentes para processamento automatico
                        folhaPagamentoService.processarFolha(folha.getId(), 0);
                    });
                    processadas[0]++;
                    log.info("Folha processada automaticamente: ID {}", folha.getId());
                } catch (RuntimeException e) {
                    erros[0]++;
                    log.error("Erro ao processar folhaId={}", folha.getId(), e);
                }
            }
        }

        log.info("Processamento automatico concluido: {} processadas, {} erros", processadas[0], erros[0]);
    }

    /**
     * Alerta de folhas nao processadas: Verifica no dia 10 de cada mes as 09:00
     */
    @Scheduled(cron = "0 0 9 10 * ?")
    public void verificarFolhasNaoProcessadas() {
        log.info("Verificando folhas nao processadas");

        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        Long pendentes = folhaPagamentoService.contarProcessandoNoMes(mesAnterior);

        if (pendentes > 0) {
            log.warn("ATENCAO: Existem {} folhas nao processadas do periodo {}", pendentes, mesAnterior);
        } else {
            log.info("Todas as folhas do periodo {} foram processadas", mesAnterior);
        }
    }

    /**
     * Gera folhas para um mes especifico (manual)
     */
    @Transactional
    public void gerarFolhasParaMes(YearMonth anoMes) {
        log.info("Gerando folhas para o periodo {}", anoMes);

        String anoMesStr = anoMes.toString();
        List<Funcionario> funcionariosAtivos = funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO);

        int[] geradas = {0};

        for (Funcionario funcionario : funcionariosAtivos) {
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    if (!folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(funcionario.getId(), anoMesStr)
                            && funcionarioEstavaAtivoNoPeriodo(funcionario, anoMes)) {
                        folhaPagamentoService.criarFolhaFuncionario(funcionario.getId(), anoMes);
                        geradas[0]++;
                    }
                });
            } catch (RuntimeException e) {
                log.error("Erro ao gerar folha para funcionarioId={}", funcionario.getId(), e);
            }
        }

        log.info("Geracao manual concluida: {} folhas geradas para o periodo {}", geradas[0], anoMes);
    }

    /**
     * Processa todas as folhas pendentes de um periodo
     */
    @Transactional
    public void processarFolhasPendentesDoMes(YearMonth anoMes) {
        log.info("Processando folhas pendentes do periodo {}", anoMes);

        List<FolhaPagamento> folhasPendentes = folhaPagamentoRepository.findByAnoMes(anoMes.toString());

        int[] processadas = {0};

        for (FolhaPagamento folha : folhasPendentes) {
            if (folha.getStatus() == FolhaPagamento.StatusFolha.PROCESSANDO) {
                try {
                    transactionTemplate.executeWithoutResult(status -> folhaPagamentoService.processarFolha(folha.getId(), 0));
                    processadas[0]++;
                } catch (RuntimeException e) {
                    log.error("Erro ao processar folhaId={}", folha.getId(), e);
                }
            }
        }

        log.info("Processamento manual concluido: {} folhas processadas para o periodo {}", processadas[0], anoMes);
    }

    private boolean funcionarioEstavaAtivoNoPeriodo(Funcionario funcionario, YearMonth periodo) {
        if (funcionario.getStatus() == Funcionario.StatusFuncionario.ATIVO) {
            if (funcionario.getDataAdmissao() != null) {
                LocalDate fimPeriodo = periodo.atEndOfMonth();
                return funcionario.getDataAdmissao().isBefore(fimPeriodo.plusDays(1));
            }
            return true;
        }
        return false;
    }

    public record ResumoAgendamento(
        int totalFuncionarios,
        int folhasGeradas,
        int folhasProcessadas,
        int folhasPendentes,
        YearMonth periodo
    ) {}

    public ResumoAgendamento obterResumoPeriodo(YearMonth periodo) {
        List<Funcionario> funcionariosAtivos = funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO);
        List<FolhaPagamento> folhas = folhaPagamentoRepository.findByAnoMes(periodo.toString());

        long geradas = folhas.size();
        long processadas = folhas.stream()
                .filter(f -> f.getStatus() == FolhaPagamento.StatusFolha.PROCESSADA || f.getStatus() == FolhaPagamento.StatusFolha.PAGA)
                .count();
        long pendentes = folhas.stream()
                .filter(f -> f.getStatus() == FolhaPagamento.StatusFolha.PROCESSANDO)
                .count();

        return new ResumoAgendamento(
            funcionariosAtivos.size(),
            (int) geradas,
            (int) processadas,
            (int) pendentes,
            periodo
        );
    }
}
