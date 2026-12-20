package br.com.callcenter.modulotelefonia.application;
import br.com.callcenter.modulotelefonia.api.dto.*;
import br.com.callcenter.modulotelefonia.domain.entity.*;
import br.com.callcenter.modulotelefonia.domain.repository.*;
import br.com.callcenter.modulorh.domain.entity.RegistroPonto;
import br.com.callcenter.modulorh.infrastructure.repository.RegistroPontoRepository;
import lombok.RequiredArgsConstructor; import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets; import java.security.MessageDigest; import java.time.*; import java.util.*;

@Service @RequiredArgsConstructor @Slf4j
public class TelefoniaProdutividadeService {
    private final DiscadorSessaoRepository sessaoRepository;
    private final DiscadorPausaRepository pausaRepository;
    private final DiscadorChamadaRepository chamadaRepository;
    private final DiscadorAgenteFuncionarioRepository agenteFuncionarioRepository;
    private final RegistroPontoRepository registroPontoRepository;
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
            e.setFuncionarioId(resolveFuncionario(null, e.getAgentId(), "MIRROR_DB"));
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
            e.setClassificacaoNr17(classificarNr17(e.getTipoPausa()));
            e.setFuncionarioId(resolveFuncionario(null, e.getAgentId(), "MIRROR_DB"));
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
            e.setFuncionarioId(resolveFuncionario(null, e.getAgentId(), "MIRROR_DB"));
            e.setPayloadHash(hash(m));
            chamadaRepository.save(e); if (novo) ins++; else upd++;
        }
        return new SyncResultadoResponse(mirrorDbClient.nomeFonte(), dados.size(), ins, upd, "Sincronizacao de chamadas concluida");
    }

    @Transactional
    public DiscadorSessaoResponse registrarSessaoManual(DiscadorSessaoRequest req) {
        DiscadorSessao e = (req.externalId() != null ? sessaoRepository.findBySourceAndExternalId("MANUAL", req.externalId()).orElse(null) : null);
        if (e == null) e = new DiscadorSessao();
        e.setSource("MANUAL"); e.setExternalId(req.externalId()); e.setAgentId(req.agentId()); e.setAgentName(req.agentName());
        e.setFuncionarioId(resolveFuncionario(req.funcionarioId(), req.agentId(), "MANUAL"));
        e.setLoginAt(req.loginAt()); e.setLogoutAt(req.logoutAt()); e.setDuracaoSegundos(req.duracaoSegundos());
        e.setStatus(req.status() == null ? "REGISTRADO" : req.status());
        return toResp(sessaoRepository.save(e));
    }
    @Transactional
    public DiscadorPausaResponse registrarPausaManual(DiscadorPausaRequest req) {
        DiscadorPausa e = (req.externalId() != null ? pausaRepository.findBySourceAndExternalId("MANUAL", req.externalId()).orElse(null) : null);
        if (e == null) e = new DiscadorPausa();
        e.setSource("MANUAL"); e.setExternalId(req.externalId()); e.setAgentId(req.agentId()); e.setAgentName(req.agentName());
        e.setFuncionarioId(resolveFuncionario(req.funcionarioId(), req.agentId(), "MANUAL"));
        e.setTipoPausa(req.tipoPausa()); e.setInicioAt(req.inicioAt()); e.setFimAt(req.fimAt()); e.setDuracaoSegundos(req.duracaoSegundos());
        e.setClassificacaoNr17(classificarNr17(req.tipoPausa()));
        return toResp(pausaRepository.save(e));
    }
    @Transactional
    public DiscadorChamadaResponse registrarChamadaManual(DiscadorChamadaRequest req) {
        DiscadorChamada e = (req.externalId() != null ? chamadaRepository.findBySourceAndExternalId("MANUAL", req.externalId()).orElse(null) : null);
        if (e == null) e = new DiscadorChamada();
        e.setSource("MANUAL"); e.setExternalId(req.externalId()); e.setAgentId(req.agentId()); e.setAgentName(req.agentName());
        e.setFuncionarioId(resolveFuncionario(req.funcionarioId(), req.agentId(), "MANUAL"));
        e.setTelefone(req.telefone()); e.setDirecao(req.direcao()); e.setStatus(req.status());
        e.setInicioAt(req.inicioAt()); e.setFimAt(req.fimAt()); e.setDuracaoSegundos(req.duracaoSegundos());
        e.setCampanha(req.campanha()); e.setQualificacao(req.qualificacao());
        return toResp(chamadaRepository.save(e));
    }
    @Transactional(readOnly = true)
    public List<ConciliacaoPontoDiscadorResponse> conciliarPonto(UUID funcionarioId, LocalDate inicio, LocalDate fim) {
        List<RegistroPonto> pontos = registroPontoRepository.findByFuncionarioIdAndDataBetweenOrderByData(funcionarioId, inicio, fim);
        List<DiscadorAgenteFuncionario> vinculos = agenteFuncionarioRepository.findByFuncionarioIdAndAtivoTrue(funcionarioId);
        Set<String> agentIds = new HashSet<>();
        for (DiscadorAgenteFuncionario v : vinculos) agentIds.add(v.getAgentId());
        LocalDateTime iniDt = inicio.atStartOfDay();
        LocalDateTime fimDt = fim.plusDays(1).atStartOfDay().minusNanos(1);
        List<DiscadorSessao> sessoes = sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(iniDt, fimDt).stream()
                .filter(s -> funcionarioId.equals(s.getFuncionarioId()) || (s.getAgentId() != null && agentIds.contains(s.getAgentId())))
                .toList();
        List<DiscadorPausa> pausas = pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(iniDt, fimDt).stream()
                .filter(p -> funcionarioId.equals(p.getFuncionarioId()) || (p.getAgentId() != null && agentIds.contains(p.getAgentId())))
                .toList();
        List<DiscadorChamada> chamadas = chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(iniDt, fimDt).stream()
                .filter(c -> funcionarioId.equals(c.getFuncionarioId()) || (c.getAgentId() != null && agentIds.contains(c.getAgentId())))
                .toList();

        Map<LocalDate, List<DiscadorSessao>> sessoesPorDia = new HashMap<>();
        for (DiscadorSessao s : sessoes) { LocalDate d = s.getLoginAt() != null ? s.getLoginAt().toLocalDate() : null; if (d != null) sessoesPorDia.computeIfAbsent(d, k -> new ArrayList<>()).add(s); }
        Map<LocalDate, Long> pausaMinPorDia = new HashMap<>();
        for (DiscadorPausa p : pausas) { LocalDate d = p.getInicioAt() != null ? p.getInicioAt().toLocalDate() : null; if (d != null) pausaMinPorDia.merge(d, (long) (p.getDuracaoSegundos() == null ? 0 : p.getDuracaoSegundos()) / 60, Long::sum); }
        Map<LocalDate, Long> chamadasPorDia = new HashMap<>();
        for (DiscadorChamada c : chamadas) { LocalDate d = c.getInicioAt() != null ? c.getInicioAt().toLocalDate() : null; if (d != null) chamadasPorDia.merge(d, 1L, Long::sum); }

        List<ConciliacaoPontoDiscadorResponse> out = new ArrayList<>();
        for (RegistroPonto p : pontos) {
            List<DiscadorSessao> sDia = sessoesPorDia.getOrDefault(p.getData(), List.of());
            LocalDateTime primeiroLogin = sDia.stream().map(DiscadorSessao::getLoginAt).filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
            LocalDateTime ultimoLogout = sDia.stream().map(DiscadorSessao::getLogoutAt).filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);
            String obs;
            if (sDia.isEmpty()) obs = "Sem sessão de discador para o dia com ponto registrado";
            else if (p.getHoraEntrada() != null && primeiroLogin != null && primeiroLogin.toLocalTime().isAfter(p.getHoraEntrada().plusMinutes(10))) obs = "Login no discador após entrada no ponto (>10min)";
            else obs = "OK";
            String agentId = vinculos.isEmpty() ? null : vinculos.get(0).getAgentId();
            out.add(new ConciliacaoPontoDiscadorResponse(funcionarioId, agentId, p.getData(), primeiroLogin, ultimoLogout,
                    p.getHoraEntrada() != null ? p.getHoraEntrada().toString() : null,
                    p.getHoraSaida() != null ? p.getHoraSaida().toString() : null,
                    pausaMinPorDia.getOrDefault(p.getData(), 0L), chamadasPorDia.getOrDefault(p.getData(), 0L), obs));
        }
        return out;
    }

    @Transactional
    public DiscadorAgenteFuncionarioResponse vincularAgente(DiscadorAgenteFuncionarioRequest req) {
        DiscadorAgenteFuncionario e = agenteFuncionarioRepository.findBySourceAndAgentId(req.source() == null ? "MIRROR_DB" : req.source(), req.agentId()).orElse(null);
        if (e == null) e = new DiscadorAgenteFuncionario();
        e.setSource(req.source() == null ? "MIRROR_DB" : req.source());
        e.setAgentId(req.agentId()); e.setAgentName(req.agentName()); e.setFuncionarioId(req.funcionarioId());
        e.setAtivo(req.ativo() == null || req.ativo()); e.setObservacoes(req.observacoes());
        e = agenteFuncionarioRepository.save(e);
        return new DiscadorAgenteFuncionarioResponse(e.getId(), e.getSource(), e.getAgentId(), e.getAgentName(), e.getFuncionarioId(), e.getAtivo(), e.getObservacoes());
    }

    @Transactional(readOnly = true)
    public List<ProdutividadeAgenteResponse> resumoProdutividadePorAgente(LocalDateTime inicio, LocalDateTime fim) {
        List<DiscadorSessao> sessoes = sessaoRepository.findByLoginAtBetweenOrderByLoginAtDesc(inicio, fim);
        List<DiscadorPausa> pausas = pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim);
        List<DiscadorChamada> chamadas = chamadaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim);

        Map<String, ProdAgg> map = new LinkedHashMap<>();
        for (DiscadorSessao s : sessoes) {
            ProdAgg a = map.computeIfAbsent(chave(s.getFuncionarioId(), s.getAgentId(), s.getAgentName()), k -> new ProdAgg(s.getFuncionarioId(), s.getAgentId(), s.getAgentName()));
            a.totalSessoes++; a.tempoLogadoSegundos += nullToZero(s.getDuracaoSegundos());
            if (a.agentName == null) a.agentName = s.getAgentName();
        }
        for (DiscadorPausa p : pausas) {
            ProdAgg a = map.computeIfAbsent(chave(p.getFuncionarioId(), p.getAgentId(), p.getAgentName()), k -> new ProdAgg(p.getFuncionarioId(), p.getAgentId(), p.getAgentName()));
            a.totalPausas++; a.tempoPausaSegundos += nullToZero(p.getDuracaoSegundos());
            if (a.agentName == null) a.agentName = p.getAgentName();
        }
        for (DiscadorChamada c : chamadas) {
            ProdAgg a = map.computeIfAbsent(chave(c.getFuncionarioId(), c.getAgentId(), c.getAgentName()), k -> new ProdAgg(c.getFuncionarioId(), c.getAgentId(), c.getAgentName()));
            a.totalChamadas++; a.tempoFaladoSegundos += nullToZero(c.getDuracaoSegundos());
            if ("ATENDIDA".equalsIgnoreCase(c.getStatus()) || "ANSWERED".equalsIgnoreCase(c.getStatus())) a.chamadasAtendidas++;
            if (a.agentName == null) a.agentName = c.getAgentName();
        }

        List<ProdutividadeAgenteResponse> out = new ArrayList<>();
        for (ProdAgg a : map.values()) {
            long tma = a.chamadasAtendidas == 0 ? 0 : a.tempoFaladoSegundos / a.chamadasAtendidas;
            out.add(new ProdutividadeAgenteResponse(a.funcionarioId, a.agentId, a.agentName, a.totalSessoes, a.tempoLogadoSegundos,
                    a.totalPausas, a.tempoPausaSegundos, a.totalChamadas, a.chamadasAtendidas, a.tempoFaladoSegundos, tma));
        }
        out.sort(Comparator.comparingLong(ProdutividadeAgenteResponse::tempoFaladoSegundos).reversed());
        return out;
    }

    @Transactional(readOnly = true)
    public List<Nr17ResumoResponse> resumoNr17(LocalDateTime inicio, LocalDateTime fim) {
        List<DiscadorPausa> pausas = pausaRepository.findByInicioAtBetweenOrderByInicioAtDesc(inicio, fim);
        Map<String, Nr17Agg> map = new LinkedHashMap<>();
        for (DiscadorPausa p : pausas) {
            LocalDate dia = p.getInicioAt() != null ? p.getInicioAt().toLocalDate() : null;
            if (dia == null) continue;
            String key = chave(p.getFuncionarioId(), p.getAgentId(), p.getAgentName()) + "|" + dia;
            Nr17Agg a = map.computeIfAbsent(key, k -> new Nr17Agg(p.getFuncionarioId(), p.getAgentId(), dia));
            long min = nullToZero(p.getDuracaoSegundos()) / 60;
            if ("PAUSA_DESCANSO".equalsIgnoreCase(p.getClassificacaoNr17())) {
                a.qtdDescanso++; a.minDescanso += min;
            } else {
                a.qtdOutras++; a.minOutras += min;
            }
        }
        List<Nr17ResumoResponse> out = new ArrayList<>();
        for (Nr17Agg a : map.values()) {
            String obs;
            if (a.qtdDescanso == 0) obs = "Sem pausa de descanso classificada (verificar NR-17)";
            else if (a.minDescanso < 20) obs = "Pausa de descanso total abaixo de 20 min no dia";
            else obs = "OK";
            out.add(new Nr17ResumoResponse(a.funcionarioId, a.agentId, a.dia, a.qtdDescanso, a.minDescanso, a.qtdOutras, a.minOutras, obs));
        }
        out.sort(Comparator.comparing(Nr17ResumoResponse::dia).reversed().thenComparing(r -> r.agentId() == null ? "" : r.agentId()));
        return out;
    }

    private String chave(UUID funcionarioId, String agentId, String agentName) {
        if (funcionarioId != null) return "F:" + funcionarioId;
        if (agentId != null && !agentId.isBlank()) return "A:" + agentId;
        if (agentName != null && !agentName.isBlank()) return "N:" + agentName;
        return "SEM_IDENTIFICACAO";
    }
    private long nullToZero(Integer v) { return v == null ? 0L : v.longValue(); }

    private static final class ProdAgg {
        UUID funcionarioId; String agentId; String agentName;
        long totalSessoes; long tempoLogadoSegundos; long totalPausas; long tempoPausaSegundos;
        long totalChamadas; long chamadasAtendidas; long tempoFaladoSegundos;
        ProdAgg(UUID funcionarioId, String agentId, String agentName) { this.funcionarioId = funcionarioId; this.agentId = agentId; this.agentName = agentName; }
    }
    private static final class Nr17Agg {
        UUID funcionarioId; String agentId; LocalDate dia;
        long qtdDescanso; long minDescanso; long qtdOutras; long minOutras;
        Nr17Agg(UUID funcionarioId, String agentId, LocalDate dia) { this.funcionarioId = funcionarioId; this.agentId = agentId; this.dia = dia; }
    }

    private UUID resolveFuncionario(UUID funcionarioId, String agentId, String source) {
        if (funcionarioId != null) return funcionarioId;
        if (agentId == null || agentId.isBlank()) return null;
        return agenteFuncionarioRepository.findBySourceAndAgentId(source, agentId)
                .or(() -> agenteFuncionarioRepository.findBySourceAndAgentId("MIRROR_DB", agentId))
                .filter(DiscadorAgenteFuncionario::getAtivo)
                .map(DiscadorAgenteFuncionario::getFuncionarioId).orElse(null);
    }

    private String classificarNr17(String tipoPausa) {
        if (tipoPausa == null) return "NAO_CLASSIFICADA";
        String t = tipoPausa.toUpperCase(Locale.ROOT);
        if (t.contains("DESCANSO") || t.contains("PAUSA") || t.contains("NR17") || t.contains("INTERVALO")) return "PAUSA_DESCANSO";
        if (t.contains("ALMOCO") || t.contains("REFEICAO")) return "REFEICAO";
        if (t.contains("BANHEIRO") || t.contains("PESSOAL")) return "PESSOAL";
        if (t.contains("TREIN") || t.contains("FEEDBACK")) return "TREINAMENTO";
        return "OUTRA";
    }

    private DiscadorSessaoResponse toResp(DiscadorSessao s){ return new DiscadorSessaoResponse(s.getId(), s.getSource(), s.getExternalId(), s.getAgentId(), s.getAgentName(), s.getFuncionarioId(), s.getLoginAt(), s.getLogoutAt(), s.getDuracaoSegundos(), s.getStatus()); }
    private DiscadorPausaResponse toResp(DiscadorPausa p){ return new DiscadorPausaResponse(p.getId(), p.getSource(), p.getExternalId(), p.getAgentId(), p.getAgentName(), p.getFuncionarioId(), p.getTipoPausa(), p.getClassificacaoNr17(), p.getInicioAt(), p.getFimAt(), p.getDuracaoSegundos()); }
    private DiscadorChamadaResponse toResp(DiscadorChamada c){ return new DiscadorChamadaResponse(c.getId(), c.getSource(), c.getExternalId(), c.getAgentId(), c.getAgentName(), c.getFuncionarioId(), c.getTelefone(), c.getDirecao(), c.getStatus(), c.getInicioAt(), c.getFimAt(), c.getDuracaoSegundos(), c.getCampanha(), c.getQualificacao()); }

    private String str(Map<String,Object> m, String... keys){ for(String k:keys){ Object v=m.get(k); if(v!=null && !String.valueOf(v).isBlank()) return String.valueOf(v);} return null; }
    private Integer intv(Map<String,Object> m, String... keys){ for(String k:keys){ Object v=m.get(k); if(v instanceof Number n) return n.intValue(); if(v!=null) try { return Integer.parseInt(String.valueOf(v)); } catch(Exception ignored){} } return null; }
    private LocalDateTime dt(Map<String,Object> m, String... keys){ for(String k:keys){ Object v=m.get(k); if(v==null) continue; try { return LocalDateTime.parse(String.valueOf(v).replace(" ", "T")); } catch(Exception ignored){} try { return OffsetDateTime.parse(String.valueOf(v)).toLocalDateTime(); } catch(Exception ignored){} } return null; }
    private String hash(Map<String,Object> m){ try { MessageDigest md = MessageDigest.getInstance("SHA-256"); byte[] h=md.digest(String.valueOf(m).getBytes(StandardCharsets.UTF_8)); StringBuilder sb=new StringBuilder(); for(byte b:h) sb.append(String.format("%02x",b)); return sb.toString(); } catch(Exception e){ return null; } }
}
