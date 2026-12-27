package br.com.callcenter.moduloqualidade.application;

import br.com.callcenter.core.application.ParametroSistemaService;
import br.com.callcenter.moduloqualidade.api.dto.ScorecardQualidadeResponse;
import br.com.callcenter.moduloqualidade.domain.entity.MonitoriaQualidade;
import br.com.callcenter.moduloqualidade.domain.repository.*;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QualidadeServiceTest {

    @Mock private MonitoriaQualidadeRepository monitoriaRepository;
    @Mock private FeedbackDesempenhoRepository feedbackRepository;
    @Mock private PdiRepository pdiRepository;
    @Mock private TreinamentoRepository treinamentoRepository;
    @Mock private TreinamentoParticipanteRepository participanteRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private ParametroSistemaService parametroSistemaService;
    @Mock private CriterioMonitoriaRepository criterioMonitoriaRepository;

    private QualidadeService service;
    private UUID funcionarioId;

    @BeforeEach
    void setUp() {
        service = new QualidadeService(monitoriaRepository, feedbackRepository, pdiRepository,
                treinamentoRepository, participanteRepository, funcionarioRepository,
                parametroSistemaService, criterioMonitoriaRepository);
        funcionarioId = UUID.randomUUID();
        when(funcionarioRepository.findById(funcionarioId)).thenReturn(Optional.of(new Funcionario()));
        when(feedbackRepository.findByFuncionarioIdOrderByDataFeedbackDesc(funcionarioId)).thenReturn(List.of());
        when(pdiRepository.findByFuncionarioIdOrderByDataInicioDesc(funcionarioId)).thenReturn(List.of());
        when(participanteRepository.findByFuncionarioId(funcionarioId)).thenReturn(List.of());
        when(criterioMonitoriaRepository.findByAtivoTrueOrderByOrdemAscNomeAsc()).thenReturn(List.of());
    }

    private void mockFaixasPadrao() {
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_NOTA", "90")).thenReturn("90");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_PCT", "10.00")).thenReturn("10.00");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_NOTA", "80")).thenReturn("80");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_PCT", "5.00")).thenReturn("5.00");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_NOTA", "70")).thenReturn("70");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_PCT", "2.00")).thenReturn("2.00");
    }

    private MonitoriaQualidade monitoria(BigDecimal nota) {
        MonitoriaQualidade m = new MonitoriaQualidade();
        m.setFuncionarioId(funcionarioId);
        m.setDataAvaliacao(LocalDate.of(2026, 12, 10));
        m.setNota(nota);
        return m;
    }

    @Test
    void bonusFaixaMaxima_quandoMediaMaiorOuIgualFaixa1() {
        mockFaixasPadrao();
        when(monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId))
                .thenReturn(List.of(monitoria(new BigDecimal("95"))));

        ScorecardQualidadeResponse r = service.scorecard(funcionarioId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(new BigDecimal("10.00"), r.bonusQualidadeSugerido());
        assertEquals(new BigDecimal("95.00"), r.mediaNota());
    }

    @Test
    void bonusFaixa2_quandoMediaNoLimiteInferior() {
        mockFaixasPadrao();
        when(monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId))
                .thenReturn(List.of(monitoria(new BigDecimal("80"))));

        ScorecardQualidadeResponse r = service.scorecard(funcionarioId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(new BigDecimal("5.00"), r.bonusQualidadeSugerido());
    }

    @Test
    void bonusFaixa3_quandoMediaEntre70e79() {
        mockFaixasPadrao();
        when(monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId))
                .thenReturn(List.of(monitoria(new BigDecimal("75"))));

        ScorecardQualidadeResponse r = service.scorecard(funcionarioId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(new BigDecimal("2.00"), r.bonusQualidadeSugerido());
    }

    @Test
    void bonusZero_quandoMediaAbaixoDaFaixa3() {
        mockFaixasPadrao();
        when(monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId))
                .thenReturn(List.of(monitoria(new BigDecimal("69.9"))));

        ScorecardQualidadeResponse r = service.scorecard(funcionarioId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(BigDecimal.ZERO, r.bonusQualidadeSugerido());
    }

    @Test
    void bonusUsaFaixasConfiguradas_quandoParametrosCustomizados() {
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_NOTA", "90")).thenReturn("95");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_PCT", "10.00")).thenReturn("15.00");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_NOTA", "80")).thenReturn("85");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_PCT", "5.00")).thenReturn("7.50");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_NOTA", "70")).thenReturn("75");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_PCT", "2.00")).thenReturn("3.00");
        when(monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId))
                .thenReturn(List.of(monitoria(new BigDecimal("85"))));

        ScorecardQualidadeResponse r = service.scorecard(funcionarioId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(new BigDecimal("7.50"), r.bonusQualidadeSugerido());
    }

    @Test
    void bonusUsaDefault_quandoParametroInvalidoOuNulo() {
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_NOTA", "90")).thenReturn("abc");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_PCT", "10.00")).thenReturn(null);
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_NOTA", "80")).thenReturn(" ");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_PCT", "5.00")).thenReturn("5,00");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_NOTA", "70")).thenReturn("70");
        when(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_PCT", "2.00")).thenReturn("2,00");
        when(monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId))
                .thenReturn(List.of(monitoria(new BigDecimal("90"))));

        ScorecardQualidadeResponse r = service.scorecard(funcionarioId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        // faixa1 nota inválida -> default 90, media 90 => aplica faixa1; pct nulo -> default 10.00
        assertEquals(new BigDecimal("10.00"), r.bonusQualidadeSugerido());
    }

    @Test
    void scorecard_semMonitorias_retornaZeroEContaCriterios() {
        mockFaixasPadrao();
        when(monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId)).thenReturn(List.of());
        when(criterioMonitoriaRepository.findByAtivoTrueOrderByOrdemAscNomeAsc()).thenReturn(List.of(new br.com.callcenter.moduloqualidade.domain.entity.CriterioMonitoria()));

        ScorecardQualidadeResponse r = service.scorecard(funcionarioId, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(BigDecimal.ZERO, r.mediaNota());
        assertEquals(BigDecimal.ZERO, r.bonusQualidadeSugerido());
        assertEquals(1L, r.criteriosAtivos());
    }
}
