package br.com.callcenter.modulorh.application;

import br.com.callcenter.modulorh.domain.entity.RegistroPonto;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculoHorasServiceTest {

    private final CalculoHorasService service = new CalculoHorasService();

    @Test
    void deveCalcularHorasNormaisEExtras() {
        RegistroPonto rp = new RegistroPonto();
        rp.setData(LocalDate.of(2026, 12, 15)); // segunda
        rp.setHoraEntrada(LocalTime.of(8, 0));
        rp.setHoraIntervaloInicio(LocalTime.of(12, 0));
        rp.setHoraIntervaloFim(LocalTime.of(13, 0));
        rp.setHoraSaida(LocalTime.of(18, 0)); // 9h trabalhadas

        CalculoHorasService.ResumoHoras resumo = service.calcular(List.of(rp));

        assertEquals(9.0, resumo.totalHoras(), 0.01);
        assertTrue(resumo.horasExtras() > 0);
        assertTrue(resumo.horasNormais() > 0);
    }

    @Test
    void deveCalcularDetalhadoComDomingo() {
        RegistroPonto domingo = new RegistroPonto();
        domingo.setData(LocalDate.of(2026, 12, 20)); // domingo
        domingo.setHoraEntrada(LocalTime.of(8, 0));
        domingo.setHoraSaida(LocalTime.of(12, 0)); // 4h

        CalculoHorasService.ResumoHorasDetalhado det = service.calcularDetalhado(List.of(domingo));

        assertEquals(4.0, det.totalHoras(), 0.01);
        assertTrue(det.horasExtras100() >= 0);
        assertTrue(det.horasExtras50() >= 0);
    }

    @Test
    void deveIgnorarIntervaloNulo() {
        RegistroPonto rp = new RegistroPonto();
        rp.setData(LocalDate.of(2026, 12, 16));
        rp.setHoraEntrada(LocalTime.of(8, 0));
        rp.setHoraSaida(LocalTime.of(12, 0));

        CalculoHorasService.ResumoHoras resumo = service.calcular(List.of(rp));
        assertEquals(4.0, resumo.totalHoras(), 0.01);
    }
}
