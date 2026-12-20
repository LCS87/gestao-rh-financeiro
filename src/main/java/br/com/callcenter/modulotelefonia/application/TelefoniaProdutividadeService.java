package br.com.callcenter.modulotelefonia.application;
import br.com.callcenter.modulotelefonia.api.dto.*;
import br.com.callcenter.modulotelefonia.domain.entity.*;
import br.com.callcenter.modulotelefonia.domain.repository.*;
import lombok.RequiredArgsConstructor; import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets; import java.security.MessageDigest; import java.time.*; import java.util.*;

@Service @RequiredArgsConstructor @Slf4j
public class TelefoniaProdutividadeService {
    private final DiscadorSessaoRepository sessaoRepository;
    private final DiscadorPausaRepository pausaRepository;
    private final DiscadorChamadaRepository chamadaRepository;
    private final MirrorDbClient mirrorDbClient;

    @Transactional(readOnly = true)
    public List<DiscadorSessaoResponse> listarSessoes(LocalDateTime inicio, LocalDateTime fim) {
        return sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(inicio, fim).stream().map(this::toResp).toList();
    }
    @Transactional(readOnly = true)
    public List<DiscadorPausaResponse> listarPausas(LocalDateTime inicio, LocalDateTime fim) {
        return pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim).stream().map(this::toResp).toList();
    }
    @Transactional(readOnly = true)
    public List<DiscadorChamadaResponse> listarChamadas(LocalDateTime inicio, LocalDateTime fim) {
        return chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim).stream().map(this::toResp).toList();
    }
    @Transactional(readOnly = true)
    public TelefoniaIndicadoresResponse indicadores(LocalDateTime inicio, LocalDateTime fim) {
        List<DiscadorChamada> chamadas = chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim);
        List<DiscadorPausa> pausas = pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim);
        List<DiscadorSessao> sessoes = sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(inicio, fim);
        long atendidas = chamadas.stream().filter(c -> "ATENDIDA".equalsIgnoreCase(c.getStatus()) || "ANSWERED".equalsIgnoreCase(c.getStatus())).count();
        long tempoFalado = chamadas.stream().mapToLong(c -> c.getDuracaoSegundos() == null ? 0 : c.getDuracaoSegundos()).sum();
        long tempoPausa = pausas.stream().mapToLong(p -> p.getDuracaoSegundos() == null ? 0 : p.getDuracaoSegundos()).sum();
        return new TelefoniaIndicadoresResponse(sessoes.size(), pausas.size(), chamadas.size(), atendidas, tempoFalado, tempoPausa);
    }

    @Transactional
    public SyncResultadoResponse sincronizarSessoes(LocalDateTime inicio, LocalDateTime fim) {
        List<Map<String, Object>> dados = mirrorDbClient.listarSessoes(inicio, fim);
        int ins=0, upd=0;
        for (Map<String,Object> m : dados) {
            String ext = str(m, "id", "external_id", "login_id", "session_id");
            DiscadorSessao e = (ext != null ? sessaoRepository.findBySourceAndExternalId("MIRROR_DB", ext).orElse(null) : null);
            boolean novo = e == null; if (novo) e = new DiscadorSessao();
            e.setSource("MIRROR_DB"); e.setExternalId(ext);
            e.setAgentId(str(m, "agent_id", "agentId", "id_agent"));
            e.setAgentName(str(m, "agent_name", "agentName", "name"));
            e.setLoginAt(dt(m, "login_at", "loginAt", "started_at", "start"));
            e.setLogoutAt(dt(m, "logout_at", "logoutAt", "ended_at", "end"));
            e.setDuracaoSegundos(intv(m, "duracao_segundos", "duration", "duration_seconds"));
            e.setPayloadHash(hash(m));
            sessaoRepository.save(e); if (novo) ins++; else upd++;
        }
        return new SyncResultadoResponse(mirrorDbClient.nomeFonte(), dados.size(), ins, upd, "Sincronizacao de sessoes concluida");
    }

    @Transactional
    public SyncResultadoResponse sincronizarPausas(LocalDateTime inicio, LocalDateTime fim) {
        List<Map<String, Object>> dados = mirrorDbClient.listarPausas(inicio, fim);
        int ins=0, upd=0;
        for (Map<String,Object> m : dados) {
            String ext = str(m, "id", "external_id", "work_break_interval_id", "break_id");
            DiscadorPausa e = (ext != null ? pausaRepository.findBySourceAndExternalId("MIRROR_DB", ext).orElse(null) : null);
            boolean novo = e == null; if (novo) e = new DiscadorPausa();
            e.setSource("MIRROR_DB"); e.setExternalId(ext);
            e.setAgentId(str(m, "agent_id", "agentId", "id_agent"));
            e.setAgentName(str(m, "agent_name", "agentName", "name"));
            e.setTipoPausa(str(m, "tipo_pausa", "work_break_id", "break_type", "type"));
            e.setInicioAt(dt(m, "inicio_at", "work_break_interval_start", "started_at", "start"));
            e.setFimAt(dt(m, "fim_at", "work_break_interval_end", "ended_at", "end"));
            e.setDuracaoSegundos(intv(m, "duracao_segundos", "duration", "duration_seconds"));
            e.setPayloadHash(hash(m));
            pausaRepository.save(e); if (novo) ins++; else upd++;
        }
        return new SyncResultadoResponse(mirrorDbClient.nomeFonte(), dados.size(), ins, upd, "Sincronizacao de pausas concluida");
    }

    @Transactional
    public SyncResultadoResponse sincronizarChamadas(LocalDateTime inicio, LocalDateTime fim) {
        List<Map<String, Object>> dados = mirrorDbClient.listarChamadas(inicio, fim);
        int ins=0, upd=0;
        for (Map<String,Object> m : dados) {
            String ext = str(m, "id", "external_id", "call_id");
            DiscadorChamada e = (ext != null ? chamadaRepository.findBySourceAndExternalId("MIRROR_DB", ext).orElse(null) : null);
            boolean novo = e == null; if (novo) e = new DiscadorChamada();
            e.setSource("MIRROR_DB"); e.setExternalId(ext);
            e.setAgentId(str(m, "agent_id", "agentId", "id_agent"));
            e.setAgentName(str(m, "agent_name", "agentName", "name"));
            e.setTelefone(str(m, "telefone", "phone", "number", "destination"));
            e.setDirecao(str(m, "direcao", "direction", "type"));
            e.setStatus(str(m, "status", "call_status"));
            e.setInicioAt(dt(m, "inicio_at", "started_at", "start", "call_date"));
            e.setFimAt(dt(m, "fim_at", "ended_at", "end"));
            e.setDuracaoSegundos(intv(m, "duracao_segundos", "duration", "billsec", "duration_seconds"));
            e.setCampanha(str(m, "campanha", "campaign", "campaign_name"));
            e.setQualificacao(str(m, "qualificacao", "qualification", "disposition"));
            e.setPayloadHash(hash(m));
            chamadaRepository.save(e); if (novo) ins++; else upd++;
        }
        return new SyncResultadoResponse(mirrorDbClient.nomeFonte(), dados.size(), ins, upd, "Sincronizacao de chamadas concluida");
    }

    private DiscadorSessaoResponse toResp(DiscadorSessao s){ return new DiscadorSessaoResponse(s.getId(), s.getSource(), s.getExternalId(), s.getAgentId(), s.getAgentName(), s.getFuncionarioId(), s.getLoginAt(), s.getLogoutAt(), s.getDuracaoSegundos(), s.getStatus()); }
    private DiscadorPausaResponse toResp(DiscadorPausa p){ return new DiscadorPausaResponse(p.getId(), p.getSource(), p.getExternalId(), p.getAgentId(), p.getAgentName(), p.getFuncionarioId(), p.getTipoPausa(), p.getInicioAt(), p.getFimAt(), p.getDuracaoSegundos()); }
    private DiscadorChamadaResponse toResp(DiscadorChamada c){ return new DiscadorChamadaResponse(c.getId(), c.getSource(), c.getExternalId(), c.getAgentId(), c.getAgentName(), c.getFuncionarioId(), c.getTelefone(), c.getDirecao(), c.getStatus(), c.getInicioAt(), c.getFimAt(), c.getDuracaoSegundos(), c.getCampanha(), c.getQualificacao()); }

    private String str(Map<String,Object> m, String... keys){ for(String k:keys){ Object v=m.get(k); if(v!=null && !String.valueOf(v).isBlank()) return String.valueOf(v);} return null; }
    private Integer intv(Map<String,Object> m, String... keys){ for(String k:keys){ Object v=m.get(k); if(v instanceof Number n) return n.intValue(); if(v!=null) try { return Integer.parseInt(String.valueOf(v)); } catch(Exception ignored){} } return null; }
    private LocalDateTime dt(Map<String,Object> m, String... keys){ for(String k:keys){ Object v=m.get(k); if(v==null) continue; try { return LocalDateTime.parse(String.valueOf(v).replace(" ", "T")); } catch(Exception ignored){} try { return OffsetDateTime.parse(String.valueOf(v)).toLocalDateTime(); } catch(Exception ignored){} } return null; }
    private String hash(Map<String,Object> m){ try { MessageDigest md = MessageDigest.getInstance("SHA-256"); byte[] h=md.digest(String.valueOf(m).getBytes(StandardCharsets.UTF_8)); StringBuilder sb=new StringBuilder(); for(byte b:h) sb.append(String.format("%02x",b)); return sb.toString(); } catch(Exception e){ return null; } }
}
