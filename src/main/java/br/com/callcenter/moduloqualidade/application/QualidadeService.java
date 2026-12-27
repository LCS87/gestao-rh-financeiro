package br.com.callcenter.moduloqualidade.application;
import br.com.callcenter.core.application.ParametroSistemaService;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.moduloqualidade.api.dto.*;
import br.com.callcenter.moduloqualidade.domain.entity.*;
import br.com.callcenter.moduloqualidade.domain.repository.*;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.math.RoundingMode; import java.time.LocalDate; import java.util.*;

@Service @RequiredArgsConstructor
public class QualidadeService {
    private final MonitoriaQualidadeRepository monitoriaRepository;
    private final FeedbackDesempenhoRepository feedbackRepository;
    private final PdiRepository pdiRepository;
    private final TreinamentoRepository treinamentoRepository;
    private final TreinamentoParticipanteRepository participanteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final ParametroSistemaService parametroSistemaService;
    private final CriterioMonitoriaRepository criterioMonitoriaRepository;

    @Transactional
    public MonitoriaResponse registrarMonitoria(MonitoriaRequest req) {
        validarFuncionario(req.funcionarioId());
        MonitoriaQualidade m = new MonitoriaQualidade();
        m.setFuncionarioId(req.funcionarioId()); m.setAvaliadorId(req.avaliadorId()); m.setDataAvaliacao(req.dataAvaliacao());
        m.setCanal(req.canal()); m.setProtocolo(req.protocolo()); m.setNota(req.nota());
        m.setCriterioJson(req.criterioJson()); m.setFeedback(req.feedback()); m.setObservacoes(req.observacoes());
        return MonitoriaResponse.from(monitoriaRepository.save(m));
    }
    @Transactional(readOnly = true)
    public List<MonitoriaResponse> listarMonitorias(UUID funcionarioId) {
        List<MonitoriaQualidade> list = funcionarioId == null ? monitoriaRepository.findAll() : monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId);
        return list.stream().map(MonitoriaResponse::from).toList();
    }

    @Transactional
    public CriterioMonitoriaResponse criarCriterio(CriterioMonitoriaRequest req) {
        if (req == null || req.nome() == null || req.nome().isBlank()) throw new IllegalArgumentException("Nome do criterio e obrigatorio");
        CriterioMonitoria c = new CriterioMonitoria();
        aplicarCriterio(c, req);
        return CriterioMonitoriaResponse.from(criterioMonitoriaRepository.save(c));
    }

    @Transactional
    public CriterioMonitoriaResponse atualizarCriterio(UUID id, CriterioMonitoriaRequest req) {
        CriterioMonitoria c = criterioMonitoriaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Criterio de monitoria nao encontrado"));
        aplicarCriterio(c, req);
        return CriterioMonitoriaResponse.from(criterioMonitoriaRepository.save(c));
    }

    @Transactional(readOnly = true)
    public List<CriterioMonitoriaResponse> listarCriterios(Boolean apenasAtivos) {
        List<CriterioMonitoria> list = Boolean.TRUE.equals(apenasAtivos)
                ? criterioMonitoriaRepository.findByAtivoTrueOrderByOrdemAscNomeAsc()
                : criterioMonitoriaRepository.findAllByOrderByOrdemAscNomeAsc();
        return list.stream().map(CriterioMonitoriaResponse::from).toList();
    }

    @Transactional
    public void desativarCriterio(UUID id) {
        CriterioMonitoria c = criterioMonitoriaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Criterio de monitoria nao encontrado"));
        c.setAtivo(false);
        criterioMonitoriaRepository.save(c);
    }

    private void aplicarCriterio(CriterioMonitoria c, CriterioMonitoriaRequest req) {
        c.setNome(req.nome().trim());
        c.setDescricao(req.descricao());
        c.setPeso(req.peso() == null ? BigDecimal.ONE : req.peso());
        c.setAtivo(req.ativo() == null ? Boolean.TRUE : req.ativo());
        c.setOrdem(req.ordem() == null ? 0 : req.ordem());
    }

    @Transactional
    public FeedbackResponse registrarFeedback(FeedbackRequest req) {
        validarFuncionario(req.funcionarioId());
        FeedbackDesempenho f = new FeedbackDesempenho();
        f.setFuncionarioId(req.funcionarioId()); f.setAvaliadorId(req.avaliadorId()); f.setDataFeedback(req.dataFeedback());
        f.setTipo(req.tipo()); f.setTexto(req.texto()); f.setPlanoAcao(req.planoAcao());
        return FeedbackResponse.from(feedbackRepository.save(f));
    }
    @Transactional(readOnly = true)
    public List<FeedbackResponse> listarFeedbacks(UUID funcionarioId) {
        List<FeedbackDesempenho> list = funcionarioId == null ? feedbackRepository.findAll() : feedbackRepository.findByFuncionarioIdOrderByDataFeedbackDesc(funcionarioId);
        return list.stream().map(FeedbackResponse::from).toList();
    }

    @Transactional
    public PdiResponse criarPdi(PdiRequest req) {
        validarFuncionario(req.funcionarioId());
        Pdi p = new Pdi(); aplicarPdi(p, req); return PdiResponse.from(pdiRepository.save(p));
    }
    @Transactional
    public PdiResponse atualizarPdi(UUID id, PdiRequest req) {
        Pdi p = pdiRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("PDI não encontrado"));
        aplicarPdi(p, req); return PdiResponse.from(pdiRepository.save(p));
    }
    @Transactional(readOnly = true)
    public List<PdiResponse> listarPdis(UUID funcionarioId) {
        List<Pdi> list = funcionarioId == null ? pdiRepository.findAll() : pdiRepository.findByFuncionarioIdOrderByDataInicioDesc(funcionarioId);
        return list.stream().map(PdiResponse::from).toList();
    }

    @Transactional
    public TreinamentoResponse criarTreinamento(TreinamentoRequest req) {
        Treinamento t = new Treinamento(); aplicarTreinamento(t, req); return TreinamentoResponse.from(treinamentoRepository.save(t));
    }
    @Transactional(readOnly = true)
    public List<TreinamentoResponse> listarTreinamentos() { return treinamentoRepository.findAll().stream().map(TreinamentoResponse::from).toList(); }
    @Transactional
    public ParticipanteResponse inscreverParticipante(UUID treinamentoId, ParticipanteRequest req) {
        treinamentoRepository.findById(treinamentoId).orElseThrow(() -> new ResourceNotFoundException("Treinamento não encontrado"));
        validarFuncionario(req.funcionarioId());
        TreinamentoParticipante p = participanteRepository.findByTreinamentoIdAndFuncionarioId(treinamentoId, req.funcionarioId()).orElse(new TreinamentoParticipante());
        p.setTreinamentoId(treinamentoId); p.setFuncionarioId(req.funcionarioId());
        p.setStatus(req.status() == null ? "INSCRITO" : req.status()); p.setNota(req.nota());
        p.setCertificadoEmitido(Boolean.TRUE.equals(req.certificadoEmitido()));
        p.setCertificadoCodigo(req.certificadoCodigo()); p.setDataConclusao(req.dataConclusao());
        if (Boolean.TRUE.equals(p.getCertificadoEmitido()) && p.getDataConclusao() == null) p.setDataConclusao(LocalDate.now());
        return ParticipanteResponse.from(participanteRepository.save(p));
    }
    @Transactional(readOnly = true)
    public List<ParticipanteResponse> listarParticipantes(UUID treinamentoId) {
        return participanteRepository.findByTreinamentoId(treinamentoId).stream().map(ParticipanteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ScorecardQualidadeResponse scorecard(UUID funcionarioId, LocalDate inicio, LocalDate fim) {
        validarFuncionario(funcionarioId);
        List<MonitoriaQualidade> monitorias = monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId).stream()
                .filter(m -> dentroPeriodo(m.getDataAvaliacao(), inicio, fim)).toList();
        BigDecimal media = monitorias.isEmpty() ? BigDecimal.ZERO : monitorias.stream().map(MonitoriaQualidade::getNota).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add).divide(BigDecimal.valueOf(monitorias.size()), 2, RoundingMode.HALF_UP);
        long feedbacks = feedbackRepository.findByFuncionarioIdOrderByDataFeedbackDesc(funcionarioId).stream().filter(f -> dentroPeriodo(f.getDataFeedback(), inicio, fim)).count();
        long pdisAbertos = pdiRepository.findByFuncionarioIdOrderByDataInicioDesc(funcionarioId).stream().filter(p -> p.getStatus() == StatusPdi.ABERTO || p.getStatus() == StatusPdi.EM_ANDAMENTO).count();
        long treinConcl = participanteRepository.findByFuncionarioId(funcionarioId).stream().filter(p -> "CONCLUIDO".equalsIgnoreCase(p.getStatus()) || Boolean.TRUE.equals(p.getCertificadoEmitido())).count();
                        BigDecimal bonus = calcularBonusQualidade(media);
        long criteriosAtivos = criterioMonitoriaRepository.findByAtivoTrueOrderByOrdemAscNomeAsc().size();
        return new ScorecardQualidadeResponse(funcionarioId, monitorias.size(), media, feedbacks, pdisAbertos, treinConcl, bonus,
                "Bonus calculado por faixas configuraveis (QUALIDADE_BONUS_FAIXA*_NOTA/PCT). Validar politica final com negocio.", criteriosAtivos);
    }

    private BigDecimal calcularBonusQualidade(BigDecimal media) {
        BigDecimal faixa1Nota = bd(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_NOTA", "90"), new BigDecimal("90"));
        BigDecimal faixa1Pct = bd(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA1_PCT", "10.00"), new BigDecimal("10.00"));
        BigDecimal faixa2Nota = bd(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_NOTA", "80"), new BigDecimal("80"));
        BigDecimal faixa2Pct = bd(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA2_PCT", "5.00"), new BigDecimal("5.00"));
        BigDecimal faixa3Nota = bd(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_NOTA", "70"), new BigDecimal("70"));
        BigDecimal faixa3Pct = bd(parametroSistemaService.getValorParametro("QUALIDADE_BONUS_FAIXA3_PCT", "2.00"), new BigDecimal("2.00"));

        if (media.compareTo(faixa1Nota) >= 0) return faixa1Pct;
        if (media.compareTo(faixa2Nota) >= 0) return faixa2Pct;
        if (media.compareTo(faixa3Nota) >= 0) return faixa3Pct;
        return BigDecimal.ZERO;
    }

    private BigDecimal bd(String valor, BigDecimal padrao) {
        try {
            if (valor == null || valor.isBlank()) return padrao;
            return new BigDecimal(valor.trim().replace(",", "."));
        } catch (RuntimeException e) {
            return padrao;
        }
    }

    private void aplicarPdi(Pdi p, PdiRequest req) {
        p.setFuncionarioId(req.funcionarioId()); p.setResponsavelId(req.responsavelId()); p.setObjetivo(req.objetivo()); p.setAcao(req.acao());
        p.setDataInicio(req.dataInicio() == null ? (p.getDataInicio() == null ? LocalDate.now() : p.getDataInicio()) : req.dataInicio());
        p.setDataFimPrevista(req.dataFimPrevista()); p.setDataConclusao(req.dataConclusao());
        p.setStatus(req.status() == null ? (p.getStatus() == null ? StatusPdi.ABERTO : p.getStatus()) : req.status());
        p.setResultado(req.resultado());
    }
    private void aplicarTreinamento(Treinamento t, TreinamentoRequest req) {
        t.setTitulo(req.titulo()); t.setDescricao(req.descricao()); t.setInstrutor(req.instrutor());
        t.setDataInicio(req.dataInicio()); t.setDataFim(req.dataFim()); t.setCargaHoraria(req.cargaHoraria());
        t.setStatus(req.status() == null ? (t.getStatus() == null ? "PLANEJADO" : t.getStatus()) : req.status());
    }
    @Transactional(readOnly = true)
    public byte[] exportarMonitoriasCsv(UUID funcionarioId, LocalDate inicio, LocalDate fim) {
        List<MonitoriaQualidade> list = funcionarioId == null ? monitoriaRepository.findAll() : monitoriaRepository.findByFuncionarioIdOrderByDataAvaliacaoDesc(funcionarioId);
        StringBuilder sb = new StringBuilder();
        sb.append("id;funcionarioId;avaliadorId;dataAvaliacao;nota;canal;criterioJson;feedback\n");
        for (MonitoriaQualidade m : list) {
            if (inicio != null && m.getDataAvaliacao() != null && m.getDataAvaliacao().isBefore(inicio)) continue;
            if (fim != null && m.getDataAvaliacao() != null && m.getDataAvaliacao().isAfter(fim)) continue;
            sb.append(csv(m.getId())).append(';')
              .append(csv(m.getFuncionarioId())).append(';')
              .append(csv(m.getAvaliadorId())).append(';')
              .append(csv(m.getDataAvaliacao())).append(';')
              .append(csv(m.getNota())).append(';')
              .append(csv(m.getCanal())).append(';')
              .append(csv(m.getCriterioJson())).append(';')
              .append(csv(m.getFeedback())).append('\n');
        }
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private String csv(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v).replace("\"", "\"\"");
        if (s.contains(";") || s.contains("\"") || s.contains("\n") || s.contains("\r")) return "\"" + s + "\"";
        return s;
    }

    private void validarFuncionario(UUID funcionarioId) {
        if (funcionarioId == null) throw new ResourceNotFoundException("Funcionário não informado");
        funcionarioRepository.findById(funcionarioId).orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado"));
    }
    private boolean dentroPeriodo(LocalDate data, LocalDate inicio, LocalDate fim) {
        if (data == null) return false;
        if (inicio != null && data.isBefore(inicio)) return false;
        if (fim != null && data.isAfter(fim)) return false;
        return true;
    }
}
