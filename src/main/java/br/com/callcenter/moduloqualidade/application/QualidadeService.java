package br.com.callcenter.moduloqualidade.application;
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
        // Fórmula de bônus pendente de validação com negócio: usa percentual sugestivo por faixa de nota.
        BigDecimal bonus = media.compareTo(new BigDecimal("90")) >= 0 ? new BigDecimal("10.00")
                : media.compareTo(new BigDecimal("80")) >= 0 ? new BigDecimal("5.00")
                : media.compareTo(new BigDecimal("70")) >= 0 ? new BigDecimal("2.00") : BigDecimal.ZERO;
        return new ScorecardQualidadeResponse(funcionarioId, monitorias.size(), media, feedbacks, pdisAbertos, treinConcl, bonus,
                "Percentual sugestivo por faixa de nota; fórmula final depende de validação do negócio.");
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
