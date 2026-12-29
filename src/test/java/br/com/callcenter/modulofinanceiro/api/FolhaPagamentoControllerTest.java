package br.com.callcenter.modulofinanceiro.api;

import br.com.callcenter.modulofinanceiro.application.FolhaPagamentoService;
import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FolhaPagamentoControllerTest {

    @Mock private FolhaPagamentoService service;
    @InjectMocks private FolhaPagamentoController controller;

    @Test
    void consultas() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        when(service.listarTodas()).thenReturn(List.of(folha));
        when(service.buscarPorId(id)).thenReturn(folha);
        when(service.listarPorFuncionario(id)).thenReturn(List.of(folha));
        when(service.listarPorMes(YearMonth.of(2026, 1))).thenReturn(List.of(folha));
        when(service.listarPorStatus(FolhaPagamento.StatusFolha.PROCESSANDO)).thenReturn(List.of(folha));
        when(service.buscarPorFuncionarioEMes(id, YearMonth.of(2026, 1))).thenReturn(folha);

        assertEquals(1, controller.listarTodas().getBody().size());
        assertEquals(folha, controller.buscarPorId(id).getBody());
        assertEquals(1, controller.listarPorFuncionario(id).getBody().size());
        assertEquals(1, controller.listarPorMes("2026-01").getBody().size());
        assertEquals(1, controller.listarPorStatus(FolhaPagamento.StatusFolha.PROCESSANDO).getBody().size());
        assertEquals(folha, controller.buscarPorFuncionarioEMes(id, "2026-01").getBody());
    }

    @Test
    void resumoECriacao() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        YearMonth mes = YearMonth.of(2026, 2);
        when(service.calcularTotalFolha(mes)).thenReturn(new BigDecimal("1000"));
        when(service.contarProcessandoNoMes(mes)).thenReturn(2L);
        var resumo = controller.getResumoMes("2026-02").getBody();
        assertEquals(new BigDecimal("1000"), resumo.get("totalFolha"));
        assertEquals(2L, resumo.get("processando"));

        when(service.criarFolhaFuncionario(id, mes)).thenReturn(folha);
        var criada = controller.criarFolhaFuncionario(id, "2026-02");
        assertEquals(201, criada.getStatusCode().value());
        assertEquals(folha, criada.getBody());

        assertEquals(201, controller.gerarFolhaEmLote("2026-02").getStatusCode().value());
        verify(service).gerarFolhaEmLote(mes);

        when(service.aplicarComissoesNaFolha("2026-02")).thenReturn(4);
        assertTrue(controller.aplicarComissoesNaFolha("2026-02").getBody().contains("4"));
    }

    @Test
    void processamentoEItens() {
        UUID id = UUID.randomUUID();
        FolhaPagamento folha = new FolhaPagamento();
        when(service.processarFolha(id, 2)).thenReturn(folha);
        assertEquals(folha, controller.processarFolha(id, 2).getBody());

        when(service.adicionarProvento(id, "Bonus", new BigDecimal("50"))).thenReturn(folha);
        assertEquals(folha, controller.adicionarProvento(id, "Bonus", new BigDecimal("50")).getBody());

        when(service.adicionarDesconto(id, "Falta", new BigDecimal("10"))).thenReturn(folha);
        assertEquals(folha, controller.adicionarDesconto(id, "Falta", new BigDecimal("10")).getBody());

        when(service.pagarFolha(id, "BB", "123", "456")).thenReturn(folha);
        assertEquals(folha, controller.pagarFolha(id, "BB", "123", "456").getBody());

        var deletar = controller.deletar(id);
        assertEquals(204, deletar.getStatusCode().value());
        verify(service).deletar(id);
    }
}
