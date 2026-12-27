package br.com.callcenter.modulorh.api.controller;

import br.com.callcenter.modulorh.api.dto.CicloAvaliacaoDTO;
import br.com.callcenter.modulorh.domain.entity.CicloAvaliacao;
import br.com.callcenter.modulorh.domain.service.CicloAvaliacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CicloAvaliacaoControllerTest {

    @Mock private CicloAvaliacaoService service;
    @InjectMocks private CicloAvaliacaoController controller;

    private CicloAvaliacaoDTO dto() {
        CicloAvaliacaoDTO d = new CicloAvaliacaoDTO();
        d.setNome("C1"); d.setDescricao("d"); d.setAnoReferencia(2026); d.setPeriodoReferencia(1);
        d.setDataInicio(LocalDate.now()); d.setDataFim(LocalDate.now().plusDays(10));
        d.setDataInicioAutoavaliacao(LocalDate.now()); d.setDataFimAutoavaliacao(LocalDate.now().plusDays(2));
        d.setDataInicioAvaliacaoGestor(LocalDate.now().plusDays(3)); d.setDataFimAvaliacaoGestor(LocalDate.now().plusDays(6));
        d.setDataInicioFeedback(LocalDate.now().plusDays(7)); d.setDataFimFeedback(LocalDate.now().plusDays(9));
        d.setAtivo(true);
        return d;
    }

    @Test
    void listarEBuscar() {
        when(service.listarCiclosAtivos()).thenReturn(List.of(new CicloAvaliacao()));
        assertEquals(1, controller.listarCiclosAtivos().getBody().size());

        UUID id = UUID.randomUUID();
        when(service.buscarPorId(id)).thenReturn(Optional.of(new CicloAvaliacao()));
        assertEquals(200, controller.buscarCicloPorId(id).getStatusCode().value());
        when(service.buscarPorId(id)).thenReturn(Optional.empty());
        assertEquals(404, controller.buscarCicloPorId(id).getStatusCode().value());
    }

    @Test
    void criar_sucessoEConflito() {
        when(service.criarCiclo(any())).thenReturn(new CicloAvaliacao());
        assertEquals(201, controller.criarCiclo(dto()).getStatusCode().value());

        when(service.criarCiclo(any())).thenThrow(new IllegalArgumentException("duplicado"));
        assertEquals(409, controller.criarCiclo(dto()).getStatusCode().value());
    }

    @Test
    void atualizar_fluxos() {
        UUID id = UUID.randomUUID();
        when(service.atualizarCiclo(eq(id), any())).thenReturn(new CicloAvaliacao());
        assertEquals(200, controller.atualizarCiclo(id, dto()).getStatusCode().value());

        when(service.atualizarCiclo(eq(id), any())).thenThrow(new IllegalArgumentException("não encontrado"));
        assertEquals(404, controller.atualizarCiclo(id, dto()).getStatusCode().value());

        when(service.atualizarCiclo(eq(id), any())).thenThrow(new IllegalArgumentException("já concluído"));
        assertEquals(409, controller.atualizarCiclo(id, dto()).getStatusCode().value());

        when(service.atualizarCiclo(eq(id), any())).thenThrow(new IllegalArgumentException("outra coisa"));
        assertEquals(400, controller.atualizarCiclo(id, dto()).getStatusCode().value());
    }

    @Test
    void desativar_fluxos() {
        UUID id = UUID.randomUUID();
        assertEquals(204, controller.desativarCiclo(id).getStatusCode().value());

        doThrow(new IllegalArgumentException("em andamento")).when(service).desativarCiclo(id);
        assertEquals(400, controller.desativarCiclo(id).getStatusCode().value());

        doThrow(new IllegalArgumentException("não encontrado")).when(service).desativarCiclo(id);
        assertEquals(404, controller.desativarCiclo(id).getStatusCode().value());
    }

    @Test
    void iniciarEConcluir_sucesso() {
        UUID id = UUID.randomUUID();
        when(service.iniciarCiclo(id)).thenReturn(new CicloAvaliacao());
        assertEquals(200, controller.iniciarCiclo(id).getStatusCode().value());
        when(service.concluirCiclo(id)).thenReturn(new CicloAvaliacao());
        assertEquals(200, controller.concluirCiclo(id).getStatusCode().value());
    }

    @Test
    void listarEmAndamentoEAno() {
        when(service.listarCiclosEmAndamento()).thenReturn(List.of(new CicloAvaliacao()));
        when(service.listarCiclosDoAno(2026)).thenReturn(List.of(new CicloAvaliacao()));
        assertEquals(1, controller.listarCiclosEmAndamento().getBody().size());
        assertEquals(1, controller.listarCiclosDoAno(2026).getBody().size());
    }
}
