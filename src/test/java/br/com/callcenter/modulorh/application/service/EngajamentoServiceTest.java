package br.com.callcenter.modulorh.application.service;

import br.com.callcenter.modulorh.domain.entity.*;
import br.com.callcenter.modulorh.domain.enums.TipoPostagem;
import br.com.callcenter.modulorh.domain.enums.TipoReacao;
import br.com.callcenter.modulorh.domain.enums.TipoReconhecimento;
import br.com.callcenter.modulorh.domain.enums.VisibilidadePostagem;
import br.com.callcenter.modulorh.infrastructure.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EngajamentoServiceTest {

    @Mock private PostagemMuralRepository postagemMuralRepository;
    @Mock private ComentarioPostagemRepository comentarioPostagemRepository;
    @Mock private CurtidaPostagemRepository curtidaPostagemRepository;
    @Mock private EnqueteMuralRepository enqueteMuralRepository;
    @Mock private OpcaoEnqueteRepository opcaoEnqueteRepository;
    @Mock private VotoEnqueteRepository votoEnqueteRepository;
    @Mock private ReconhecimentoColaboradorRepository reconhecimentoColaboradorRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private EngajamentoService service;

    private UUID autorId;
    private UUID postagemId;
    private Funcionario autor;
    private PostagemMural postagem;

    @BeforeEach
    void setUp() {
        autorId = UUID.randomUUID();
        postagemId = UUID.randomUUID();
        autor = new Funcionario();
        autor.setId(autorId);
        postagem = new PostagemMural(autor, "conteudo", TipoPostagem.ANUNCIO);
        postagem.setId(postagemId);
        postagem.setAtiva(true);
        postagem.setFixada(false);
    }

    @Test
    void criarPostagem_funcionarioInexistente_lanca() {
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.criarPostagem(autorId, "c", "t", TipoPostagem.ANUNCIO, VisibilidadePostagem.PUBLICO));
    }

    @Test
    void criarPostagem_sucesso() {
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(postagemMuralRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        PostagemMural p = service.criarPostagem(autorId, "conteudo", "titulo", TipoPostagem.ANUNCIO, VisibilidadePostagem.PUBLICO);

        assertEquals("titulo", p.getTitulo());
        assertEquals(VisibilidadePostagem.PUBLICO, p.getVisibilidade());
    }

    @Test
    void alternarFixacaoPostagem_toggle() {
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        when(postagemMuralRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.alternarFixacaoPostagem(postagemId);
        assertTrue(postagem.getFixada());

        service.alternarFixacaoPostagem(postagemId);
        assertFalse(postagem.getFixada());
    }

    @Test
    void desativarPostagem_setaInativa() {
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        service.desativarPostagem(postagemId);
        assertFalse(postagem.getAtiva());
        verify(postagemMuralRepository).save(postagem);
    }

    @Test
    void adicionarReacao_nova_cria() {
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(curtidaPostagemRepository.findByPostagemIdAndFuncionarioId(postagemId, autorId)).thenReturn(Optional.empty());
        when(curtidaPostagemRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CurtidaPostagem r = service.adicionarReacao(postagemId, autorId, TipoReacao.CURTIR);

        assertNotNull(r);
        verify(curtidaPostagemRepository).save(any(CurtidaPostagem.class));
    }

    @Test
    void adicionarReacao_mesmoTipo_removeToggle() {
        CurtidaPostagem existente = new CurtidaPostagem(postagem, autor, TipoReacao.CURTIR);
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(curtidaPostagemRepository.findByPostagemIdAndFuncionarioId(postagemId, autorId)).thenReturn(Optional.of(existente));

        CurtidaPostagem r = service.adicionarReacao(postagemId, autorId, TipoReacao.CURTIR);

        assertNull(r);
        verify(curtidaPostagemRepository).delete(existente);
        verify(curtidaPostagemRepository, never()).save(any());
    }

    @Test
    void adicionarReacao_tipoDiferente_atualiza() {
        CurtidaPostagem existente = new CurtidaPostagem(postagem, autor, TipoReacao.CURTIR);
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(curtidaPostagemRepository.findByPostagemIdAndFuncionarioId(postagemId, autorId)).thenReturn(Optional.of(existente));
        when(curtidaPostagemRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CurtidaPostagem r = service.adicionarReacao(postagemId, autorId, TipoReacao.AMAR);

        assertNotNull(r);
        assertEquals(TipoReacao.AMAR, r.getTipoReacao());
        verify(curtidaPostagemRepository).save(existente);
    }

    @Test
    void votarEmEnquete_expirada_lanca() {
        UUID enqueteId = UUID.randomUUID();
        EnqueteMural enquete = new EnqueteMural(autor, "Pergunta?", false);
        enquete.setId(enqueteId);
        enquete.setDataExpiracao(LocalDateTime.now().minusHours(1));
        when(enqueteMuralRepository.findById(enqueteId)).thenReturn(Optional.of(enquete));

        assertThrows(RuntimeException.class, () -> service.votarEmEnquete(enqueteId, autorId, UUID.randomUUID()));
    }

    @Test
    void votarEmEnquete_opcaoDeOutraEnquete_lanca() {
        UUID enqueteId = UUID.randomUUID();
        UUID outraEnqueteId = UUID.randomUUID();
        EnqueteMural enquete = new EnqueteMural(autor, "Pergunta?", false);
        enquete.setId(enqueteId);
        EnqueteMural outra = new EnqueteMural(autor, "Outra", false);
        outra.setId(outraEnqueteId);
        OpcaoEnquete opcao = new OpcaoEnquete(outra, "A", 0);

        when(enqueteMuralRepository.findById(enqueteId)).thenReturn(Optional.of(enquete));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(opcaoEnqueteRepository.findById(any())).thenReturn(Optional.of(opcao));

        assertThrows(RuntimeException.class, () -> service.votarEmEnquete(enqueteId, autorId, UUID.randomUUID()));
    }

    @Test
    void votarEmEnquete_jaVotouMesmaOpcao_lanca() {
        UUID enqueteId = UUID.randomUUID();
        UUID opcaoId = UUID.randomUUID();
        EnqueteMural enquete = new EnqueteMural(autor, "Pergunta?", true);
        enquete.setId(enqueteId);
        OpcaoEnquete opcao = new OpcaoEnquete(enquete, "A", 0);
        opcao.setId(opcaoId);

        when(enqueteMuralRepository.findById(enqueteId)).thenReturn(Optional.of(enquete));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(opcaoEnqueteRepository.findById(opcaoId)).thenReturn(Optional.of(opcao));
        when(votoEnqueteRepository.findByEnqueteIdAndFuncionarioIdAndOpcaoId(enqueteId, autorId, opcaoId))
                .thenReturn(Optional.of(new VotoEnquete()));

        assertThrows(RuntimeException.class, () -> service.votarEmEnquete(enqueteId, autorId, opcaoId));
    }

    @Test
    void votarEmEnquete_semMultiplaEscolhaEJaVotou_lanca() {
        UUID enqueteId = UUID.randomUUID();
        UUID opcaoId = UUID.randomUUID();
        EnqueteMural enquete = new EnqueteMural(autor, "Pergunta?", false);
        enquete.setId(enqueteId);
        enquete.setPermiteMultiplaEscolha(false);
        OpcaoEnquete opcao = new OpcaoEnquete(enquete, "A", 0);
        opcao.setId(opcaoId);

        when(enqueteMuralRepository.findById(enqueteId)).thenReturn(Optional.of(enquete));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(opcaoEnqueteRepository.findById(opcaoId)).thenReturn(Optional.of(opcao));
        when(votoEnqueteRepository.findByEnqueteIdAndFuncionarioIdAndOpcaoId(enqueteId, autorId, opcaoId))
                .thenReturn(Optional.empty());
        when(votoEnqueteRepository.countVotosPorFuncionarioEmEnquete(enqueteId, autorId)).thenReturn(1L);

        assertThrows(RuntimeException.class, () -> service.votarEmEnquete(enqueteId, autorId, opcaoId));
    }

    @Test
    void votarEmEnquete_sucesso() {
        UUID enqueteId = UUID.randomUUID();
        UUID opcaoId = UUID.randomUUID();
        EnqueteMural enquete = new EnqueteMural(autor, "Pergunta?", false);
        enquete.setId(enqueteId);
        enquete.setPermiteMultiplaEscolha(true);
        OpcaoEnquete opcao = new OpcaoEnquete(enquete, "A", 0);
        opcao.setId(opcaoId);

        when(enqueteMuralRepository.findById(enqueteId)).thenReturn(Optional.of(enquete));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(opcaoEnqueteRepository.findById(opcaoId)).thenReturn(Optional.of(opcao));
        when(votoEnqueteRepository.findByEnqueteIdAndFuncionarioIdAndOpcaoId(enqueteId, autorId, opcaoId))
                .thenReturn(Optional.empty());
        when(votoEnqueteRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        VotoEnquete voto = service.votarEmEnquete(enqueteId, autorId, opcaoId);

        assertNotNull(voto);
        verify(votoEnqueteRepository).save(any(VotoEnquete.class));
    }

    @Test
    void criarReconhecimento_autoReconhecimento_lanca() {
        assertThrows(RuntimeException.class, () -> service.criarReconhecimento(autorId, autorId, TipoReconhecimento.OBRIGADO, "msg", "mot", true));
        verifyNoInteractions(funcionarioRepository);
    }

    @Test
    void criarReconhecimento_sucesso() {
        UUID destinatarioId = UUID.randomUUID();
        Funcionario destinatario = new Funcionario();
        destinatario.setId(destinatarioId);
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(funcionarioRepository.findById(destinatarioId)).thenReturn(Optional.of(destinatario));
        when(reconhecimentoColaboradorRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ReconhecimentoColaborador r = service.criarReconhecimento(autorId, destinatarioId, TipoReconhecimento.OBRIGADO, "msg", "motivo", true);

        assertNotNull(r);
        assertEquals("motivo", r.getMotivo());
        assertTrue(r.getPublico());
    }

    @Test
    void criarEnquete_criaOpcoes() {
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(enqueteMuralRepository.save(any())).thenAnswer(i -> {
            EnqueteMural e = i.getArgument(0);
            e.setId(UUID.randomUUID());
            return e;
        });
        when(opcaoEnqueteRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        EnqueteMural e = service.criarEnquete(autorId, "Pergunta", "desc", true, false, null, List.of("A", "B", "C"));

        assertNotNull(e);
        verify(opcaoEnqueteRepository, times(3)).save(any(OpcaoEnquete.class));
    }

    @Test
    void adicionarComentario_sucesso_semPai() {
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(comentarioPostagemRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ComentarioPostagem c = service.adicionarComentario(postagemId, autorId, "oi", null);

        assertNotNull(c);
        assertEquals("oi", c.getConteudo());
    }

    @Test
    void adicionarComentario_paiInexistente_lanca() {
        UUID paiId = UUID.randomUUID();
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(autor));
        when(comentarioPostagemRepository.findById(paiId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.adicionarComentario(postagemId, autorId, "oi", paiId));
    }

    @Test
    void atualizarComentario_naoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        when(comentarioPostagemRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.atualizarComentario(id, "x"));
    }

    @Test
    void atualizarComentario_sucesso() {
        UUID id = UUID.randomUUID();
        ComentarioPostagem c = new ComentarioPostagem(postagem, autor, "antes", null);
        when(comentarioPostagemRepository.findById(id)).thenReturn(Optional.of(c));
        when(comentarioPostagemRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ComentarioPostagem r = service.atualizarComentario(id, "depois");
        assertEquals("depois", r.getConteudo());
    }

    @Test
    void desativarComentario_sucesso() {
        UUID id = UUID.randomUUID();
        ComentarioPostagem c = new ComentarioPostagem(postagem, autor, "x", null);
        c.setAtivo(true);
        when(comentarioPostagemRepository.findById(id)).thenReturn(Optional.of(c));

        service.desativarComentario(id);
        assertFalse(c.getAtivo());
        verify(comentarioPostagemRepository).save(c);
    }

    @Test
    void atualizarPostagem_sucesso() {
        when(postagemMuralRepository.findById(postagemId)).thenReturn(Optional.of(postagem));
        when(postagemMuralRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        PostagemMural r = service.atualizarPostagem(postagemId, "novo", "titulo", TipoPostagem.EVENTO, VisibilidadePostagem.PUBLICO);

        assertEquals("novo", r.getConteudo());
        assertEquals(TipoPostagem.EVENTO, r.getTipo());
    }

    @Test
    void obterResultadosEnquete_calculaPercentual() {
        UUID enqueteId = UUID.randomUUID();
        EnqueteMural enquete = new EnqueteMural(autor, "P?", false);
        enquete.setId(enqueteId);
        OpcaoEnquete op1 = new OpcaoEnquete(enquete, "A", 0); op1.setId(UUID.randomUUID());
        OpcaoEnquete op2 = new OpcaoEnquete(enquete, "B", 1); op2.setId(UUID.randomUUID());

        when(enqueteMuralRepository.findById(enqueteId)).thenReturn(Optional.of(enquete));
        when(votoEnqueteRepository.findDistribuicaoVotosPorEnquete(enqueteId)).thenReturn(List.<Object[]>of(new Object[]{op1.getId(), 2L}));
        when(votoEnqueteRepository.countByEnqueteId(enqueteId)).thenReturn(4L);
        when(opcaoEnqueteRepository.findByEnqueteIdOrderByOrdemAsc(enqueteId)).thenReturn(List.of(op1, op2));

        Map<String, Object> r = service.obterResultadosEnquete(enqueteId);

        assertEquals(4L, r.get("totalVotos"));
        List<Map<String, Object>> opcoes = (List<Map<String, Object>>) r.get("opcoes");
        assertEquals(2, opcoes.size());
        assertEquals(2L, opcoes.get(0).get("totalVotos"));
        assertEquals(50.0, ((Number) opcoes.get(0).get("percentual")).doubleValue(), 0.001);
        assertEquals(0L, opcoes.get(1).get("totalVotos"));
        assertEquals(0.0, ((Number) opcoes.get(1).get("percentual")).doubleValue(), 0.001);
    }

    @Test
    void desativarReconhecimento_sucesso() {
        UUID id = UUID.randomUUID();
        Funcionario dest = new Funcionario(); dest.setId(UUID.randomUUID());
        ReconhecimentoColaborador rec = new ReconhecimentoColaborador(autor, dest, TipoReconhecimento.OBRIGADO, "msg");
        rec.setAtivo(true);
        when(reconhecimentoColaboradorRepository.findById(id)).thenReturn(Optional.of(rec));

        service.desativarReconhecimento(id);

        assertFalse(rec.getAtivo());
        verify(reconhecimentoColaboradorRepository).save(rec);
    }

    @Test
    void obterDashboardEngajamento_agregaContagens() {
        when(postagemMuralRepository.countPostagensAtivas()).thenReturn(5L);
        when(comentarioPostagemRepository.count()).thenReturn(10L);
        when(curtidaPostagemRepository.count()).thenReturn(20L);
        when(enqueteMuralRepository.countEnquetesAtivas()).thenReturn(2L);
        when(reconhecimentoColaboradorRepository.countReconhecimentosAtivos()).thenReturn(3L);
        when(comentarioPostagemRepository.findPostagensMaisComentadas(any())).thenReturn(List.of());
        when(curtidaPostagemRepository.findPostagensMaisCurtidas(any())).thenReturn(List.of());
        when(enqueteMuralRepository.findEnquetesMaisVotadas(any())).thenReturn(List.of());
        when(reconhecimentoColaboradorRepository.findTopReconhecidos(any())).thenReturn(List.of());
        when(reconhecimentoColaboradorRepository.findTopReconhecedores(any())).thenReturn(List.of());
        when(postagemMuralRepository.countPostagensPorTipo()).thenReturn(List.of());
        when(reconhecimentoColaboradorRepository.countReconhecimentosPorTipo()).thenReturn(List.of());

        Map<String, Object> d = service.obterDashboardEngajamento();

        assertEquals(5L, d.get("totalPostagens"));
        assertEquals(10L, d.get("totalComentarios"));
        assertEquals(20L, d.get("totalCurtidas"));
        assertEquals(2L, d.get("totalEnquetes"));
        assertEquals(3L, d.get("totalReconhecimentos"));
    }

    @Test
    void obterFeedPersonalizado_filtraSomentePublico() {
        Funcionario f = new Funcionario(); f.setId(autorId);
        PostagemMural publica = new PostagemMural(f, "pub", TipoPostagem.PUBLICACAO);
        publica.setVisibilidade(VisibilidadePostagem.PUBLICO);
        PostagemMural interna = new PostagemMural(f, "int", TipoPostagem.PUBLICACAO);
        interna.setVisibilidade(VisibilidadePostagem.DEPARTAMENTO);
        when(funcionarioRepository.findById(autorId)).thenReturn(Optional.of(f));
        when(postagemMuralRepository.findByAtivaTrueOrderByDataPublicacaoDesc(any())).thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(publica, interna)));

        List<PostagemMural> feed = service.obterFeedPersonalizado(autorId, org.springframework.data.domain.Pageable.ofSize(10));

        assertEquals(1, feed.size());
        assertEquals(VisibilidadePostagem.PUBLICO, feed.get(0).getVisibilidade());
    }
}

