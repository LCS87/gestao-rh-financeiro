package br.com.callcenter.modulorh.application;

import br.com.callcenter.modulorh.domain.entity.RegistroPonto;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AfdServiceTest {

    private final AfdService service = new AfdService();

    @Test
    void deveGerarAfdComHeaderRegistrosETrailer() {
        RegistroPonto rp = new RegistroPonto();
        rp.setFuncionarioId(UUID.randomUUID());
        rp.setData(LocalDate.of(2026, 12, 20));
        rp.setHoraEntrada(LocalTime.of(8, 0, 0));
        rp.setHoraIntervaloInicio(LocalTime.of(12, 0, 0));
        rp.setHoraIntervaloFim(LocalTime.of(13, 0, 0));
        rp.setHoraSaida(LocalTime.of(17, 0, 0));
        rp.setObservacoes("ok|teste\nlinha");

        String afd = service.gerarAfd(List.of(rp), "Joao", "MAT001", "12.345.678/0001-90");

        assertTrue(afd.startsWith("A|gestao-rh-financeiro|12345678000190|Joao"));
        assertTrue(afd.contains("|20122026|080000|120000|130000|170000|MAT001|ok/teste linha"));
        assertTrue(afd.trim().endsWith("T|4"));
    }

    @Test
    void deveGerarAfdVazio() {
        String afd = service.gerarAfd(List.of(), "Maria", null, null);
        assertTrue(afd.contains("A|gestao-rh-financeiro||Maria"));
        assertTrue(afd.trim().endsWith("T|0"));
    }
}
