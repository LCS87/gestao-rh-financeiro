package br.com.callcenter.modulorh.domain.service;

import br.com.callcenter.modulorh.domain.entity.CicloAvaliacao;
import br.com.callcenter.modulorh.domain.enums.StatusCicloAvaliacao;
import br.com.callcenter.modulorh.infrastructure.repository.CicloAvaliacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CicloAvaliacaoServiceTest {

    @Mock private CicloAvaliacaoRepository cicloAvaliacaoRepository;
    @InjectMocks private CicloAvaliacaoService service;

    private CicloAvaliacao cicloBase() {
        CicloAvaliacao c = new CicloAvaliacao();
        c.setId(UUID.randomUUID());
        c.setNome("Ciclo 1");
        c.setAnoReferencia(2026);
        c.setDataInicio(LocalDate.now().minusDays(10));
        c.setDataFim(LocalDate.now().plusDays(20));
        c.setStatus(StatusCicloAvaliacao.PLANEJADO);
        c.setAtivo(true);
        return c;
    }

    @Test
    void listarEBuscar() {
        when(cicloAvaliacaoRepository.findByAtivoTrue()).thenReturn(List.of(new CicloAvaliacao()));
        UUID id = UUID.randomUUID();
        when(cicloAvaliacaoRepository.findById(id)).thenReturn(Optional.of(new CicloAvaliacao()));
        assertEquals(1, service.listarCiclosAtivos().size());
        assertTrue(service.buscarPorId(id).isPresent());
    }

    @Test
    void criar_duplicado_lanca() {
        CicloAvaliacao c = cicloBase();
        when(cicloAvaliacaoRepository.existsByNomeAndAnoReferenciaAndTipo(c.getNome(), c.getAnoReferencia(), c.getTipo())).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.criarCiclo(c));
    }

    @Test
    void criar_dataInvalida_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setDataInicio(LocalDate.now().plusDays(2));
        c.setDataFim(LocalDate.now().plusDays(1));
        when(cicloAvaliacaoRepository.existsByNomeAndAnoReferenciaAndTipo(any(), any(), any())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.criarCiclo(c));
    }

    @Test
    void criar_sucesso_configuraDatasAutomaticas() {
        CicloAvaliacao c = cicloBase();
        when(cicloAvaliacaoRepository.existsByNomeAndAnoReferenciaAndTipo(any(), any(), any())).thenReturn(false);
        when(cicloAvaliacaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CicloAvaliacao salvo = service.criarCiclo(c);

        assertNotNull(salvo.getDataInicioAutoavaliacao());
        assertNotNull(salvo.getDataFimAutoavaliacao());
        assertNotNull(salvo.getDataInicioAvaliacaoGestor());
        assertNotNull(salvo.getDataFimAvaliacaoGestor());
        assertNotNull(salvo.getDataInicioFeedback());
        assertNotNull(salvo.getDataFimFeedback());
    }

    @Test
    void atualizar_naoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        when(cicloAvaliacaoRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.atualizarCiclo(id, cicloBase()));
    }

    @Test
    void atualizar_concluido_lanca() {
        CicloAvaliacao existente = cicloBase();
        existente.setStatus(StatusCicloAvaliacao.CONCLUIDO);
        when(cicloAvaliacaoRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
        assertThrows(IllegalArgumentException.class, () -> service.atualizarCiclo(existente.getId(), cicloBase()));
    }

    @Test
    void atualizar_cancelado_lanca() {
        CicloAvaliacao existente = cicloBase();
        existente.setStatus(StatusCicloAvaliacao.CANCELADO);
        when(cicloAvaliacaoRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
        assertThrows(IllegalArgumentException.class, () -> service.atualizarCiclo(existente.getId(), cicloBase()));
    }

    @Test
    void atualizar_sucesso() {
        CicloAvaliacao existente = cicloBase();
        CicloAvaliacao atualizado = cicloBase();
        atualizado.setNome("Novo");
        atualizado.setDescricao("Desc");
        atualizado.setDataInicio(LocalDate.now().minusDays(5));
        atualizado.setDataFim(LocalDate.now().plusDays(30));
        atualizado.setDataInicioAutoavaliacao(LocalDate.now().minusDays(5));
        atualizado.setDataFimAutoavaliacao(LocalDate.now().plusDays(5));
        atualizado.setDataInicioAvaliacaoGestor(LocalDate.now().plusDays(6));
        atualizado.setDataFimAvaliacaoGestor(LocalDate.now().plusDays(15));
        atualizado.setDataInicioFeedback(LocalDate.now().plusDays(16));
        atualizado.setDataFimFeedback(LocalDate.now().plusDays(25));

        when(cicloAvaliacaoRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
        when(cicloAvaliacaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CicloAvaliacao salvo = service.atualizarCiclo(existente.getId(), atualizado);

        assertEquals("Novo", salvo.getNome());
        assertEquals("Desc", salvo.getDescricao());
    }

    @Test
    void desativar_emAndamento_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setStatus(StatusCicloAvaliacao.EM_ANDAMENTO);
        c.setDataInicio(LocalDate.now().minusDays(1));
        c.setDataFim(LocalDate.now().plusDays(1));
        when(cicloAvaliacaoRepository.findById(c.getId())).thenReturn(Optional.of(c));
        assertThrows(IllegalArgumentException.class, () -> service.desativarCiclo(c.getId()));
    }

    @Test
    void desativar_sucesso() {
        CicloAvaliacao c = cicloBase();
        c.setStatus(StatusCicloAvaliacao.PLANEJADO);
        c.setDataInicio(LocalDate.now().plusDays(10));
        c.setDataFim(LocalDate.now().plusDays(20));
        when(cicloAvaliacaoRepository.findById(c.getId())).thenReturn(Optional.of(c));

        service.desativarCiclo(c.getId());
        assertFalse(c.getAtivo());
        verify(cicloAvaliacaoRepository).save(c);
    }

    @Test
    void iniciar_statusInvalido_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setStatus(StatusCicloAvaliacao.EM_ANDAMENTO);
        when(cicloAvaliacaoRepository.findById(c.getId())).thenReturn(Optional.of(c));
        assertThrows(IllegalArgumentException.class, () -> service.iniciarCiclo(c.getId()));
    }

    @Test
    void iniciar_dataAntesInicio_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setStatus(StatusCicloAvaliacao.PLANEJADO);
        c.setDataInicio(LocalDate.now().plusDays(5));
        when(cicloAvaliacaoRepository.findById(c.getId())).thenReturn(Optional.of(c));
        assertThrows(IllegalArgumentException.class, () -> service.iniciarCiclo(c.getId()));
    }

    @Test
    void iniciar_sucesso() {
        CicloAvaliacao c = cicloBase();
        c.setStatus(StatusCicloAvaliacao.PLANEJADO);
        c.setDataInicio(LocalDate.now().minusDays(1));
        when(cicloAvaliacaoRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(cicloAvaliacaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CicloAvaliacao r = service.iniciarCiclo(c.getId());
        assertEquals(StatusCicloAvaliacao.EM_ANDAMENTO, r.getStatus());
    }

    @Test
    void concluir_sucesso() {
        CicloAvaliacao c = cicloBase();
        when(cicloAvaliacaoRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(cicloAvaliacaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        CicloAvaliacao r = service.concluirCiclo(c.getId());
        assertEquals(StatusCicloAvaliacao.CONCLUIDO, r.getStatus());
    }

    @Test
    void concluir_naoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        when(cicloAvaliacaoRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.concluirCiclo(id));
    }

    @Test
    void criar_autoavaliacaoDataInvalida_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setDataInicioAutoavaliacao(LocalDate.now().plusDays(5));
        c.setDataFimAutoavaliacao(LocalDate.now().plusDays(1));
        when(cicloAvaliacaoRepository.existsByNomeAndAnoReferenciaAndTipo(any(), any(), any())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.criarCiclo(c));
    }

    @Test
    void criar_autoavaliacaoForaPeriodo_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setDataInicioAutoavaliacao(LocalDate.now().minusDays(20)); // antes do inicio do ciclo
        c.setDataFimAutoavaliacao(LocalDate.now().plusDays(1));
        when(cicloAvaliacaoRepository.existsByNomeAndAnoReferenciaAndTipo(any(), any(), any())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.criarCiclo(c));
    }

    @Test
    void criar_avaliacaoGestorForaPeriodo_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setDataInicioAvaliacaoGestor(LocalDate.now().minusDays(5));
        c.setDataFimAvaliacaoGestor(LocalDate.now().plusDays(50)); // depois do fim
        when(cicloAvaliacaoRepository.existsByNomeAndAnoReferenciaAndTipo(any(), any(), any())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.criarCiclo(c));
    }

    @Test
    void criar_feedbackInvalido_lanca() {
        CicloAvaliacao c = cicloBase();
        c.setDataInicioFeedback(LocalDate.now().plusDays(10));
        c.setDataFimFeedback(LocalDate.now().plusDays(5));
        when(cicloAvaliacaoRepository.existsByNomeAndAnoReferenciaAndTipo(any(), any(), any())).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.criarCiclo(c));
    }

    @Test
    void atualizar_statusAutomatico_planejado() {
        CicloAvaliacao existente = cicloBase();
        existente.setStatus(StatusCicloAvaliacao.PLANEJADO);
        CicloAvaliacao atualizado = cicloBase();
        atualizado.setDataInicio(LocalDate.now().plusDays(10));
        atualizado.setDataFim(LocalDate.now().plusDays(20));
        atualizado.setDataInicioAutoavaliacao(null); atualizado.setDataFimAutoavaliacao(null);
        atualizado.setDataInicioAvaliacaoGestor(null); atualizado.setDataFimAvaliacaoGestor(null);
        atualizado.setDataInicioFeedback(null); atualizado.setDataFimFeedback(null);
        when(cicloAvaliacaoRepository.findById(existente.getId())).thenReturn(Optional.of(existente));
        when(cicloAvaliacaoRepository.save(any())).thenAnswer(i->i.getArgument(0));
        CicloAvaliacao salvo = service.atualizarCiclo(existente.getId(), atualizado);
        assertEquals(StatusCicloAvaliacao.PLANEJADO, salvo.getStatus());
    }

    @Test
    void consultasAnoEAndamento() {
        when(cicloAvaliacaoRepository.findCiclosEmAndamento(any())).thenReturn(List.of(new CicloAvaliacao()));
        when(cicloAvaliacaoRepository.findByAno(2026)).thenReturn(List.of(new CicloAvaliacao()));
        when(cicloAvaliacaoRepository.findCicloAtivoEmAndamento(any())).thenReturn(Optional.of(new CicloAvaliacao()));
        assertEquals(1, service.listarCiclosEmAndamento().size());
        assertEquals(1, service.listarCiclosDoAno(2026).size());
        assertTrue(service.buscarCicloAtivoEmAndamento().isPresent());
    }
}
