package br.com.callcenter.modulofinanceiro.api;

import br.com.callcenter.modulofinanceiro.application.ContaPagarService;
import br.com.callcenter.modulofinanceiro.domain.entity.ContaPagar;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContaPagarControllerTest {

    @Mock private ContaPagarService service;
    @InjectMocks private ContaPagarController controller;

    @Test
    void consultas() {
        UUID id = UUID.randomUUID();
        ContaPagar conta = new ContaPagar();
        LocalDate hoje = LocalDate.now();
        when(service.listarTodas()).thenReturn(List.of(conta));
        when(service.buscarPorId(id)).thenReturn(conta);
        when(service.listarPorStatus(ContaPagar.StatusConta.PENDENTE)).thenReturn(List.of(conta));
        when(service.listarPorCategoria(ContaPagar.CategoriaConta.ALUGUEL)).thenReturn(List.of(conta));
        when(service.listarPorVencimento(hoje, hoje.plusDays(30))).thenReturn(List.of(conta));
        when(service.listarVencidas()).thenReturn(List.of(conta));
        when(service.listarAVencerNoPeriodo(30)).thenReturn(List.of(conta));
        when(service.buscarPorFornecedor("ACME")).thenReturn(List.of(conta));

        assertEquals(1, controller.listarTodas().getBody().size());
        assertEquals(conta, controller.buscarPorId(id).getBody());
        assertEquals(1, controller.listarPorStatus(ContaPagar.StatusConta.PENDENTE).getBody().size());
        assertEquals(1, controller.listarPorCategoria(ContaPagar.CategoriaConta.ALUGUEL).getBody().size());
        assertEquals(1, controller.listarPorVencimento(hoje, hoje.plusDays(30)).getBody().size());
        assertEquals(1, controller.listarVencidas().getBody().size());
        assertEquals(1, controller.listarAVencer(30).getBody().size());
        assertEquals(1, controller.buscarPorFornecedor("ACME").getBody().size());
    }

    @Test
    void resumoECrud() {
        UUID id = UUID.randomUUID();
        ContaPagar conta = new ContaPagar();
        when(service.calcularTotalPendente()).thenReturn(new BigDecimal("100"));
        when(service.contarVencimentosHoje()).thenReturn(2L);
        var resumo = controller.getResumo().getBody();
        assertTrue(resumo.toString().contains("100"));

        when(service.criar(conta)).thenReturn(conta);
        var criada = controller.criar(conta);
        assertEquals(201, criada.getStatusCode().value());

        when(service.atualizar(id, conta)).thenReturn(conta);
        assertEquals(conta, controller.atualizar(id, conta).getBody());

        when(service.pagar(id, new BigDecimal("10"))).thenReturn(conta);
        assertEquals(conta, controller.pagar(id, new BigDecimal("10")).getBody());

        when(service.pagarTotal(id)).thenReturn(conta);
        assertEquals(conta, controller.pagarTotal(id).getBody());

        assertEquals(204, controller.cancelar(id).getStatusCode().value());
        verify(service).cancelar(id);

        assertEquals(204, controller.deletar(id).getStatusCode().value());
        verify(service).deletar(id);
    }
}
