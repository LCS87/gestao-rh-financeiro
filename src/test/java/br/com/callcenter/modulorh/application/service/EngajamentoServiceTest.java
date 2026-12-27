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
}


