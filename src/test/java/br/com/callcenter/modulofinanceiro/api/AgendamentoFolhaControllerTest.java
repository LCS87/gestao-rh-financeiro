package br.com.callcenter.modulofinanceiro.api;

import br.com.callcenter.modulofinanceiro.application.AgendamentoFolhaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendamentoFolhaControllerTest {

    @Mock private AgendamentoFolhaService service;
    @InjectMocks private AgendamentoFolhaController controller;

    @Test
    void gerarEProcessarFolhas() {
        var r1 = controller.gerarFolhasParaMes("2026-02");
        assertEquals(HttpStatus.OK, r1.getStatusCode());
        assertEquals("2026-02", r1.getBody().get("periodo"));
        assertTrue(String.valueOf(r1.getBody().get("message")).contains("2026-02"));
        verify(service).gerarFolhasParaMes(YearMonth.of(2026, 2));

        var r2 = controller.processarFolhasPendentes("2026-03");
        assertEquals(HttpStatus.OK, r2.getStatusCode());
        assertEquals("2026-03", r2.getBody().get("periodo"));
        verify(service).processarFolhasPendentesDoMes(YearMonth.of(2026, 3));
    }

    @Test
    void resumos() {
        when(service.obterResumoPeriodo(any())).thenReturn(null);
        assertEquals(HttpStatus.OK, controller.obterResumo("2026-04").getStatusCode());
        verify(service).obterResumoPeriodo(YearMonth.of(2026, 4));

        assertEquals(HttpStatus.OK, controller.obterResumoMesAtual().getStatusCode());
        verify(service).obterResumoPeriodo(YearMonth.now());

        assertEquals(HttpStatus.OK, controller.obterResumoMesAnterior().getStatusCode());
        verify(service).obterResumoPeriodo(YearMonth.now().minusMonths(1));
    }
}
