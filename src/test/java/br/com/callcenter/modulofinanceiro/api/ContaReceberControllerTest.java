package br.com.callcenter.modulofinanceiro.api;

import br.com.callcenter.modulofinanceiro.application.ContaReceberService;
import br.com.callcenter.modulofinanceiro.domain.entity.ContaReceber;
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
class ContaReceberControllerTest {

    @Mock private ContaReceberService service;
    @InjectMocks private ContaReceberController controller;

    @Test
    void consultas() {
        UUID id = UUID.randomUUID();
        ContaReceber conta = new ContaReceber();
        LocalDate hoje = LocalDate.now();
        when(service.listarTodas()).thenReturn(List.of(conta));
        when(service.buscarPorId(id)).thenReturn(conta);
        when(service.listarPorStatus(ContaReceber.StatusConta.PENDENTE)).thenReturn(List.of(conta));
        when(service.listarPorCategoria(ContaReceber.CategoriaReceita.SERVICOS_CALL_CENTER)).thenReturn(List.of(conta));
        when(service.listarPorVencimento(hoje, hoje.plusDays(30))).thenReturn(List.of(conta));
        when(service.listarVencidas()).thenReturn(List.of(conta));
        when(service.listarAVencerNoPeriodo(30)).thenReturn(List.of(conta));
        when(service.buscarPorCliente("ACME")).thenReturn(List.of(conta));

        assertEquals(1, controller.listarTodas().getBody().size());
        assertEquals(conta, controller.buscarPorId(id).getBody());
        assertEquals(1, controller.listarPorStatus(ContaReceber.StatusConta.PENDENTE).getBody().size());
        assertEquals(1, controller.listarPorCategoria(ContaReceber.CategoriaReceita.SERVICOS_CALL_CENTER).getBody().size());
        assertEquals(1, controller.listarPorVencimento(hoje, hoje.plusDays(30)).getBody().size());
        assertEquals(1, controller.listarVencidas().getBody().size());
        assertEquals(1, controller.listarAVencer(30).getBody().size());
        assertEquals(1, controller.buscarPorCliente("ACME").getBody().size());
    }

    @Test
    void resumoECrud() {
        UUID id = UUID.randomUUID();
        ContaReceber conta = new ContaReceber();
        when(service.calcularTotalPendente()).thenReturn(200.0);
        when(service.contarVencimentosHoje()).thenReturn(3L);
        var resumo = controller.getResumo().getBody();
        assertTrue(resumo.toString().contains("200"));

        when(service.criar(conta)).thenReturn(conta);
        assertEquals(201, controller.criar(conta).getStatusCode().value());

        when(service.atualizar(id, conta)).thenReturn(conta);
        assertEquals(conta, controller.atualizar(id, conta).getBody());

        when(service.receber(id, new BigDecimal("10"))).thenReturn(conta);
        assertEquals(conta, controller.receber(id, new BigDecimal("10")).getBody());

        when(service.receberTotal(id)).thenReturn(conta);
        assertEquals(conta, controller.receberTotal(id).getBody());

        assertEquals(204, controller.cancelar(id).getStatusCode().value());
        verify(service).cancelar(id);
        assertEquals(204, controller.deletar(id).getStatusCode().value());
        verify(service).deletar(id);
    }
}
