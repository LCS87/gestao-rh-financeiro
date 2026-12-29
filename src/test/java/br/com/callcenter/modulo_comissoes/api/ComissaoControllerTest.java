package br.com.callcenter.modulo_comissoes.api;

import br.com.callcenter.modulo_comissoes.api.dto.ApuracaoComissaoResponse;
import br.com.callcenter.modulo_comissoes.api.dto.SimulacaoComissaoRequest;
import br.com.callcenter.modulo_comissoes.application.ComissaoService;
import br.com.callcenter.modulo_comissoes.domain.entity.Meta;
import br.com.callcenter.modulo_comissoes.domain.entity.RegraComissao;
import br.com.callcenter.modulo_comissoes.domain.entity.VendaComissao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComissaoControllerTest {

    @Mock private ComissaoService service;
    @InjectMocks private ComissaoController controller;

    @Test
    void regras() {
        UUID id = UUID.randomUUID();
        RegraComissao regra = new RegraComissao();
        when(service.listarRegrasAtivas()).thenReturn(List.of(regra));
        assertEquals(1, controller.listarRegrasAtivas().getBody().size());

        when(service.buscarRegraPorId(id)).thenReturn(regra);
        assertEquals(regra, controller.buscarRegraPorId(id).getBody());

        RegraComissao nova = new RegraComissao();
        when(service.criarRegra(nova)).thenReturn(regra);
        assertEquals(regra, controller.criarRegra(nova).getBody());

        when(service.atualizarRegra(id, nova)).thenReturn(regra);
        assertEquals(regra, controller.atualizarRegra(id, nova).getBody());

        assertEquals(204, controller.desativarRegra(id).getStatusCode().value());
        verify(service).desativarRegra(id);
    }

    @Test
    void calculoEPagamento() {
        UUID vendaId = UUID.randomUUID();
        UUID regraId = UUID.randomUUID();
        UUID vendaComissaoId = UUID.randomUUID();
        VendaComissao vendaComissao = new VendaComissao();

        when(service.calcularComissaoVenda(vendaId, regraId)).thenReturn(vendaComissao);
        assertEquals(vendaComissao, controller.calcularComissaoVenda(vendaId, regraId).getBody());

        assertEquals(204, controller.pagarComissao(vendaComissaoId).getStatusCode().value());
        verify(service).pagarComissao(vendaComissaoId);

        SimulacaoComissaoRequest request = new SimulacaoComissaoRequest();
        request.setValorVenda(new BigDecimal("1000"));
        request.setPercentualMeta(new BigDecimal("120"));
        when(service.simularComissao(regraId, new BigDecimal("1000"), new BigDecimal("120")))
                .thenReturn(new BigDecimal("50"));
        assertEquals(new BigDecimal("50"), controller.simularComissao(regraId, request).getBody());
    }

    @Test
    void apuracaoEPagarFolha() {
        ApuracaoComissaoResponse response = new ApuracaoComissaoResponse();
        when(service.apurarComissoesMes("2026-01")).thenReturn(response);
        assertEquals(response, controller.apurarComissoesMes("2026-01").getBody());

        when(service.aplicarComissoesNaFolha("2026-01")).thenReturn(3);
        String body = controller.aplicarComissoesNaFolha("2026-01").getBody();
        assertTrue(body.contains("3"));
        assertTrue(body.contains("2026-01"));
    }

    @Test
    void metasERanking() {
        UUID funcionarioId = UUID.randomUUID();
        UUID metaId = UUID.randomUUID();
        Meta meta = new Meta();

        when(service.listarMetasFuncionario(funcionarioId)).thenReturn(List.of(meta));
        assertEquals(1, controller.listarMetasFuncionario(funcionarioId).getBody().size());

        when(service.criarMeta(meta)).thenReturn(meta);
        assertEquals(meta, controller.criarMeta(meta).getBody());

        when(service.atualizarValorMeta(metaId, new BigDecimal("10"))).thenReturn(meta);
        assertEquals(meta, controller.atualizarValorMeta(metaId, new BigDecimal("10")).getBody());

        when(service.concluirMeta(metaId)).thenReturn(meta);
        assertEquals(meta, controller.concluirMeta(metaId).getBody());

        List<ComissaoService.RankingVendedor> ranking = List.of(
                new ComissaoService.RankingVendedor(funcionarioId, "Ana", BigDecimal.TEN, BigDecimal.ONE));
        when(service.getRankingVendedores(30)).thenReturn(ranking);
        assertEquals(1, controller.getRankingVendedores(30).getBody().size());
    }
}
