package br.com.callcenter.moduloanalytics.application;

import br.com.callcenter.moduloanalytics.api.AnalyticsController.AnalyticsDashboardDto;
import br.com.callcenter.moduloanalytics.domain.entity.AnalyticsIndicator;
import br.com.callcenter.moduloanalytics.domain.entity.AnalyticsMetric;
import br.com.callcenter.moduloanalytics.domain.repository.AnalyticsIndicatorRepository;
import br.com.callcenter.moduloanalytics.domain.repository.AnalyticsMetricRepository;
import br.com.callcenter.modulorh.domain.entity.Afastamento;
import br.com.callcenter.modulorh.domain.entity.Demissao;
import br.com.callcenter.modulorh.domain.entity.Ferias;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.AfastamentoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.DemissaoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FeriasRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private FeriasRepository feriasRepository;
    @Mock private AfastamentoRepository afastamentoRepository;
    @Mock private DemissaoRepository demissaoRepository;
    @Mock private AnalyticsIndicatorRepository analyticsIndicatorRepository;
    @Mock private AnalyticsMetricRepository analyticsMetricRepository;
    @InjectMocks private AnalyticsService service;

    @Test
    void calcularIndicadoresMensais_semFuncionarios_salvaZeros() {
        when(funcionarioRepository.countByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(0L);
        when(funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(List.of());
        when(analyticsIndicatorRepository.findByIndicadorAndPeriodoAndDepartamentoId(anyString(), anyString(), isNull())).thenReturn(Optional.empty());
        when(analyticsIndicatorRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.calcularIndicadoresMensais();

        verify(analyticsIndicatorRepository, atLeast(4)).save(any(AnalyticsIndicator.class));
    }

    @Test
    void calcularIndicadoresMensais_comDados_calcula() {
        Funcionario f = new Funcionario(); f.setSalarioBase(3000.0);
        when(funcionarioRepository.findByDataAdmissaoBeforeAndStatus(any(), eq(Funcionario.StatusFuncionario.ATIVO))).thenReturn(List.of(f));
        when(funcionarioRepository.countByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(2L);
        when(funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(List.of(f, f));
        when(demissaoRepository.findByDataDemissaoBetween(any(), any())).thenReturn(List.of(new Demissao()));
        when(afastamentoRepository.countByDataInicioBetween(any(), any())).thenReturn(2L);
        when(feriasRepository.countByDataInicioBetween(any(), any())).thenReturn(1L);
        when(analyticsIndicatorRepository.findByIndicadorAndPeriodoAndDepartamentoId(anyString(), anyString(), isNull())).thenReturn(Optional.empty());
        when(analyticsIndicatorRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.calcularIndicadoresMensais();

        verify(analyticsIndicatorRepository, atLeast(4)).save(any(AnalyticsIndicator.class));
    }

    @Test
    void calcularIndicadoresMensais_indicadorExistente_atualiza() {
        Funcionario f = new Funcionario(); f.setSalarioBase(2000.0);
        when(funcionarioRepository.findByDataAdmissaoBeforeAndStatus(any(), eq(Funcionario.StatusFuncionario.ATIVO))).thenReturn(List.of(f));
        when(funcionarioRepository.countByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(1L);
        when(funcionarioRepository.findByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(List.of(f));
        when(demissaoRepository.findByDataDemissaoBetween(any(), any())).thenReturn(List.of());
        when(afastamentoRepository.countByDataInicioBetween(any(), any())).thenReturn(0L);
        when(feriasRepository.countByDataInicioBetween(any(), any())).thenReturn(0L);
        AnalyticsIndicator existente = AnalyticsIndicator.builder().indicador("rotatividade").periodo("x").valor(BigDecimal.ZERO).build();
        when(analyticsIndicatorRepository.findByIndicadorAndPeriodoAndDepartamentoId(anyString(), anyString(), isNull())).thenReturn(Optional.of(existente));
        when(analyticsIndicatorRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.calcularIndicadoresMensais();

        verify(analyticsIndicatorRepository, atLeast(4)).save(existente);
    }

    @Test
    void calcularMetricasDiarias_salvaMetricas() {
        when(funcionarioRepository.countByDataAdmissao(any())).thenReturn(2L);
        when(demissaoRepository.countByDataDemissao(any())).thenReturn(1L);
        when(feriasRepository.countByDataInicio(any())).thenReturn(3L);
        when(afastamentoRepository.countByDataInicio(any())).thenReturn(4L);
        when(analyticsMetricRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.calcularMetricasDiarias();

        verify(analyticsMetricRepository, times(4)).save(any(AnalyticsMetric.class));
    }

    @Test
    void consultas_filtramPorPeriodo() {
        String periodo = YearMonth.now().toString();
        AnalyticsIndicator i1 = AnalyticsIndicator.builder().indicador("rotatividade").periodo(periodo).valor(BigDecimal.ONE).build();
        AnalyticsIndicator i2 = AnalyticsIndicator.builder().indicador("absenteismo").periodo(periodo).valor(BigDecimal.TEN).build();
        AnalyticsIndicator i3 = AnalyticsIndicator.builder().indicador("rotatividade").periodo("2000-01").valor(BigDecimal.ZERO).build();
        when(analyticsIndicatorRepository.findAll()).thenReturn(List.of(i1, i2, i3));

        assertEquals(2, service.getIndicatorsByPeriod(periodo).size());
        assertEquals(1, service.getIndicatorsByPeriodAndIndicator(periodo, "rotatividade").size());
        assertEquals(2, service.getRecentIndicators("rotatividade", "2000-01", periodo).size());
    }

    @Test
    void getMetricsByPeriod_filtra() {
        LocalDate hoje = LocalDate.now();
        AnalyticsMetric m1 = AnalyticsMetric.builder().metrica("admissoes").valor(1).data(hoje).build();
        AnalyticsMetric m2 = AnalyticsMetric.builder().metrica("admissoes").valor(1).data(hoje.minusDays(10)).build();
        when(analyticsMetricRepository.findAll()).thenReturn(List.of(m1, m2));

        assertEquals(1, service.getMetricsByPeriod(hoje.minusDays(1), hoje.plusDays(1)).size());
    }

    @Test
    void getDashboardSummary_montaDto() {
        when(analyticsMetricRepository.findAll()).thenReturn(List.of());
        when(funcionarioRepository.count()).thenReturn(10L);
        when(funcionarioRepository.countByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(8L);
        AnalyticsIndicator rot = AnalyticsIndicator.builder().indicador("rotatividade").valor(new BigDecimal("1.5")).build();
        AnalyticsIndicator abs = AnalyticsIndicator.builder().indicador("absenteismo").valor(new BigDecimal("2.5")).build();
        AnalyticsIndicator custo = AnalyticsIndicator.builder().indicador("custo_por_funcionario").valor(new BigDecimal("3000")).build();
        AnalyticsIndicator fer = AnalyticsIndicator.builder().indicador("taxa_ferias").valor(new BigDecimal("5")).build();
        when(analyticsIndicatorRepository.findAll()).thenReturn(List.of(rot, abs, custo, fer));

        AnalyticsDashboardDto dto = service.getDashboardSummary();

        assertEquals(1.5, dto.getRotatividade());
        assertEquals(2.5, dto.getAbsenteismo());
        assertEquals(3000.0, dto.getCustoPorFuncionario());
        assertEquals(5.0, dto.getTaxaFerias());
        assertEquals(10, dto.getTotalFuncionarios());
        assertEquals(8, dto.getFuncionariosAtivos());
        assertEquals(2, dto.getFuncionariosInativos());
    }

    @Test
    void getDashboardSummary_semIndicadores_usaZeros() {
        when(analyticsMetricRepository.findAll()).thenReturn(List.of());
        when(funcionarioRepository.count()).thenReturn(0L);
        when(funcionarioRepository.countByStatus(Funcionario.StatusFuncionario.ATIVO)).thenReturn(0L);
        when(analyticsIndicatorRepository.findAll()).thenReturn(List.of());

        AnalyticsDashboardDto dto = service.getDashboardSummary();
        assertEquals(0.0, dto.getRotatividade());
        assertEquals(0, dto.getTotalFuncionarios());
    }
}
