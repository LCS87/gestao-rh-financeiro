package br.com.callcenter.modulotelefonia.application;

import br.com.callcenter.modulotelefonia.api.dto.*;
import br.com.callcenter.modulotelefonia.domain.entity.*;
import br.com.callcenter.modulotelefonia.domain.repository.*;
import br.com.callcenter.modulorh.domain.entity.RegistroPonto;
import br.com.callcenter.modulorh.infrastructure.repository.RegistroPontoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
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

    private final LocalDateTime ini = LocalDateTime.of(2026,12,1,0,0);
    private final LocalDateTime fim = LocalDateTime.of(2026,12,1,23,59);

    @Test
    void listarEIndicadores() {
        DiscadorSessao s = new DiscadorSessao(); s.setId(UUID.randomUUID()); s.setLoginAt(ini); s.setStatus("OK");
        DiscadorPausa p = new DiscadorPausa(); p.setId(UUID.randomUUID()); p.setInicioAt(ini); p.setDuracaoSegundos(600);
        DiscadorChamada c1 = new DiscadorChamada(); c1.setId(UUID.randomUUID()); c1.setInicioAt(ini); c1.setStatus("ATENDIDA"); c1.setDuracaoSegundos(120);
        DiscadorChamada c2 = new DiscadorChamada(); c2.setId(UUID.randomUUID()); c2.setInicioAt(ini); c2.setStatus("PERDIDA"); c2.setDuracaoSegundos(30);
        when(sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(ini,fim)).thenReturn(List.of(s));
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(ini,fim)).thenReturn(List.of(p));
        when(chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(ini,fim)).thenReturn(List.of(c1,c2));

        assertEquals(1, service.listarSessoes(ini,fim).size());
        assertEquals(1, service.listarPausas(ini,fim).size());
        assertEquals(2, service.listarChamadas(ini,fim).size());
        TelefoniaIndicadoresResponse ind = service.indicadores(ini,fim);
        assertEquals(1, ind.totalSessoes());
        assertEquals(2, ind.totalChamadas());
        assertEquals(1, ind.chamadasAtendidas());
        assertEquals(150, ind.tempoTotalFaladoSegundos());
        assertEquals(600, ind.tempoTotalPausaSegundos());
    }

    @Test
    void sincronizarSessoes_novoEExistente() {
        Map<String,Object> m = new HashMap<>();
        m.put("id", "ext1"); m.put("agent_id", "A1"); m.put("agent_name", "Agente"); m.put("login_at", "2026-12-01T08:00:00"); m.put("logout_at", "2026-12-01T12:00:00"); m.put("duration", 14400);
        when(mirrorDbClient.listarSessoes(ini,fim)).thenReturn(List.of(m));
        when(mirrorDbClient.nomeFonte()).thenReturn("MIRROR_DB");
        when(sessaoRepository.findBySourceAndExternalId("MIRROR_DB","ext1")).thenReturn(Optional.empty());
        when(agenteFuncionarioRepository.findBySourceAndAgentId("MIRROR_DB","A1")).thenReturn(Optional.empty());
        when(agenteFuncionarioRepository.findBySourceAndAgentId("MIRROR_DB","A1")).thenReturn(Optional.empty());
        when(sessaoRepository.save(any())).thenAnswer(i->i.getArgument(0));

        SyncResultadoResponse r = service.sincronizarSessoes(ini,fim);
        assertEquals(1, r.recebidos());
        assertEquals(1, r.inseridos());
    }

    @Test
    void sincronizarPausas_eChamadas() {
        Map<String,Object> pausa = Map.of("id","p1","agent_id","A1","work_break_id","DESCANSO","work_break_interval_start","2026-12-01T10:00:00","work_break_interval_end","2026-12-01T10:20:00","duration",1200);
        when(mirrorDbClient.listarPausas(ini,fim)).thenReturn(List.of(pausa));
        when(mirrorDbClient.nomeFonte()).thenReturn("MIRROR_DB");
        when(pausaRepository.findBySourceAndExternalId("MIRROR_DB","p1")).thenReturn(Optional.empty());
        when(agenteFuncionarioRepository.findBySourceAndAgentId(anyString(), anyString())).thenReturn(Optional.empty());
        when(pausaRepository.save(any())).thenAnswer(i->i.getArgument(0));
        SyncResultadoResponse rp = service.sincronizarPausas(ini,fim);
        assertEquals(1, rp.inseridos());

        Map<String,Object> chamada = new HashMap<>();
        chamada.put("call_id","c1"); chamada.put("agent_id","A1"); chamada.put("phone","1199"); chamada.put("direction","OUT"); chamada.put("status","ANSWERED");
        chamada.put("started_at","2026-12-01T11:00:00"); chamada.put("ended_at","2026-12-01T11:05:00"); chamada.put("billsec",300);
        when(mirrorDbClient.listarChamadas(ini,fim)).thenReturn(List.of(chamada));
        when(chamadaRepository.findBySourceAndExternalId("MIRROR_DB","c1")).thenReturn(Optional.empty());
        when(chamadaRepository.save(any())).thenAnswer(i->i.getArgument(0));
        SyncResultadoResponse rc = service.sincronizarChamadas(ini,fim);
        assertEquals(1, rc.inseridos());
    }

    @Test
    void registrarManual_criaOuAtualiza() {
        when(agenteFuncionarioRepository.findBySourceAndAgentId(anyString(), anyString())).thenReturn(Optional.empty());
        when(sessaoRepository.findBySourceAndExternalId("MANUAL","e1")).thenReturn(Optional.empty());
        when(sessaoRepository.save(any())).thenAnswer(i->{ DiscadorSessao s=i.getArgument(0); s.setId(UUID.randomUUID()); return s; });
        DiscadorSessaoResponse s = service.registrarSessaoManual(new DiscadorSessaoRequest("e1","A1","Ag",null,ini,fim,3600,"OK"));
        assertNotNull(s.id());

        when(pausaRepository.findBySourceAndExternalId("MANUAL","p1")).thenReturn(Optional.empty());
        when(pausaRepository.save(any())).thenAnswer(i->{ DiscadorPausa p=i.getArgument(0); p.setId(UUID.randomUUID()); return p; });
        DiscadorPausaResponse p = service.registrarPausaManual(new DiscadorPausaRequest("p1","A1","Ag",null,"DESCANSO",ini,fim,1200));
        assertEquals("PAUSA_DESCANSO", p.classificacaoNr17());

        when(chamadaRepository.findBySourceAndExternalId("MANUAL","c1")).thenReturn(Optional.empty());
        when(chamadaRepository.save(any())).thenAnswer(i->{ DiscadorChamada c=i.getArgument(0); c.setId(UUID.randomUUID()); return c; });
        DiscadorChamadaResponse c = service.registrarChamadaManual(new DiscadorChamadaRequest("c1","A1","Ag",null,"1199","OUT","ATENDIDA",ini,fim,300,"camp","q"));
        assertEquals("ATENDIDA", c.status());
    }

    @Test
    void conciliarPonto_semSessao_e_comAtraso() {
        UUID funcId = UUID.randomUUID();
        RegistroPonto ponto = new RegistroPonto();
        ponto.setData(LocalDate.of(2026,12,1));
        ponto.setHoraEntrada(LocalTime.of(8,0));
        ponto.setHoraSaida(LocalTime.of(17,0));
        when(registroPontoRepository.findByFuncionarioIdAndDataBetweenOrderByData(eq(funcId), any(), any())).thenReturn(List.of(ponto));
        DiscadorAgenteFuncionario vinc = new DiscadorAgenteFuncionario(); vinc.setAgentId("A1"); vinc.setFuncionarioId(funcId); vinc.setAtivo(true);
        when(agenteFuncionarioRepository.findByFuncionarioIdAndAtivoTrue(funcId)).thenReturn(List.of(vinc));

        DiscadorSessao sessao = new DiscadorSessao(); sessao.setAgentId("A1"); sessao.setLoginAt(LocalDateTime.of(2026,12,1,8,30)); sessao.setLogoutAt(LocalDateTime.of(2026,12,1,17,0));
        when(sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(any(), any())).thenReturn(List.of(sessao));
        DiscadorPausa pausa = new DiscadorPausa(); pausa.setAgentId("A1"); pausa.setInicioAt(LocalDateTime.of(2026,12,1,12,0)); pausa.setDuracaoSegundos(1200);
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(any(), any())).thenReturn(List.of(pausa));
        DiscadorChamada chamada = new DiscadorChamada(); chamada.setAgentId("A1"); chamada.setInicioAt(LocalDateTime.of(2026,12,1,9,0));
        when(chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(any(), any())).thenReturn(List.of(chamada));

        List<ConciliacaoPontoDiscadorResponse> out = service.conciliarPonto(funcId, LocalDate.of(2026,12,1), LocalDate.of(2026,12,1));
        assertEquals(1, out.size());
        assertTrue(out.get(0).observacao().contains("após entrada"));
        assertEquals(20, out.get(0).minutosPausaDiscador());
        assertEquals(1, out.get(0).totalChamadas());
    }

    @Test
    void resumoProdutividadePorAgente_agrega() {
        DiscadorSessao s = new DiscadorSessao(); s.setAgentId("A1"); s.setAgentName("Ag"); s.setDuracaoSegundos(3600);
        when(sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(ini,fim)).thenReturn(List.of(s));
        DiscadorPausa p = new DiscadorPausa(); p.setAgentId("A1"); p.setDuracaoSegundos(600);
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(ini,fim)).thenReturn(List.of(p));
        DiscadorChamada c = new DiscadorChamada(); c.setAgentId("A1"); c.setStatus("ANSWERED"); c.setDuracaoSegundos(120);
        when(chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(ini,fim)).thenReturn(List.of(c));

        List<ProdutividadeAgenteResponse> out = service.resumoProdutividadePorAgente(ini,fim);
        assertEquals(1, out.size());
        assertEquals(1, out.get(0).totalSessoes());
        assertEquals(1, out.get(0).chamadasAtendidas());
        assertEquals(120, out.get(0).tmaSegundos());
    }

    @Test
    void resumoNr17_classifica() {
        DiscadorPausa descanso = new DiscadorPausa(); descanso.setAgentId("A1"); descanso.setInicioAt(LocalDateTime.of(2026,12,1,10,0)); descanso.setDuracaoSegundos(1200); descanso.setClassificacaoNr17("PAUSA_DESCANSO");
        DiscadorPausa outra = new DiscadorPausa(); outra.setAgentId("A1"); outra.setInicioAt(LocalDateTime.of(2026,12,1,15,0)); outra.setDuracaoSegundos(300); outra.setClassificacaoNr17("PESSOAL");
        DiscadorPausa semClass = new DiscadorPausa(); semClass.setAgentId("A2"); semClass.setInicioAt(LocalDateTime.of(2026,12,1,11,0)); semClass.setDuracaoSegundos(600); semClass.setClassificacaoNr17("OUTRA");
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(ini,fim)).thenReturn(List.of(descanso, outra, semClass));

        List<Nr17ResumoResponse> out = service.resumoNr17(ini,fim);
        assertEquals(2, out.size());
        Nr17ResumoResponse a1 = out.stream().filter(r -> "A1".equals(r.agentId())).findFirst().orElseThrow();
        assertEquals(20, a1.minutosPausaDescanso());
        assertEquals("OK", a1.observacao());
        Nr17ResumoResponse a2 = out.stream().filter(r -> "A2".equals(r.agentId())).findFirst().orElseThrow();
        assertTrue(a2.observacao().contains("Sem pausa"));
    }

    @Test
    void sincronizarSessoes_atualizaExistente_eSemExternalId() {
        Map<String,Object> m1 = new HashMap<>(); m1.put("id","ext1"); m1.put("agent_id","A1"); m1.put("login_at","2026-12-01T08:00:00");
        DiscadorSessao existente = new DiscadorSessao(); existente.setId(UUID.randomUUID());
        when(mirrorDbClient.listarSessoes(ini,fim)).thenReturn(List.of(m1));
        when(mirrorDbClient.nomeFonte()).thenReturn("MIRROR_DB");
        when(sessaoRepository.findBySourceAndExternalId("MIRROR_DB","ext1")).thenReturn(Optional.of(existente));
        when(agenteFuncionarioRepository.findBySourceAndAgentId(anyString(), anyString())).thenReturn(Optional.empty());
        when(sessaoRepository.save(any())).thenAnswer(i->i.getArgument(0));

        SyncResultadoResponse r = service.sincronizarSessoes(ini,fim);
        assertEquals(1, r.atualizados());
        assertEquals(0, r.inseridos());
    }

    @Test
    void conciliarPonto_semSessao() {
        UUID funcId = UUID.randomUUID();
        RegistroPonto ponto = new RegistroPonto();
        ponto.setData(LocalDate.of(2026,12,1));
        ponto.setHoraEntrada(LocalTime.of(8,0));
        when(registroPontoRepository.findByFuncionarioIdAndDataBetweenOrderByData(eq(funcId), any(), any())).thenReturn(List.of(ponto));
        when(agenteFuncionarioRepository.findByFuncionarioIdAndAtivoTrue(funcId)).thenReturn(List.of());
        when(sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(any(), any())).thenReturn(List.of());
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(any(), any())).thenReturn(List.of());
        when(chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(any(), any())).thenReturn(List.of());

        List<ConciliacaoPontoDiscadorResponse> out = service.conciliarPonto(funcId, LocalDate.of(2026,12,1), LocalDate.of(2026,12,1));
        assertEquals(1, out.size());
        assertTrue(out.get(0).observacao().contains("Sem sess"));
    }

    @Test
    void sincronizarChamadas_atualiza_eCamposNulos() {
        Map<String,Object> chamada = new HashMap<>();
        chamada.put("call_id","c1"); chamada.put("agent_id","A1"); chamada.put("status","ANSWERED");
        chamada.put("started_at","2026-12-01 11:00:00"); chamada.put("duration","300");
        DiscadorChamada existente = new DiscadorChamada(); existente.setId(UUID.randomUUID());
        when(mirrorDbClient.listarChamadas(ini,fim)).thenReturn(List.of(chamada));
        when(mirrorDbClient.nomeFonte()).thenReturn("MIRROR_DB");
        when(chamadaRepository.findBySourceAndExternalId("MIRROR_DB","c1")).thenReturn(Optional.of(existente));
        when(agenteFuncionarioRepository.findBySourceAndAgentId(anyString(), anyString())).thenReturn(Optional.empty());
        when(chamadaRepository.save(any())).thenAnswer(i->i.getArgument(0));

        SyncResultadoResponse r = service.sincronizarChamadas(ini,fim);
        assertEquals(1, r.atualizados());
    }

    @Test
    void registrarPausaManual_classificacoesNr17() {
        when(agenteFuncionarioRepository.findBySourceAndAgentId(anyString(), anyString())).thenReturn(Optional.empty());
        when(pausaRepository.findBySourceAndExternalId(anyString(), anyString())).thenReturn(Optional.empty());
        when(pausaRepository.save(any())).thenAnswer(i->{ DiscadorPausa p=i.getArgument(0); p.setId(UUID.randomUUID()); return p; });

        assertEquals("REFEICAO", service.registrarPausaManual(new DiscadorPausaRequest("p2","A1","Ag",null,"ALMOCO",ini,fim,3600)).classificacaoNr17());
        assertEquals("PESSOAL", service.registrarPausaManual(new DiscadorPausaRequest("p3","A1","Ag",null,"BANHEIRO",ini,fim,300)).classificacaoNr17());
        assertEquals("TREINAMENTO", service.registrarPausaManual(new DiscadorPausaRequest("p4","A1","Ag",null,"TREINAMENTO",ini,fim,1800)).classificacaoNr17());
        assertEquals("OUTRA", service.registrarPausaManual(new DiscadorPausaRequest("p5","A1","Ag",null,"SISTEMA",ini,fim,100)).classificacaoNr17());
        assertEquals("NAO_CLASSIFICADA", service.registrarPausaManual(new DiscadorPausaRequest("p6","A1","Ag",null,null,ini,fim,100)).classificacaoNr17());
    }

    @Test
    void resumoNr17_semDescanso_abaixo20min() {
        DiscadorPausa curto = new DiscadorPausa(); curto.setAgentId("A1"); curto.setInicioAt(LocalDateTime.of(2026,12,1,10,0)); curto.setDuracaoSegundos(600); curto.setClassificacaoNr17("PAUSA_DESCANSO");
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(ini,fim)).thenReturn(List.of(curto));
        List<Nr17ResumoResponse> out = service.resumoNr17(ini,fim);
        assertTrue(out.get(0).observacao().contains("abaixo de 20"));
    }

    @Test
    void sincronizarPausas_atualiza_eResolveFuncionarioPorVinculo() {
        Map<String,Object> pausa = new HashMap<>();
        pausa.put("id","p1"); pausa.put("agent_id","A1"); pausa.put("work_break_id","DESCANSO");
        pausa.put("work_break_interval_start","2026-12-01T10:00:00+00:00"); pausa.put("duration","600");
        DiscadorPausa existente = new DiscadorPausa(); existente.setId(UUID.randomUUID());
        DiscadorAgenteFuncionario vinc = new DiscadorAgenteFuncionario(); vinc.setFuncionarioId(UUID.randomUUID()); vinc.setAtivo(true);
        when(mirrorDbClient.listarPausas(ini,fim)).thenReturn(List.of(pausa));
        when(mirrorDbClient.nomeFonte()).thenReturn("MIRROR_DB");
        when(pausaRepository.findBySourceAndExternalId("MIRROR_DB","p1")).thenReturn(Optional.of(existente));
        when(agenteFuncionarioRepository.findBySourceAndAgentId("MIRROR_DB","A1")).thenReturn(Optional.of(vinc));
        when(pausaRepository.save(any())).thenAnswer(i->i.getArgument(0));

        SyncResultadoResponse r = service.sincronizarPausas(ini,fim);
        assertEquals(1, r.atualizados());
    }

    @Test
    void sincronizarSessoes_semExternalId_eVinculoInativo() {
        Map<String,Object> m = new HashMap<>(); m.put("agent_id","A1"); m.put("login_at","2026-12-01T08:00:00"); m.put("duration","x"); // duration invalida
        DiscadorAgenteFuncionario vinc = new DiscadorAgenteFuncionario(); vinc.setFuncionarioId(UUID.randomUUID()); vinc.setAtivo(false);
        when(mirrorDbClient.listarSessoes(ini,fim)).thenReturn(List.of(m));
        when(mirrorDbClient.nomeFonte()).thenReturn("MIRROR_DB");
        when(agenteFuncionarioRepository.findBySourceAndAgentId("MIRROR_DB","A1")).thenReturn(Optional.of(vinc));
        when(sessaoRepository.save(any())).thenAnswer(i->i.getArgument(0));

        SyncResultadoResponse r = service.sincronizarSessoes(ini,fim);
        assertEquals(1, r.inseridos());
    }

    @Test
    void conciliarPonto_okQuandoLoginNoHorario() {
        UUID funcId = UUID.randomUUID();
        RegistroPonto ponto = new RegistroPonto();
        ponto.setData(LocalDate.of(2026,12,1));
        ponto.setHoraEntrada(LocalTime.of(8,0));
        ponto.setHoraSaida(LocalTime.of(17,0));
        when(registroPontoRepository.findByFuncionarioIdAndDataBetweenOrderByData(eq(funcId), any(), any())).thenReturn(List.of(ponto));
        when(agenteFuncionarioRepository.findByFuncionarioIdAndAtivoTrue(funcId)).thenReturn(List.of());
        DiscadorSessao sessao = new DiscadorSessao(); sessao.setFuncionarioId(funcId); sessao.setLoginAt(LocalDateTime.of(2026,12,1,8,5)); sessao.setLogoutAt(LocalDateTime.of(2026,12,1,17,0));
        when(sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(any(), any())).thenReturn(List.of(sessao));
        when(pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(any(), any())).thenReturn(List.of());
        when(chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(any(), any())).thenReturn(List.of());

        List<ConciliacaoPontoDiscadorResponse> out = service.conciliarPonto(funcId, LocalDate.of(2026,12,1), LocalDate.of(2026,12,1));
        assertEquals("OK", out.get(0).observacao());
    }

    @Test
    void registrarManual_atualizaExistente_eVinculoExistente() {
        UUID funcId = UUID.randomUUID();
        DiscadorSessao existente = new DiscadorSessao(); existente.setId(UUID.randomUUID());
        when(sessaoRepository.findBySourceAndExternalId("MANUAL","e1")).thenReturn(Optional.of(existente));
        when(sessaoRepository.save(any())).thenAnswer(i->i.getArgument(0));
        DiscadorSessaoResponse s = service.registrarSessaoManual(new DiscadorSessaoRequest("e1","A1","Ag",funcId,ini,fim,3600,null));
        assertEquals("REGISTRADO", s.status());

        DiscadorAgenteFuncionario vinc = new DiscadorAgenteFuncionario(); vinc.setId(UUID.randomUUID());
        when(agenteFuncionarioRepository.findBySourceAndAgentId("MIRROR_DB","A1")).thenReturn(Optional.of(vinc));
        when(agenteFuncionarioRepository.save(any())).thenAnswer(i->i.getArgument(0));
        DiscadorAgenteFuncionarioResponse r = service.vincularAgente(new DiscadorAgenteFuncionarioRequest(null,"A1","Ag",funcId,null,"obs"));
        assertEquals("A1", r.agentId());
    }

    @Test
    void vincularAgente_cria() {
        when(agenteFuncionarioRepository.findBySourceAndAgentId("MIRROR_DB","A1")).thenReturn(Optional.empty());
        when(agenteFuncionarioRepository.save(any())).thenAnswer(i->{ DiscadorAgenteFuncionario e=i.getArgument(0); e.setId(UUID.randomUUID()); return e; });
        DiscadorAgenteFuncionarioResponse r = service.vincularAgente(new DiscadorAgenteFuncionarioRequest("MIRROR_DB","A1","Ag",UUID.randomUUID(),true,null));
        assertEquals("A1", r.agentId());
        assertTrue(r.ativo());
    }
}
