package br.com.callcenter.modulo_comissoes.application;

import br.com.callcenter.modulo_comissoes.api.dto.ApuracaoComissaoResponse;
import br.com.callcenter.modulo_comissoes.domain.entity.*;
import br.com.callcenter.modulo_comissoes.domain.entity.TipoComissao;
import br.com.callcenter.modulo_comissoes.domain.repository.*;
import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.FolhaPagamentoRepository;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.domain.entity.Venda;
import br.com.callcenter.modulorh.infrastructure.repository.VendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComissaoServiceTest {

    @Mock private RegraComissaoRepository regraComissaoRepository;
    @Mock private MetaRepository metaRepository;
    @Mock private VendaComissaoRepository vendaComissaoRepository;
    @Mock private ComissaoPagaRepository comissaoPagaRepository;
    @Mock private MetaFuncionarioRepository metaFuncionarioRepository;
    @Mock private VendaRepository vendaRepository;
    @Mock private FolhaPagamentoRepository folhaRepository;

    @InjectMocks private ComissaoService service;

    private UUID regraId;
    private RegraComissao regra;

    @BeforeEach
    void setUp() {
        regraId = UUID.randomUUID();
        regra = new RegraComissao();
        regra.setId(regraId);
        regra.setNome("Regra A");
        regra.setTipoComissao(TipoComissao.PORCENTAGEM_VENDA);
        regra.setPorcentagem(new BigDecimal("10"));
        regra.setAtivo(true);
    }

    @Test
    void deveListarRegrasAtivas() {
        when(regraComissaoRepository.findByAtivoTrue()).thenReturn(List.of(regra));
        assertEquals(1, service.listarRegrasAtivas().size());
    }

    @Test
    void deveBuscarRegraPorId() {
        when(regraComissaoRepository.findById(regraId)).thenReturn(Optional.of(regra));
        assertEquals("Regra A", service.buscarRegraPorId(regraId).getNome());
    }

    @Test
    void deveLancarQuandoRegraNaoEncontrada() {
        when(regraComissaoRepository.findById(regraId)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.buscarRegraPorId(regraId));
    }

    @Test
    void deveCriarRegraComoAtiva() {
        RegraComissao nova = new RegraComissao();
        nova.setNome("Nova");
        when(regraComissaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        RegraComissao salva = service.criarRegra(nova);

        assertTrue(salva.getAtivo());
        verify(regraComissaoRepository).save(nova);
    }

    @Test
    void deveAtualizarRegra() {
        RegraComissao atualizada = new RegraComissao();
        atualizada.setNome("Atualizada");
        atualizada.setDescricao("desc");
        atualizada.setTipoComissao(TipoComissao.VALOR_FIXO);
        atualizada.setValorFixo(new BigDecimal("50"));
        when(regraComissaoRepository.findById(regraId)).thenReturn(Optional.of(regra));
        when(regraComissaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        RegraComissao result = service.atualizarRegra(regraId, atualizada);

        assertEquals("Atualizada", result.getNome());
        assertEquals(TipoComissao.VALOR_FIXO, result.getTipoComissao());
        assertEquals(new BigDecimal("50"), result.getValorFixo());
    }

    @Test
    void deveDesativarRegra() {
        when(regraComissaoRepository.findById(regraId)).thenReturn(Optional.of(regra));

        service.desativarRegra(regraId);

        assertFalse(regra.getAtivo());
        verify(regraComissaoRepository).save(regra);
    }

    @Test
    void deveCalcularComissaoVenda() {
        UUID vendaId = UUID.randomUUID();
        Venda venda = mock(Venda.class);
        Funcionario vendedor = new Funcionario();
        vendedor.setId(UUID.randomUUID());
        vendedor.setNome("Joao");
        when(venda.getValor()).thenReturn(new BigDecimal("1000"));
        when(venda.getVendedor()).thenReturn(vendedor);
        when(vendaRepository.findById(vendaId)).thenReturn(Optional.of(venda));
        when(regraComissaoRepository.findById(regraId)).thenReturn(Optional.of(regra));
        when(vendaComissaoRepository.save(any(VendaComissao.class))).thenAnswer(i -> i.getArgument(0));

        VendaComissao vc = service.calcularComissaoVenda(vendaId, regraId);

        assertEquals(new BigDecimal("100.00"), vc.getValorComissao());
        assertEquals(StatusPagamento.PENDENTE, vc.getStatusPagamento());
        assertEquals(vendedor, vc.getFuncionario());
    }

    @Test
    void deveSimularComissao() {
        when(regraComissaoRepository.findById(regraId)).thenReturn(Optional.of(regra));
        BigDecimal result = service.simularComissao(regraId, new BigDecimal("500"), null);
        assertEquals(new BigDecimal("50.00"), result);
    }

    @Test
    void simularComissaoDeveExigirValor() {
        when(regraComissaoRepository.findById(regraId)).thenReturn(Optional.of(regra));
        assertThrows(IllegalArgumentException.class, () -> service.simularComissao(regraId, null, null));
    }

    @Test
    void deveApurarComissoesMes() {
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        f.setNome("Maria");
        f.setDepartamentoId(UUID.randomUUID());

        VendaComissao vc = new VendaComissao();
        vc.setFuncionario(f);
        vc.setValorVenda(new BigDecimal("1000"));
        vc.setValorComissao(new BigDecimal("100"));

        when(vendaComissaoRepository.findByDataCriacaoBetween(any(), any())).thenReturn(List.of(vc));

        ApuracaoComissaoResponse resp = service.apurarComissoesMes("2026-12");

        assertEquals("2026-12", resp.getMesReferencia());
        assertEquals(1, resp.getFuncionarios().size());
        assertEquals(new BigDecimal("100"), resp.getTotalGeralComissoes());
    }

    @Test
    void deveAplicarComissoesNaFolha() {
        UUID funcId = UUID.randomUUID();
        Funcionario f = new Funcionario();
        f.setId(funcId);
        f.setNome("Ana");

        VendaComissao vc = new VendaComissao();
        vc.setFuncionario(f);
        vc.setValorVenda(new BigDecimal("1000"));
        vc.setValorComissao(new BigDecimal("100"));
        when(vendaComissaoRepository.findByDataCriacaoBetween(any(), any())).thenReturn(List.of(vc));

        FolhaPagamento folha = new FolhaPagamento();
        folha.setFuncionarioId(funcId);
        folha.setStatus(FolhaPagamento.StatusFolha.PROCESSADA);
        when(folhaRepository.findByAnoMes("2026-12")).thenReturn(List.of(folha));
        when(folhaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        int aplicadas = service.aplicarComissoesNaFolha("2026-12");

        assertEquals(1, aplicadas);
        assertEquals(new BigDecimal("100"), folha.getComissoes());
    }

    @Test
    void deveIgnorarFolhaPagaAoAplicarComissoes() {
        UUID funcId = UUID.randomUUID();
        Funcionario f = new Funcionario();
        f.setId(funcId);
        f.setNome("Ana");
        VendaComissao vc = new VendaComissao();
        vc.setFuncionario(f);
        vc.setValorVenda(new BigDecimal("1000"));
        vc.setValorComissao(new BigDecimal("100"));
        when(vendaComissaoRepository.findByDataCriacaoBetween(any(), any())).thenReturn(List.of(vc));

        FolhaPagamento folha = new FolhaPagamento();
        folha.setFuncionarioId(funcId);
        folha.setStatus(FolhaPagamento.StatusFolha.PAGA);
        when(folhaRepository.findByAnoMes("2026-12")).thenReturn(List.of(folha));

        int aplicadas = service.aplicarComissoesNaFolha("2026-12");

        assertEquals(0, aplicadas);
        verify(folhaRepository, never()).save(any());
    }

    @Test
    void devePagarComissao() {
        UUID vcId = UUID.randomUUID();
        VendaComissao vc = new VendaComissao();
        vc.setStatusPagamento(StatusPagamento.PENDENTE);
        when(vendaComissaoRepository.findById(vcId)).thenReturn(Optional.of(vc));
        when(vendaComissaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(comissaoPagaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.pagarComissao(vcId);

        assertTrue(vc.isPaga());
        verify(comissaoPagaRepository).save(any(ComissaoPaga.class));
    }

    @Test
    void deveLancarAoPagarComissaoJaPaga() {
        UUID vcId = UUID.randomUUID();
        VendaComissao vc = new VendaComissao();
        vc.setStatusPagamento(StatusPagamento.PAGO);
        when(vendaComissaoRepository.findById(vcId)).thenReturn(Optional.of(vc));

        assertThrows(IllegalArgumentException.class, () -> service.pagarComissao(vcId));
    }

    @Test
    void deveCriarMeta() {
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        Meta meta = new Meta();
        meta.setFuncionario(f);
        when(metaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Meta salva = service.criarMeta(meta);

        assertEquals(BigDecimal.ZERO, salva.getValorAlcancado());
    }

    @Test
    void deveAtualizarValorMeta() {
        UUID metaId = UUID.randomUUID();
        Meta meta = mock(Meta.class);
        when(metaRepository.findById(metaId)).thenReturn(Optional.of(meta));
        when(metaRepository.save(meta)).thenReturn(meta);

        service.atualizarValorMeta(metaId, new BigDecimal("500"));

        verify(meta).atualizarValorAlcancado(new BigDecimal("500"));
    }

    @Test
    void deveConcluirMeta() {
        UUID metaId = UUID.randomUUID();
        Meta meta = new Meta();
        when(metaRepository.findById(metaId)).thenReturn(Optional.of(meta));
        when(metaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Meta concluida = service.concluirMeta(metaId);

        assertEquals(StatusMeta.CONCLUIDA, concluida.getStatus());
        assertNotNull(concluida.getDataConclusao());
    }

    @Test
    void deveListarMetasFuncionario() {
        UUID funcId = UUID.randomUUID();
        when(metaRepository.findByFuncionarioId(funcId)).thenReturn(List.of(new Meta()));
        assertEquals(1, service.listarMetasFuncionario(funcId).size());
    }

    @Test
    void deveGerarRanking() {
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        f.setNome("Joao");
        VendaComissao vc = new VendaComissao();
        vc.setFuncionario(f);
        vc.setValorVenda(new BigDecimal("1000"));
        vc.setValorComissao(new BigDecimal("100"));
        when(vendaComissaoRepository.findAll()).thenReturn(List.of(vc));

        List<ComissaoService.RankingVendedor> ranking = service.getRankingVendedores(30);

        assertEquals(1, ranking.size());
        assertEquals("Joao", ranking.get(0).getNome());
    }
}
