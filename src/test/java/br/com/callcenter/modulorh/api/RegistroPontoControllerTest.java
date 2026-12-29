package br.com.callcenter.modulorh.api;

import br.com.callcenter.modulorh.api.dto.PausaNR17Request;
import br.com.callcenter.modulorh.api.dto.RegistroPontoDto;
import br.com.callcenter.modulorh.application.AfdService;
import br.com.callcenter.modulorh.application.CalculoHorasService;
import br.com.callcenter.modulorh.application.RegistroPontoService;
import br.com.callcenter.modulorh.domain.entity.RegistroPonto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistroPontoControllerTest {

    @Mock private RegistroPontoService registroPontoService;
    @Mock private CalculoHorasService calculoHorasService;
    @Mock private AfdService afdService;
    @InjectMocks private RegistroPontoController controller;

    @Test
    void listarCalcularHorasECombos() {
        UUID funcionarioId = UUID.randomUUID();
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 1, 31);
        List<RegistroPonto> registros = List.of(new RegistroPonto());
        when(registroPontoService.listarPorFuncionarioEPeriodo(funcionarioId, inicio, fim)).thenReturn(registros);
        assertEquals(1, controller.listarPorFuncionarioEPeriodo(funcionarioId, inicio, fim).getBody().size());

        when(calculoHorasService.calcular(registros)).thenReturn(new CalculoHorasService.ResumoHoras(8, 2, 10));
        var horas = controller.calcularHoras(funcionarioId, inicio, fim).getBody();
        assertEquals(8.0, horas.get("horasNormais"));
        assertEquals(2.0, horas.get("horasExtras"));
        assertEquals(10.0, horas.get("totalHoras"));

        when(calculoHorasService.calcularDetalhado(registros))
                .thenReturn(new CalculoHorasService.ResumoHorasDetalhado(8, 1, 1, 10));
        var detalhado = controller.calcularHorasDetalhado(funcionarioId, inicio, fim).getBody();
        assertEquals(1.0, detalhado.get("horasExtras50"));
        assertEquals(1.0, detalhado.get("horasExtras100"));
        assertEquals(10.0, detalhado.get("totalHoras"));
    }

    @Test
    void registrarEntradaSaidaIntervaloESalvar() {
        UUID funcionarioId = UUID.randomUUID();
        LocalDate data = LocalDate.of(2026, 2, 2);
        RegistroPonto ponto = new RegistroPonto();

        when(registroPontoService.registrarEntrada(funcionarioId, data)).thenReturn(ponto);
        assertEquals(ponto, controller.registrarEntrada(funcionarioId, data).getBody());

        when(registroPontoService.registrarSaida(funcionarioId, data)).thenReturn(ponto);
        assertEquals(ponto, controller.registrarSaida(funcionarioId, data).getBody());

        when(registroPontoService.registrarIntervalo(funcionarioId, data, true)).thenReturn(ponto);
        assertEquals(ponto, controller.registrarIntervalo(funcionarioId, data, true).getBody());

        RegistroPontoDto dto = new RegistroPontoDto();
        dto.setFuncionarioId(funcionarioId);
        dto.setData(data);
        dto.setHoraEntrada(LocalTime.of(8, 0));
        when(registroPontoService.salvarCompleto(dto)).thenReturn(ponto);
        assertEquals(ponto, controller.salvar(dto).getBody());
    }

    @Test
    void pausaNr17_criaEntradaESalvaTags() {
        UUID funcionarioId = UUID.randomUUID();
        LocalDate hoje = LocalDate.now();

        when(registroPontoService.buscarOpcionalPorFuncionarioEData(funcionarioId, hoje)).thenReturn(null);
        RegistroPonto criado = new RegistroPonto();
        when(registroPontoService.registrarEntrada(funcionarioId, hoje)).thenReturn(criado);
        when(registroPontoService.salvarCompletoParaAjuste(criado)).thenReturn(criado);

        ResponseEntity<RegistroPonto> resposta = controller.registrarPausaNR17(
                new PausaNR17Request(funcionarioId, PausaNR17Request.TipoPausa.DESCANSO_10MIN, null));
        assertEquals(200, resposta.getStatusCode().value());
        assertTrue(resposta.getBody().getObservacoes().contains("pausa-descanso 10min"));

        RegistroPonto existente = new RegistroPonto();
        existente.setObservacoes("obs");
        when(registroPontoService.buscarOpcionalPorFuncionarioEData(funcionarioId, hoje)).thenReturn(existente);
        when(registroPontoService.salvarCompletoParaAjuste(existente)).thenReturn(existente);
        ResponseEntity<RegistroPonto> resposta2 = controller.registrarPausaNR17(
                new PausaNR17Request(funcionarioId, PausaNR17Request.TipoPausa.LANCHE_20MIN, "extra"));
        assertTrue(resposta2.getBody().getObservacoes().contains("pausa-lanche 20min] extra"));
        assertTrue(resposta2.getBody().getObservacoes().startsWith("obs | "));
    }

    @Test
    void exportarAfd() {
        UUID funcionarioId = UUID.randomUUID();
        LocalDate inicio = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 1, 31);
        when(registroPontoService.listarPorFuncionarioEPeriodo(funcionarioId, inicio, fim)).thenReturn(List.of());
        when(registroPontoService.nomeFuncionario(funcionarioId)).thenReturn("Ana");
        when(afdService.gerarAfd(anyList(), eq("Ana"), eq(funcionarioId.toString()), eq("123")))
                .thenReturn("AFD");
        var resposta = controller.exportarAfd(funcionarioId, inicio, fim, "123");
        assertEquals("AFD", resposta.getBody());
        assertTrue(resposta.getHeaders().getFirst("Content-Disposition").contains("afd_"));
    }
}
