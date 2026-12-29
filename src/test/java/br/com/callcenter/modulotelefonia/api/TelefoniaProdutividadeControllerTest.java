package br.com.callcenter.modulotelefonia.api;

import br.com.callcenter.modulotelefonia.api.dto.*;
import br.com.callcenter.modulotelefonia.application.TelefoniaProdutividadeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelefoniaProdutividadeControllerTest {

    @Mock private TelefoniaProdutividadeService service;
    @InjectMocks private TelefoniaProdutividadeController controller;

    @Test
    void consultas() {
        LocalDateTime ini = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 1, 2, 0, 0);
        when(service.listarSessoes(ini, fim)).thenReturn(List.of());
        when(service.listarPausas(ini, fim)).thenReturn(List.of());
        when(service.listarChamadas(ini, fim)).thenReturn(List.of());
        when(service.indicadores(ini, fim)).thenReturn(null);
        when(service.resumoProdutividadePorAgente(ini, fim)).thenReturn(List.of());
        when(service.resumoNr17(ini, fim)).thenReturn(List.of());

        assertEquals(200, controller.sessoes(ini, fim).getStatusCode().value());
        assertEquals(200, controller.pausas(ini, fim).getStatusCode().value());
        assertEquals(200, controller.chamadas(ini, fim).getStatusCode().value());
        assertEquals(200, controller.indicadores(ini, fim).getStatusCode().value());
        assertEquals(200, controller.produtividadeAgentes(ini, fim).getStatusCode().value());
        assertEquals(200, controller.nr17Resumo(ini, fim).getStatusCode().value());

        verify(service).listarSessoes(ini, fim);
        verify(service).listarPausas(ini, fim);
        verify(service).listarChamadas(ini, fim);
        verify(service).indicadores(ini, fim);
        verify(service).resumoProdutividadePorAgente(ini, fim);
        verify(service).resumoNr17(ini, fim);
    }

    @Test
    void sincronizacoes() {
        LocalDateTime ini = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 1, 2, 0, 0);
        assertEquals(200, controller.syncSessoes(ini, fim).getStatusCode().value());
        assertEquals(200, controller.syncPausas(ini, fim).getStatusCode().value());
        assertEquals(200, controller.syncChamadas(ini, fim).getStatusCode().value());
        verify(service).sincronizarSessoes(ini, fim);
        verify(service).sincronizarPausas(ini, fim);
        verify(service).sincronizarChamadas(ini, fim);
    }

    @Test
    void registrosManuaisEVinculo() {
        DiscadorSessaoRequest sessao = new DiscadorSessaoRequest("s1", "a1", "Ana", null, null, null, null, null);
        DiscadorPausaRequest pausa = new DiscadorPausaRequest("p1", "a1", "Ana", null, "PAUSA", null, null, null);
        DiscadorChamadaRequest chamada = new DiscadorChamadaRequest("c1", "a1", "Ana", null, null, "IN", null, null, null, null, null, null);
        DiscadorAgenteFuncionarioRequest vinculo = new DiscadorAgenteFuncionarioRequest("DISCADOR", "a1", "Ana", null, true, null);

        assertEquals(200, controller.registrarSessao(sessao).getStatusCode().value());
        assertEquals(200, controller.registrarPausa(pausa).getStatusCode().value());
        assertEquals(200, controller.registrarChamada(chamada).getStatusCode().value());
        assertEquals(200, controller.vincularAgente(vinculo).getStatusCode().value());

        verify(service).registrarSessaoManual(sessao);
        verify(service).registrarPausaManual(pausa);
        verify(service).registrarChamadaManual(chamada);
        verify(service).vincularAgente(vinculo);
    }

    @Test
    void conciliacaoPonto() {
        UUID func = UUID.randomUUID();
        LocalDate ini = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 1, 31);
        when(service.conciliarPonto(func, ini, fim)).thenReturn(List.of());
        assertEquals(200, controller.conciliarPonto(func, ini, fim).getStatusCode().value());
    }
}
