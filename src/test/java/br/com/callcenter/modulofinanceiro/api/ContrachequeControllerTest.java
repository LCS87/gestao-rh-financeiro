package br.com.callcenter.modulofinanceiro.api;

import br.com.callcenter.modulofinanceiro.application.ContrachequeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContrachequeControllerTest {

    @Mock private ContrachequeService service;
    @InjectMocks private ContrachequeController controller;

    @Test
    void gerarPdfInlineEErro() throws Exception {
        UUID folhaId = UUID.randomUUID();
        when(service.gerarContracheque(folhaId)).thenReturn(new byte[]{1, 2, 3});

        var pdf = controller.gerarContrachequePdf(folhaId);
        assertEquals(200, pdf.getStatusCode().value());
        assertEquals(MediaType.APPLICATION_PDF, pdf.getHeaders().getContentType());
        assertTrue(pdf.getHeaders().getFirst("Content-Disposition").contains("contracheque_"));
        assertEquals(3, pdf.getBody().contentLength());

        var inline = controller.visualizarContrachequePdf(folhaId);
        assertEquals(200, inline.getStatusCode().value());
        assertTrue(inline.getHeaders().getFirst("Content-Disposition").startsWith("inline"));

        when(service.gerarContracheque(folhaId)).thenThrow(new RuntimeException("falhou"));
        assertEquals(500, controller.gerarContrachequePdf(folhaId).getStatusCode().value());
        assertEquals(500, controller.visualizarContrachequePdf(folhaId).getStatusCode().value());
    }

    @Test
    void listarPorMesEFiltrarFuncionario() throws Exception {
        UUID funcionarioId = UUID.randomUUID();
        Map<String, Object> outro = Map.of("funcionarioId", UUID.randomUUID());
        Map<String, Object> alvo = Map.of("funcionarioId", funcionarioId, "nome", "Ana");
        when(service.listarContrachequesPorMes("2026-01")).thenReturn(List.of(outro, alvo));

        assertEquals(2, controller.listarContrachequesPorMes("2026-01").getBody().size());
        var filtrado = controller.listarContrachequesFuncionarioPorMes(funcionarioId, "2026-01").getBody();
        assertEquals(1, filtrado.size());
        assertEquals("Ana", filtrado.get(0).get("nome"));
    }
}
