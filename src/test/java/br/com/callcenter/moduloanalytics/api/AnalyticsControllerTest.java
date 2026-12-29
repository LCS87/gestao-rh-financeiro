package br.com.callcenter.moduloanalytics.api;

import br.com.callcenter.moduloanalytics.application.AnalyticsService;
import br.com.callcenter.moduloanalytics.domain.entity.AnalyticsIndicator;
import br.com.callcenter.moduloanalytics.domain.entity.AnalyticsMetric;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsControllerTest {

    @Mock private AnalyticsService service;
    @InjectMocks private AnalyticsController controller;

    @Test
    void indicatorsComESemFiltro() {
        when(service.getIndicatorsByPeriod("2026-01")).thenReturn(List.of(new AnalyticsIndicator()));
        when(service.getIndicatorsByPeriodAndIndicator("2026-01", "TURNOVER"))
                .thenReturn(List.of(new AnalyticsIndicator()));

        assertEquals(1, controller.getIndicators("2026-01", null).getBody().size());
        assertEquals(1, controller.getIndicators("2026-01", "").getBody().size());
        assertEquals(1, controller.getIndicators("2026-01", "TURNOVER").getBody().size());

        verify(service, times(2)).getIndicatorsByPeriod("2026-01");
        verify(service).getIndicatorsByPeriodAndIndicator("2026-01", "TURNOVER");
    }

    @Test
    void recentIndicatorsUsaJanelaDeSeisMeses() {
        String inicio = YearMonth.now().minusMonths(5).toString();
        String fim = YearMonth.now().toString();
        when(service.getRecentIndicators("ABSENTEEISM", inicio, fim)).thenReturn(List.of(new AnalyticsIndicator()));

        var resp = controller.getRecentIndicators("ABSENTEEISM");

        assertEquals(1, resp.getBody().size());
    }

    @Test
    void metricsEDashboard() {
        LocalDate ini = LocalDate.of(2026, 1, 1);
        LocalDate fim = LocalDate.of(2026, 1, 31);
        when(service.getMetricsByPeriod(ini, fim)).thenReturn(List.of(new AnalyticsMetric()));
        assertEquals(1, controller.getMetrics(ini, fim).getBody().size());

        AnalyticsController.AnalyticsDashboardDto dto = new AnalyticsController.AnalyticsDashboardDto();
        dto.setRotatividade(1.5);
        dto.setAbsenteismo(2.5);
        dto.setCustoPorFuncionario(3.5);
        dto.setTaxaFerias(4.5);
        dto.setTotalFuncionarios(10);
        dto.setFuncionariosAtivos(8);
        dto.setFuncionariosInativos(2);
        when(service.getDashboardSummary()).thenReturn(dto);

        var resp = controller.getDashboardSummary();
        assertEquals(1.5, resp.getBody().getRotatividade());
        assertEquals(2.5, resp.getBody().getAbsenteismo());
        assertEquals(3.5, resp.getBody().getCustoPorFuncionario());
        assertEquals(4.5, resp.getBody().getTaxaFerias());
        assertEquals(10, resp.getBody().getTotalFuncionarios());
        assertEquals(8, resp.getBody().getFuncionariosAtivos());
        assertEquals(2, resp.getBody().getFuncionariosInativos());
    }
}
