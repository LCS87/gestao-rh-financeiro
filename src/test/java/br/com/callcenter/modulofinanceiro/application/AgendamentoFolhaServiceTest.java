package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.FolhaPagamentoRepository;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendamentoFolhaServiceTest {

    @Mock private FolhaPagamentoRepository folhaPagamentoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private FolhaPagamentoService folhaPagamentoService;
    @Mock private CalculoFolhaService calculoFolhaService;

    private AgendamentoFolhaService service;

    @BeforeEach
    void setUp() {
        PlatformTransactionManager tm = mock(PlatformTransactionManager.class);
        lenient().when(tm.getTransaction(any())).thenAnswer(inv -> mock(org.springframework.transaction.TransactionStatus.class));
        service = new AgendamentoFolhaService(
                folhaPagamentoRepository,
                funcionarioRepository,
                folhaPagamentoService,
                calculoFolhaService,
                tm);
    }

    @Test
    void deveGerarFolhasMensais() {
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        f.setStatus(Funcionario.StatusFuncionario.ATIVO);
        f.setDataAdmissao(LocalDate.now().minusYears(1));
        when(funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(List.of(f));
        when(folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(any(), any())).thenReturn(false);

        service.gerarFolhasMensais();

        verify(folhaPagamentoService).criarFolhaFuncionario(eq(f.getId()), any(YearMonth.class));
    }

    @Test
    void deveIgnorarQuandoFolhaJaExiste() {
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        f.setStatus(Funcionario.StatusFuncionario.ATIVO);
        f.setDataAdmissao(LocalDate.now().minusYears(1));
        when(funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(List.of(f));
        when(folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(any(), any())).thenReturn(true);

        service.gerarFolhasMensais();

        verify(folhaPagamentoService, never()).criarFolhaFuncionario(any(), any());
    }

    @Test
    void deveProcessarFolhasPendentes() {
        FolhaPagamento folha = new FolhaPagamento();
        folha.setId(UUID.randomUUID());
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        when(folhaPagamentoRepository.findByAnoMes(any())).thenReturn(List.of(folha));

        service.processarFolhasPendentes();

        verify(folhaPagamentoService).processarFolha(folha.getId(), 0);
    }

    @Test
    void deveVerificarFolhasNaoProcessadas() {
        when(folhaPagamentoService.contarProcessandoNoMes(any())).thenReturn(2L);
        assertDoesNotThrow(() -> service.verificarFolhasNaoProcessadas());
        when(folhaPagamentoService.contarProcessandoNoMes(any())).thenReturn(0L);
        assertDoesNotThrow(() -> service.verificarFolhasNaoProcessadas());
    }

    @Test
    void deveGerarEProcessarManual() {
        YearMonth mes = YearMonth.of(2026, 12);
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        f.setStatus(Funcionario.StatusFuncionario.ATIVO);
        f.setDataAdmissao(LocalDate.of(2026, 1, 1));
        when(funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(List.of(f));
        when(folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(f.getId(), "2026-12")).thenReturn(false);

        service.gerarFolhasParaMes(mes);
        verify(folhaPagamentoService).criarFolhaFuncionario(f.getId(), mes);

        FolhaPagamento folha = new FolhaPagamento();
        folha.setId(UUID.randomUUID());
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        when(folhaPagamentoRepository.findByAnoMes("2026-12")).thenReturn(List.of(folha));

        service.processarFolhasPendentesDoMes(mes);
        verify(folhaPagamentoService).processarFolha(folha.getId(), 0);
    }

    @Test
    void deveObterResumoPeriodo() {
        YearMonth mes = YearMonth.of(2026, 12);
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        when(funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(List.of(f));

        FolhaPagamento p1 = new FolhaPagamento(); p1.setStatus(FolhaPagamento.StatusFolha.PROCESSADA);
        FolhaPagamento p2 = new FolhaPagamento(); p2.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        FolhaPagamento p3 = new FolhaPagamento(); p3.setStatus(FolhaPagamento.StatusFolha.PAGA);
        when(folhaPagamentoRepository.findByAnoMes("2026-12")).thenReturn(List.of(p1, p2, p3));

        AgendamentoFolhaService.ResumoAgendamento resumo = service.obterResumoPeriodo(mes);

        assertEquals(1, resumo.totalFuncionarios());
        assertEquals(3, resumo.folhasGeradas());
        assertEquals(2, resumo.folhasProcessadas());
        assertEquals(1, resumo.folhasPendentes());
        assertEquals(mes, resumo.periodo());
    }
}
