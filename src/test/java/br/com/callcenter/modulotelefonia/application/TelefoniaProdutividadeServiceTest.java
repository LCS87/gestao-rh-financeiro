package br.com.callcenter.modulotelefonia.application;

import br.com.callcenter.modulotelefonia.api.dto.*;
import br.com.callcenter.modulotelefonia.domain.entity.*;
import br.com.callcenter.modulotelefonia.domain.repository.*;
import br.com.callcenter.modulorh.infrastructure.repository.RegistroPontoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelefoniaProdutividadeServiceTest {

    @Mock private DiscadorSessaoRepository sessaoRepository;
    @Mock private DiscadorPausaRepository pausaRepository;
    @Mock private DiscadorChamadaRepository chamadaRepository;
    @Mock private DiscadorAgenteFuncionarioRepository agenteFuncionarioRepository;
    @Mock private RegistroPontoRepository registroPontoRepository;
    @Mock private MirrorDbClient mirrorDbClient;
    @InjectMocks private TelefoniaProdutividadeService service;

    @Test
    void deveCalcularResumoProdutividadePorAgente() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 20, 23, 59);
        UUID funcId = UUID.randomUUID();

        DiscadorSessao s = new DiscadorSessao();
        s.setFuncionarioId(funcId); s.setAgentId("A1"); s.setAgentName("Ana"); s.setDuracaoSegundos(3600);

        DiscadorPausa p = new DiscadorPausa();
        p.setFuncionarioId(funcId); p.setAgentId("A1"); p.setAgentName("Ana"); p.setDuracaoSegundos(600);
        p.setInicioAt(inicio.plusHours(2)); p.setClassificacaoNr17("PAUSA_DESCANSO");

        DiscadorChamada c = new DiscadorChamada();
        c.setFuncionarioId(funcId); c.setAgentId("A1"); c.setAgentName("Ana"); c.setDuracaoSegundos(120); c.setStatus("ATENDIDA");

        when(sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(inicio, fim)).thenReturn(List.of(s));
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim)).thenReturn(List.of(p));
        when(chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim)).thenReturn(List.of(c));

        List<ProdutividadeAgenteResponse> resumo = service.resumoProdutividadePorAgente(inicio, fim);

        assertEquals(1, resumo.size());
        ProdutividadeAgenteResponse r = resumo.get(0);
        assertEquals(funcId, r.funcionarioId());
        assertEquals(1, r.totalSessoes());
        assertEquals(3600, r.tempoLogadoSegundos());
        assertEquals(1, r.totalPausas());
        assertEquals(1, r.totalChamadas());
        assertEquals(1, r.chamadasAtendidas());
        assertEquals(120, r.tmaSegundos());
    }

    @Test
    void deveCalcularResumoNr17() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 20, 23, 59);

        DiscadorPausa descanso = new DiscadorPausa();
        descanso.setAgentId("A1"); descanso.setInicioAt(LocalDateTime.of(2026, 12, 20, 10, 0));
        descanso.setDuracaoSegundos(1200); descanso.setClassificacaoNr17("PAUSA_DESCANSO");

        DiscadorPausa pessoal = new DiscadorPausa();
        pessoal.setAgentId("A1"); pessoal.setInicioAt(LocalDateTime.of(2026, 12, 20, 15, 0));
        pessoal.setDuracaoSegundos(300); pessoal.setClassificacaoNr17("PESSOAL");

        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim)).thenReturn(List.of(descanso, pessoal));

        List<Nr17ResumoResponse> resumo = service.resumoNr17(inicio, fim);

        assertEquals(1, resumo.size());
        Nr17ResumoResponse r = resumo.get(0);
        assertEquals(LocalDate.of(2026, 12, 20), r.dia());
        assertEquals(1, r.qtdPausasDescanso());
        assertEquals(20, r.minutosPausaDescanso());
        assertEquals(1, r.qtdPausasOutras());
        assertEquals("OK", r.observacao());
    }
}
