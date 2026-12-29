package br.com.callcenter.modulorh.api;

import br.com.callcenter.modulorh.application.service.EngajamentoService;
import br.com.callcenter.modulorh.domain.entity.*;
import br.com.callcenter.modulorh.domain.enums.TipoPostagem;
import br.com.callcenter.modulorh.domain.enums.TipoReacao;
import br.com.callcenter.modulorh.domain.enums.TipoReconhecimento;
import br.com.callcenter.modulorh.domain.enums.VisibilidadePostagem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EngajamentoControllerTest {

    @Mock private EngajamentoService service;
    @InjectMocks private EngajamentoController controller;

    @Test
    void postagens() {
        UUID autorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        PostagemMural postagem = new PostagemMural();
        Page<PostagemMural> page = new PageImpl<>(List.of(postagem));

        when(service.criarPostagem(autorId, "conteudo", "titulo", TipoPostagem.PUBLICACAO, VisibilidadePostagem.PUBLICO))
                .thenReturn(postagem);
        assertEquals(postagem, controller.criarPostagem(autorId, "conteudo", "titulo",
                TipoPostagem.PUBLICACAO, VisibilidadePostagem.PUBLICO).getBody());

        when(service.listarPostagensAtivas(pageable)).thenReturn(page);
        assertEquals(1, controller.listarPostagensAtivas(pageable).getBody().getContent().size());

        when(service.listarPostagensFixadas(pageable)).thenReturn(page);
        assertEquals(1, controller.listarPostagensFixadas(pageable).getBody().getContent().size());

        when(service.listarPostagensPorAutor(autorId, pageable)).thenReturn(page);
        assertEquals(1, controller.listarPostagensPorAutor(autorId, pageable).getBody().getContent().size());

        when(service.buscarPostagemPorId(id)).thenReturn(postagem);
        assertEquals(postagem, controller.buscarPostagemPorId(id).getBody());

        when(service.atualizarPostagem(id, "novo", null, TipoPostagem.PUBLICACAO, VisibilidadePostagem.PUBLICO))
                .thenReturn(postagem);
        assertEquals(postagem, controller.atualizarPostagem(id, "novo", null,
                TipoPostagem.PUBLICACAO, VisibilidadePostagem.PUBLICO).getBody());

        assertEquals(204, controller.alternarFixacaoPostagem(id).getStatusCode().value());
        verify(service).alternarFixacaoPostagem(id);

        assertEquals(204, controller.desativarPostagem(id).getStatusCode().value());
        verify(service).desativarPostagem(id);
    }

    @Test
    void comentariosEReacoes() {
        UUID postagemId = UUID.randomUUID();
        UUID autorId = UUID.randomUUID();
        UUID comentarioId = UUID.randomUUID();
        ComentarioPostagem comentario = new ComentarioPostagem();

        when(service.adicionarComentario(postagemId, autorId, "oi", null)).thenReturn(comentario);
        assertEquals(comentario, controller.adicionarComentario(postagemId, autorId, "oi", null).getBody());

        when(service.listarComentariosPorPostagem(postagemId)).thenReturn(List.of(comentario));
        assertEquals(1, controller.listarComentariosPorPostagem(postagemId).getBody().size());

        when(service.atualizarComentario(comentarioId, "editado")).thenReturn(comentario);
        assertEquals(comentario, controller.atualizarComentario(comentarioId, "editado").getBody());

        assertEquals(204, controller.desativarComentario(comentarioId).getStatusCode().value());
        verify(service).desativarComentario(comentarioId);

        CurtidaPostagem curtida = new CurtidaPostagem();
        when(service.adicionarReacao(postagemId, autorId, TipoReacao.CURTIR)).thenReturn(curtida);
        assertEquals(curtida, controller.adicionarReacao(postagemId, autorId, TipoReacao.CURTIR).getBody());

        when(service.listarReacoesPorPostagem(postagemId)).thenReturn(List.of(curtida));
        assertEquals(1, controller.listarReacoesPorPostagem(postagemId).getBody().size());

        when(service.obterDistribuicaoReacoes(postagemId)).thenReturn(Map.of(TipoReacao.CURTIR, 1L));
        assertEquals(1L, controller.obterDistribuicaoReacoes(postagemId).getBody().get(TipoReacao.CURTIR));
    }

    @Test
    void enquetes() {
        UUID autorId = UUID.randomUUID();
        UUID enqueteId = UUID.randomUUID();
        UUID opcaoId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        EnqueteMural enquete = new EnqueteMural();
        Page<EnqueteMural> page = new PageImpl<>(List.of(enquete));
        LocalDateTime expiracao = LocalDateTime.now().plusDays(1);
        List<String> opcoes = List.of("A", "B");

        when(service.criarEnquete(autorId, "pergunta", "desc", true, false, expiracao, opcoes)).thenReturn(enquete);
        assertEquals(enquete, controller.criarEnquete(autorId, "pergunta", "desc", true, false, expiracao, opcoes).getBody());

        when(service.listarEnquetesAtivas(pageable)).thenReturn(page);
        assertEquals(1, controller.listarEnquetesAtivas(pageable).getBody().getContent().size());

        when(service.buscarEnquetePorId(enqueteId)).thenReturn(enquete);
        assertEquals(enquete, controller.buscarEnquetePorId(enqueteId).getBody());

        VotoEnquete voto = new VotoEnquete();
        when(service.votarEmEnquete(enqueteId, autorId, opcaoId)).thenReturn(voto);
        assertEquals(voto, controller.votarEmEnquete(enqueteId, autorId, opcaoId).getBody());

        when(service.obterResultadosEnquete(enqueteId)).thenReturn(Map.of("total", 1));
        assertEquals(1, controller.obterResultadosEnquete(enqueteId).getBody().get("total"));
    }

    @Test
    void reconhecimentosDashboardEFeed() {
        UUID remetenteId = UUID.randomUUID();
        UUID destinatarioId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        ReconhecimentoColaborador reconhecimento = new ReconhecimentoColaborador();
        Page<ReconhecimentoColaborador> page = new PageImpl<>(List.of(reconhecimento));

        when(service.criarReconhecimento(remetenteId, destinatarioId, TipoReconhecimento.PARABENS, "msg", "motivo", true))
                .thenReturn(reconhecimento);
        assertEquals(reconhecimento, controller.criarReconhecimento(remetenteId, destinatarioId,
                TipoReconhecimento.PARABENS, "msg", "motivo", true).getBody());

        when(service.listarReconhecimentosPublicos(pageable)).thenReturn(page);
        assertEquals(1, controller.listarReconhecimentosPublicos(pageable).getBody().getContent().size());

        when(service.listarReconhecimentosRecebidos(destinatarioId)).thenReturn(List.of(reconhecimento));
        assertEquals(1, controller.listarReconhecimentosRecebidos(destinatarioId).getBody().size());

        when(service.listarReconhecimentosEnviados(remetenteId)).thenReturn(List.of(reconhecimento));
        assertEquals(1, controller.listarReconhecimentosEnviados(remetenteId).getBody().size());

        assertEquals(204, controller.desativarReconhecimento(id).getStatusCode().value());
        verify(service).desativarReconhecimento(id);

        when(service.obterDashboardEngajamento()).thenReturn(Map.of("total", 2));
        assertEquals(2, controller.obterDashboardEngajamento().getBody().get("total"));

        when(service.obterFeedPersonalizado(destinatarioId, pageable)).thenReturn(List.of(new PostagemMural()));
        assertEquals(1, controller.obterFeedPersonalizado(destinatarioId, pageable).getBody().size());
    }
}
