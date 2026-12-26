package br.com.callcenter.modulosst.application;
import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulosst.api.dto.*;
import br.com.callcenter.modulosst.domain.entity.*;
import br.com.callcenter.modulosst.domain.repository.*;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate; import java.util.*; import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class SstService {
    private final ExameAsoRepository asoRepository;
    private final AtestadoMedicoRepository atestadoRepository;
    private final CatRegistroRepository catRepository;
    private final PcmsoEventoRepository pcmsoRepository;
    private final FuncionarioRepository funcionarioRepository;

    @Transactional
    public ExameAsoResponse registrarAso(ExameAsoRequest req) {
        validarFuncionario(req.funcionarioId());
        ExameAso e = new ExameAso();
        e.setFuncionarioId(req.funcionarioId()); e.setTipoExame(req.tipoExame()); e.setDataExame(req.dataExame());
        e.setDataVencimento(req.dataVencimento()); e.setResultado(req.resultado() == null ? ResultadoAso.APTO : req.resultado());
        e.setMedicoNome(req.medicoNome()); e.setCrm(req.crm()); e.setClinica(req.clinica());
        e.setObservacoes(req.observacoes()); e.setRestricoes(req.restricoes());
        return ExameAsoResponse.from(asoRepository.save(e));
    }
    @Transactional(readOnly = true)
    public List<ExameAsoResponse> listarAsos(UUID funcionarioId) {
        List<ExameAso> list = funcionarioId == null ? asoRepository.findAll() : asoRepository.findByFuncionarioIdOrderByDataExameDesc(funcionarioId);
        return list.stream().map(ExameAsoResponse::from).toList();
    }
    @Transactional(readOnly = true)
    public List<AsoVencimentoResponse> asosVencidosOuAVencer(LocalDate referencia, int dias) {
        LocalDate limite = referencia.plusDays(Math.max(dias, 0));
        return asoRepository.findByDataVencimentoBetweenOrderByDataVencimentoAsc(referencia.minusYears(10), limite).stream()
                .filter(a -> a.getDataVencimento() != null && !a.getDataVencimento().isAfter(limite))
                .map(a -> new AsoVencimentoResponse(a.getFuncionarioId(), a.getId(), a.getDataVencimento(), a.getTipoExame().name(), a.getResultado().name()))
                .toList();
    }
    @Transactional(readOnly = true)
    public br.com.callcenter.modulosst.api.dto.AsoStatusResponse statusAso(UUID funcionarioId) {
        validarFuncionario(funcionarioId);
        ExameAso ultimo = asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId).orElse(null);
        if (ultimo == null) {
            return new br.com.callcenter.modulosst.api.dto.AsoStatusResponse(funcionarioId, false, false, false, false, null, null, "Funcionário sem ASO registrado");
        }
        boolean inapto = ultimo.getResultado() == ResultadoAso.INAPTO;
        boolean vencido = ultimo.getDataVencimento() != null && ultimo.getDataVencimento().isBefore(LocalDate.now());
        boolean vigente = !inapto && !vencido;
        String msg = vigente ? "ASO vigente" : (inapto ? "ASO inapto" : "ASO vencido");
        return new br.com.callcenter.modulosst.api.dto.AsoStatusResponse(funcionarioId, true, vigente, inapto, vencido, ultimo.getDataVencimento(), ultimo.getResultado() == null ? null : ultimo.getResultado().name(), msg);
    }

    @Transactional(readOnly = true)
    public void validarAsoVigente(UUID funcionarioId) {
        ExameAso ultimo = asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId).orElse(null);
        if (ultimo == null) throw new BusinessException("Funcionário sem ASO registrado");
        if (ultimo.getResultado() == ResultadoAso.INAPTO) throw new BusinessException("Funcionário com ASO inapto");
        if (ultimo.getDataVencimento() != null && ultimo.getDataVencimento().isBefore(LocalDate.now()))
            throw new BusinessException("ASO vencido. Atualização obrigatória antes de liberar atividade.");
    }

    @Transactional
    public AtestadoResponse registrarAtestado(AtestadoRequest req) {
        validarFuncionario(req.funcionarioId());
        if (req.dataInicio() == null || req.dataFim() == null || req.dataFim().isBefore(req.dataInicio()))
            throw new BusinessException("Período do atestado inválido");
        AtestadoMedico a = new AtestadoMedico();
        a.setFuncionarioId(req.funcionarioId()); a.setDataInicio(req.dataInicio()); a.setDataFim(req.dataFim());
        a.setDiasAfastamento(req.diasAfastamento()); a.setCidCodigo(req.cidCodigo()); a.setCidDescricao(req.cidDescricao());
        a.setTipoAfastamento(req.tipoAfastamento()); a.setMedicoNome(req.medicoNome()); a.setCrm(req.crm()); a.setObservacoes(req.observacoes());
        return AtestadoResponse.from(atestadoRepository.save(a));
    }
    @Transactional(readOnly = true)
    public List<AtestadoResponse> listarAtestados(UUID funcionarioId) {
        List<AtestadoMedico> list = funcionarioId == null ? atestadoRepository.findAll() : atestadoRepository.findByFuncionarioIdOrderByDataInicioDesc(funcionarioId);
        return list.stream().map(AtestadoResponse::from).toList();
    }
    @Transactional(readOnly = true)
    public List<AbsenteismoCidResponse> absenteismoPorCid(LocalDate inicio, LocalDate fim) {
        // Agregado mínimo por CID - sem expor indivíduos (LGPD/SST)
        List<AtestadoMedico> lista = atestadoRepository.findByDataInicioBetweenOrderByDataInicioDesc(inicio, fim);
        Map<String, List<AtestadoMedico>> porCid = lista.stream().collect(Collectors.groupingBy(a -> anonimizarCid(a.getCidCodigo())));
        return porCid.entrySet().stream()
                .map(e -> new AbsenteismoCidResponse(e.getKey(), e.getValue().size(), e.getValue().stream().mapToLong(a -> a.getDiasAfastamento() == null ? 0 : a.getDiasAfastamento()).sum()))
                .sorted(Comparator.comparingLong(AbsenteismoCidResponse::totalDias).reversed())
                .toList();
    }

    @Transactional
    public CatResponse registrarCat(CatRequest req) {
        validarFuncionario(req.funcionarioId());
        CatRegistro c = new CatRegistro();
        c.setFuncionarioId(req.funcionarioId()); c.setDataAcidente(req.dataAcidente()); c.setTipo(req.tipo());
        c.setHouveAfastamento(Boolean.TRUE.equals(req.houveAfastamento())); c.setLocalAcidente(req.localAcidente());
        c.setDescricao(req.descricao()); c.setParteCorpoAtingida(req.parteCorpoAtingida());
        c.setCidCodigo(req.cidCodigo()); c.setCidDescricao(req.cidDescricao()); c.setNumeroCat(req.numeroCat()); c.setObservacoes(req.observacoes());
        return CatResponse.from(catRepository.save(c));
    }
    @Transactional(readOnly = true)
    public List<CatResponse> listarCats(UUID funcionarioId) {
        List<CatRegistro> list = funcionarioId == null ? catRepository.findAll() : catRepository.findByFuncionarioIdOrderByDataAcidenteDesc(funcionarioId);
        return list.stream().map(CatResponse::from).toList();
    }

    @Transactional
    public PcmsoEventoResponse registrarEventoPcmso(PcmsoEventoRequest req) {
        if (req.funcionarioId() != null) validarFuncionario(req.funcionarioId());
        PcmsoEvento e = new PcmsoEvento();
        aplicarPcmso(e, req);
        return PcmsoEventoResponse.from(pcmsoRepository.save(e));
    }
    @Transactional
    public PcmsoEventoResponse atualizarStatusPcmso(UUID id, StatusPcmsoEvento status, LocalDate dataRealizacao) {
        PcmsoEvento e = pcmsoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Evento PCMSO não encontrado"));
        if (status != null) e.setStatus(status);
        if (dataRealizacao != null) e.setDataRealizacao(dataRealizacao);
        if (status == StatusPcmsoEvento.REALIZADO && e.getDataRealizacao() == null) e.setDataRealizacao(LocalDate.now());
        return PcmsoEventoResponse.from(pcmsoRepository.save(e));
    }
    @Transactional(readOnly = true)
    public List<PcmsoEventoResponse> listarPcmso(LocalDate inicio, LocalDate fim, StatusPcmsoEvento status) {
        List<PcmsoEvento> list;
        if (status != null) list = pcmsoRepository.findByStatusOrderByDataPrevistaAsc(status);
        else if (inicio != null && fim != null) list = pcmsoRepository.findByDataPrevistaBetweenOrderByDataPrevistaAsc(inicio, fim);
        else list = pcmsoRepository.findAll();
        return list.stream().map(PcmsoEventoResponse::from).toList();
    }

    private void aplicarPcmso(PcmsoEvento e, PcmsoEventoRequest req) {
        e.setFuncionarioId(req.funcionarioId()); e.setTipoEvento(req.tipoEvento()); e.setTitulo(req.titulo());
        e.setDataPrevista(req.dataPrevista()); e.setDataRealizacao(req.dataRealizacao());
        e.setStatus(req.status() == null ? StatusPcmsoEvento.PENDENTE : req.status());
        e.setResponsavel(req.responsavel()); e.setObservacoes(req.observacoes());
    }
    private void validarFuncionario(UUID funcionarioId) {
        if (funcionarioId == null) throw new BusinessException("funcionarioId é obrigatório");
        funcionarioRepository.findById(funcionarioId).orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado"));
    }
    private String anonimizarCid(String cid) {
        if (cid == null || cid.isBlank()) return "NAO_INFORMADO";
        String c = cid.trim().toUpperCase(Locale.ROOT);
        // Agregação mínima: mantém grupo (letra + 2 dígitos) quando possível, sem detalhe fino excessivo
        if (c.length() >= 3) return c.substring(0, 3);
        return c;
    }
}
