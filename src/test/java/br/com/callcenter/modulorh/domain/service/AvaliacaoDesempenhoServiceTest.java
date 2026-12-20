package br.com.callcenter.modulorh.domain.service;

import br.com.callcenter.modulorh.domain.entity.*;
import br.com.callcenter.modulorh.domain.enums.StatusAvaliacaoDesempenho;
import br.com.callcenter.modulorh.domain.enums.TipoAvaliacaoDesempenho;
import br.com.callcenter.modulorh.infrastructure.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvaliacaoDesempenhoServiceTest {

    @Mock private AvaliacaoDesempenhoRepository avaliacaoDesempenhoRepository;
    @Mock private RespostaAvaliacaoRepository respostaAvaliacaoRepository;
    @Mock private QuestaoAvaliacaoRepository questaoAvaliacaoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private CicloAvaliacaoRepository cicloAvaliacaoRepository;

    @InjectMocks private AvaliacaoDesempenhoService service;

    @Test
    void deveListarAvaliacoesPorFuncionario() {
        UUID funcId = UUID.randomUUID();
        Funcionario f = new Funcionario();
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(f));
        when(avaliacaoDesempenhoRepository.findByFuncionarioAndStatusNot(f, StatusAvaliacaoDesempenho.CANCELADA))
                .thenReturn(List.of(new AvaliacaoDesempenho()));

        assertEquals(1, service.listarAvaliacoesPorFuncionario(funcId).size());
    }

    @Test
    void deveListarAvaliacoesPorCiclo() {
        UUID cicloId = UUID.randomUUID();
        when(cicloAvaliacaoRepository.existsById(cicloId)).thenReturn(true);
        when(avaliacaoDesempenhoRepository.findByCicloId(cicloId)).thenReturn(List.of(new AvaliacaoDesempenho()));
        assertEquals(1, service.listarAvaliacoesPorCiclo(cicloId).size());

        when(cicloAvaliacaoRepository.existsById(cicloId)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> service.listarAvaliacoesPorCiclo(cicloId));
    }

    @Test
    void deveCriarAutoavaliacaoEAvaliacaoGestor() {
        UUID cicloId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        UUID avaliadorId = UUID.randomUUID();
        CicloAvaliacao ciclo = new CicloAvaliacao();
        Funcionario funcionario = new Funcionario();
        Funcionario avaliador = new Funcionario();

        when(cicloAvaliacaoRepository.findById(cicloId)).thenReturn(Optional.of(ciclo));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(funcionario));
        when(avaliacaoDesempenhoRepository.findByCicloFuncionarioETipo(cicloId, funcId, TipoAvaliacaoDesempenho.AUTOAVALIACAO)).thenReturn(Optional.empty());
        when(avaliacaoDesempenhoRepository.save(any(AvaliacaoDesempenho.class))).thenAnswer(i -> {
            AvaliacaoDesempenho a = i.getArgument(0);
            a.setId(UUID.randomUUID());
            return a;
        });

        AvaliacaoDesempenho auto = service.criarAutoavaliacao(cicloId, funcId);
        assertEquals(TipoAvaliacaoDesempenho.AUTOAVALIACAO, auto.getTipo());
        assertEquals(StatusAvaliacaoDesempenho.PENDENTE, auto.getStatus());

        when(funcionarioRepository.findById(avaliadorId)).thenReturn(Optional.of(avaliador));
        when(avaliacaoDesempenhoRepository.findByCicloFuncionarioETipo(cicloId, funcId, TipoAvaliacaoDesempenho.AVALIACAO_GESTOR)).thenReturn(Optional.empty());
        AvaliacaoDesempenho gestor = service.criarAvaliacaoGestor(cicloId, funcId, avaliadorId);
        assertEquals(TipoAvaliacaoDesempenho.AVALIACAO_GESTOR, gestor.getTipo());
        assertEquals(avaliador, gestor.getAvaliador());
    }

    @Test
    void deveSalvarResposta() {
        UUID avaliacaoId = UUID.randomUUID();
        UUID questaoId = UUID.randomUUID();
        AvaliacaoDesempenho avaliacao = mock(AvaliacaoDesempenho.class);
        when(avaliacao.isConcluida()).thenReturn(false);
        when(avaliacao.getId()).thenReturn(avaliacaoId);

        QuestaoAvaliacao questao = new QuestaoAvaliacao();
        questao.setId(questaoId);

        when(avaliacaoDesempenhoRepository.findById(avaliacaoId)).thenReturn(Optional.of(avaliacao));
        when(questaoAvaliacaoRepository.findById(questaoId)).thenReturn(Optional.of(questao));
        when(respostaAvaliacaoRepository.findByAvaliacaoAndQuestao(avaliacao, questao)).thenReturn(Optional.empty());
        when(respostaAvaliacaoRepository.save(any(RespostaAvaliacao.class))).thenAnswer(i -> i.getArgument(0));

        // atualizarPercentualConclusao usa obterFormularioDaAvaliacao (retorna formulario fake com id null) e repos
        when(questaoAvaliacaoRepository.countByFormulario(any())).thenReturn(2L);
        when(respostaAvaliacaoRepository.countRespostasPreenchidasByAvaliacao(avaliacaoId)).thenReturn(1L);

        service.salvarResposta(avaliacaoId, questaoId, "ok", new BigDecimal("8"), "just");

        verify(respostaAvaliacaoRepository).save(any(RespostaAvaliacao.class));
        verify(avaliacaoDesempenhoRepository).save(avaliacao);
    }

    @Test
    void deveConcluirAvaliacao() {
        UUID avaliacaoId = UUID.randomUUID();
        AvaliacaoDesempenho avaliacao = new AvaliacaoDesempenho();
        avaliacao.setId(avaliacaoId);
        avaliacao.setStatus(StatusAvaliacaoDesempenho.PENDENTE);

        QuestaoAvaliacao q1 = new QuestaoAvaliacao();
        q1.setId(UUID.randomUUID());
        q1.setPeso(1);

        RespostaAvaliacao r1 = new RespostaAvaliacao();
        r1.setQuestao(q1);
        r1.setResposta("resp");
        r1.setNota(new BigDecimal("9"));

        when(avaliacaoDesempenhoRepository.findById(avaliacaoId)).thenReturn(Optional.of(avaliacao));
        when(questaoAvaliacaoRepository.findQuestoesObrigatoriasByFormulario(any())).thenReturn(List.of(q1));
        when(respostaAvaliacaoRepository.findByAvaliacaoAndQuestao(avaliacao, q1)).thenReturn(Optional.of(r1));
        when(respostaAvaliacaoRepository.findByAvaliacaoIdOrderByQuestaoOrdem(avaliacaoId)).thenReturn(List.of(r1));
        when(avaliacaoDesempenhoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        AvaliacaoDesempenho concluida = service.concluirAvaliacao(avaliacaoId);

        assertEquals(StatusAvaliacaoDesempenho.CONCLUIDA, concluida.getStatus());
        assertNotNull(concluida.getDataConclusao());
        assertEquals(new BigDecimal("9.00"), concluida.getNotaFinal());
    }

    @Test
    void deveCalcularMetricas() {
        UUID cicloId = UUID.randomUUID();
        when(avaliacaoDesempenhoRepository.countByCicloEStatus(cicloId, StatusAvaliacaoDesempenho.PENDENTE)).thenReturn(2L);
        when(avaliacaoDesempenhoRepository.calcularMediaNotasCiclo(cicloId)).thenReturn(7.5);
        when(avaliacaoDesempenhoRepository.calcularMediaNotasPorDepartamento(cicloId)).thenReturn(List.<Object[]>of());

        assertTrue(service.existemAvaliacoesPendentesNoCiclo(cicloId));
        assertEquals(7.5, service.calcularMediaNotasCiclo(cicloId));
        assertNotNull(service.calcularMediaNotasPorDepartamento(cicloId));
    }
}
