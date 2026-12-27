package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulo_comissoes.api.dto.ApuracaoComissaoResponse;
import br.com.callcenter.modulo_comissoes.application.ComissaoService;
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
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FolhaPagamentoServiceTest {

    @Mock private FolhaPagamentoRepository folhaPagamentoRepository;
    @Mock private CalculoFolhaService calculoFolhaService;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private ComissaoService comissaoService;

    private FolhaPagamentoService service;

    @BeforeEach
    void setUp() {
        PlatformTransactionManager tm = mock(PlatformTransactionManager.class);
        lenient().when(tm.getTransaction(any())).thenAnswer(inv -> mock(org.springframework.transaction.TransactionStatus.class));
        service = new FolhaPagamentoService(
                folhaPagamentoRepository,
                calculoFolhaService,
                funcionarioRepository,
                comissaoService,
                tm);
    }

    @Test
    void deveListarTodas() {
        when(folhaPagamentoRepository.findAll()).thenReturn(List.of(new FolhaPagamento()));
        assertEquals(1, service.listarTodas().size());
    }

    @Test
    void deveBuscarPorId() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));
        assertSame(folha, service.buscarPorId(id));
    }

    @Test
    void deveLancarQuandoNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(id));
    }

    @Test
    void deveListarPorFuncionarioEMesEStatus() {
        UUID funcId = UUID.randomUUID();
        when(folhaPagamentoRepository.findByFuncionarioId(funcId)).thenReturn(List.of(new FolhaPagamento()));
        when(folhaPagamentoRepository.findByAnoMes("2026-12")).thenReturn(List.of(new FolhaPagamento()));
        when(folhaPagamentoRepository.findByStatus(FolhaPagamento.StatusFolha.PROCESSANDO)).thenReturn(List.of(new FolhaPagamento()));

        assertEquals(1, service.listarPorFuncionario(funcId).size());
        assertEquals(1, service.listarPorMes(YearMonth.of(2026, 12)).size());
        assertEquals(1, service.listarPorStatus(FolhaPagamento.StatusFolha.PROCESSANDO).size());
    }

    @Test
    void deveCriarFolhaFuncionario() {
        UUID funcId = UUID.randomUUID();
        YearMonth mes = YearMonth.of(2026, 12);
        when(folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(funcId, "2026-12")).thenReturn(false);
        FolhaPagamento calculada = new FolhaPagamento();
        when(calculoFolhaService.calcularFolha(funcId, mes)).thenReturn(calculada);
        when(folhaPagamentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FolhaPagamento criada = service.criarFolhaFuncionario(funcId, mes);

        assertEquals(FolhaPagamento.StatusFolha.PROCESSANDO, criada.getStatus());
        verify(folhaPagamentoRepository).save(calculada);
    }

    @Test
    void naoDeveCriarFolhaDuplicada() {
        UUID funcId = UUID.randomUUID();
        when(folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(funcId, "2026-12")).thenReturn(true);
        assertThrows(RuntimeException.class, () -> service.criarFolhaFuncionario(funcId, YearMonth.of(2026, 12)));
    }

    @Test
    void deveGerarFolhaEmLoteIsolandoErros() {
        Funcionario f1 = new Funcionario();
        f1.setId(UUID.randomUUID());
        Funcionario f2 = new Funcionario();
        f2.setId(UUID.randomUUID());
        when(funcionarioRepository.findAll()).thenReturn(List.of(f1, f2));
        when(folhaPagamentoRepository.existsByFuncionarioIdAndAnoMes(any(), eq("2026-12"))).thenReturn(false);
        FolhaPagamento calc = new FolhaPagamento();
        when(calculoFolhaService.calcularFolha(eq(f1.getId()), any())).thenThrow(new RuntimeException("falha"));
        when(calculoFolhaService.calcularFolha(eq(f2.getId()), any())).thenReturn(calc);
        when(folhaPagamentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.gerarFolhaEmLote(YearMonth.of(2026, 12));

        verify(folhaPagamentoRepository, times(1)).save(any());
    }

    @Test
    void deveProcessarFolha() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));
        when(folhaPagamentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FolhaPagamento processada = service.processarFolha(id, 2);

        assertEquals(FolhaPagamento.StatusFolha.PROCESSADA, processada.getStatus());
        assertEquals(LocalDate.now(), processada.getDataProcessamento());
        verify(calculoFolhaService).calcularINSS(folha);
        verify(calculoFolhaService).calcularIRRF(folha, 2);
        verify(calculoFolhaService).calcularFGTS(folha);
    }

    @Test
    void deveAdicionarProventos() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));
        when(folhaPagamentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.adicionarProvento(id, "horas_extras", new BigDecimal("100"));
        service.adicionarProvento(id, "adicional_noturno", new BigDecimal("50"));
        service.adicionarProvento(id, "comissoes", new BigDecimal("30"));
        service.adicionarProvento(id, "bonus", new BigDecimal("10"));
        service.adicionarProvento(id, "ferias", new BigDecimal("20"));
        service.adicionarProvento(id, "decimo_terceiro", new BigDecimal("40"));
        service.adicionarProvento(id, "outros_proventos", new BigDecimal("5"));

        assertEquals(new BigDecimal("100"), folha.getHorasExtras());
        assertEquals(new BigDecimal("50"), folha.getAdicionalNoturno());
        assertEquals(new BigDecimal("30"), folha.getComissoes());
        assertEquals(new BigDecimal("10"), folha.getBonus());
        assertEquals(new BigDecimal("20"), folha.getFerias());
        assertEquals(new BigDecimal("40"), folha.getDecimoTerceiro());
        assertEquals(new BigDecimal("5"), folha.getOutrosProventos());
    }

    @Test
    void deveAdicionarDescontos() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));
        when(folhaPagamentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.adicionarDesconto(id, "vale_transporte", new BigDecimal("100"));
        service.adicionarDesconto(id, "vale_refeicao", new BigDecimal("50"));
        service.adicionarDesconto(id, "plano_saude", new BigDecimal("30"));
        service.adicionarDesconto(id, "outros_descontos", new BigDecimal("10"));

        assertEquals(new BigDecimal("100"), folha.getValeTransporte());
        assertEquals(new BigDecimal("50"), folha.getValeRefeicao());
        assertEquals(new BigDecimal("30"), folha.getPlanoSaude());
        assertEquals(new BigDecimal("10"), folha.getOutrosDescontos());
    }

    @Test
    void naoDeveAlterarFolhaPaga() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        folha.setStatus(FolhaPagamento.StatusFolha.PAGA);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));

        assertThrows(RuntimeException.class, () -> service.adicionarProvento(id, "bonus", BigDecimal.TEN));
        assertThrows(RuntimeException.class, () -> service.adicionarDesconto(id, "vale_transporte", BigDecimal.TEN));
    }

    @Test
    void devePagarFolha() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSADA);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));
        when(folhaPagamentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FolhaPagamento paga = service.pagarFolha(id, "001", "0001", "12345-6");

        assertEquals(FolhaPagamento.StatusFolha.PAGA, paga.getStatus());
        assertEquals(LocalDate.now(), paga.getDataPagamento());
        assertEquals("001", paga.getBancoPagamento());
    }

    @Test
    void deveCalcularTotalFolha() {
        when(folhaPagamentoRepository.sumTotalPagoNoMes("2026-12")).thenReturn(1500.0);
        assertEquals(BigDecimal.valueOf(1500.0), service.calcularTotalFolha(YearMonth.of(2026, 12)));
        when(folhaPagamentoRepository.sumTotalPagoNoMes("2026-11")).thenReturn(null);
        assertEquals(BigDecimal.ZERO, service.calcularTotalFolha(YearMonth.of(2026, 11)));
    }

    @Test
    void deveAplicarComissoesNaFolha() {
        UUID funcId = UUID.randomUUID();
        ApuracaoComissaoResponse.ApuracaoPorFuncionario item = ApuracaoComissaoResponse.ApuracaoPorFuncionario.builder()
                .funcionarioId(funcId)
                .totalComissoes(new BigDecimal("200"))
                .build();
        ApuracaoComissaoResponse apuracao = ApuracaoComissaoResponse.builder()
                .mesReferencia("2026-12")
                .totalGeralComissoes(new BigDecimal("200"))
                .funcionarios(List.of(item))
                .build();
        when(comissaoService.apurarComissoesMes("2026-12")).thenReturn(apuracao);

        FolhaPagamento folha = new FolhaPagamento();
        folha.setFuncionarioId(funcId);
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSADA);
        when(folhaPagamentoRepository.findByFuncionarioEAnoMes(funcId, "2026-12")).thenReturn(folha);
        when(folhaPagamentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        int aplicadas = service.aplicarComissoesNaFolha("2026-12");

        assertEquals(1, aplicadas);
        assertEquals(new BigDecimal("200"), folha.getComissoes());
    }

    @Test
    void deveContarProcessandoEDeletar() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        when(folhaPagamentoRepository.countProcessandoNoMes("2026-12")).thenReturn(3L);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));

        assertEquals(3L, service.contarProcessandoNoMes(YearMonth.of(2026, 12)));
        service.deletar(id);
        verify(folhaPagamentoRepository).delete(folha);
    }

    @Test
    void deveValidarStatusAoProcessarEPagar() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSADA);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));
        assertThrows(RuntimeException.class, () -> service.processarFolha(id, 0));

        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        assertThrows(RuntimeException.class, () -> service.pagarFolha(id, "001", "0001", "123"));
    }

    @Test
    void deveRejeitarTipoInvalido() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSANDO);
        when(folhaPagamentoRepository.findById(id)).thenReturn(Optional.of(folha));

        assertThrows(RuntimeException.class, () -> service.adicionarProvento(id, "invalido", BigDecimal.TEN));
        assertThrows(RuntimeException.class, () -> service.adicionarDesconto(id, "invalido", BigDecimal.TEN));
    }

    @Test
    void aplicarComissoesNaFolha_ignoraFolhaInexistenteOuPaga() {
        UUID funcSemFolha = UUID.randomUUID();
        UUID funcPaga = UUID.randomUUID();
        ApuracaoComissaoResponse.ApuracaoPorFuncionario item1 = ApuracaoComissaoResponse.ApuracaoPorFuncionario.builder()
                .funcionarioId(funcSemFolha).totalComissoes(new BigDecimal("100")).build();
        ApuracaoComissaoResponse.ApuracaoPorFuncionario item2 = ApuracaoComissaoResponse.ApuracaoPorFuncionario.builder()
                .funcionarioId(funcPaga).totalComissoes(new BigDecimal("50")).build();
        ApuracaoComissaoResponse apuracao = ApuracaoComissaoResponse.builder()
                .mesReferencia("2026-12")
                .totalGeralComissoes(new BigDecimal("150"))
                .funcionarios(List.of(item1, item2))
                .build();
        when(comissaoService.apurarComissoesMes("2026-12")).thenReturn(apuracao);
        when(folhaPagamentoRepository.findByFuncionarioEAnoMes(funcSemFolha, "2026-12")).thenReturn(null);
        FolhaPagamento paga = new FolhaPagamento();
        paga.setStatus(FolhaPagamento.StatusFolha.PAGA);
        when(folhaPagamentoRepository.findByFuncionarioEAnoMes(funcPaga, "2026-12")).thenReturn(paga);

        int aplicadas = service.aplicarComissoesNaFolha("2026-12");

        assertEquals(0, aplicadas);
        verify(folhaPagamentoRepository, never()).save(any());
    }

    @Test
    void deveBuscarPorFuncionarioEMes() {
        UUID funcId = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        when(folhaPagamentoRepository.findByFuncionarioEAnoMes(funcId, "2026-12")).thenReturn(folha);
        assertSame(folha, service.buscarPorFuncionarioEMes(funcId, YearMonth.of(2026, 12)));
    }
}
