package br.com.callcenter.modulorecrutamento.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.core.lgpd.LgpdCryptoService;
import br.com.callcenter.modulorecrutamento.api.dto.*;
import br.com.callcenter.modulorecrutamento.domain.entity.*;
import br.com.callcenter.modulorecrutamento.domain.repository.*;
import br.com.callcenter.modulorh.application.AdmissaoService;
import br.com.callcenter.modulorh.application.FuncionarioService;
import br.com.callcenter.modulorh.api.dto.AdmissaoDto;
import br.com.callcenter.modulorh.api.dto.FuncionarioDto;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecrutamentoService {

    private final VagaRepository vagaRepository;
    private final CandidatoRepository candidatoRepository;
    private final CandidaturaRepository candidaturaRepository;
    private final CandidaturaEtapaRepository candidaturaEtapaRepository;
    private final EntrevistaRepository entrevistaRepository;
    private final CandidatoDocumentoRepository candidatoDocumentoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final FuncionarioService funcionarioService;
    private final AdmissaoService admissaoService;
    private final LgpdCryptoService lgpdCryptoService;

    // --- Vagas ---
    @Transactional
    public VagaResponse criarVaga(VagaRequest req) {
        Vaga v = new Vaga();
        aplicarVaga(v, req);
        return VagaResponse.from(vagaRepository.save(v));
    }

    @Transactional
    public VagaResponse atualizarVaga(UUID id, VagaRequest req) {
        Vaga v = vagaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada"));
        aplicarVaga(v, req);
        return VagaResponse.from(vagaRepository.save(v));
    }

    @Transactional(readOnly = true)
    public List<VagaResponse> listarVagas(VagaStatus status, String q) {
        List<Vaga> vagas = status == null ? vagaRepository.findAll() : vagaRepository.findByStatus(status);
        String filtro = texto(q);
        return vagas.stream()
                .filter(v -> filtro == null || contem(v.getTitulo(), filtro) || contem(v.getLocalidade(), filtro) || contem(v.getDescricao(), filtro))
                .map(VagaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public VagaResponse buscarVaga(UUID id) {
        return VagaResponse.from(vagaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada")));
    }

    private void aplicarVaga(Vaga v, VagaRequest req) {
        v.setTitulo(req.titulo().trim());
        v.setDepartamentoId(req.departamentoId());
        v.setCargoId(req.cargoId());
        v.setDescricao(req.descricao());
        v.setRequisitos(req.requisitos());
        v.setQuantidadeVagas(req.quantidadeVagas() == null ? 1 : req.quantidadeVagas());
        v.setTipoContrato(req.tipoContrato());
        v.setModalidade(req.modalidade());
        v.setLocalidade(req.localidade());
        v.setSalarioMinimo(req.salarioMinimo());
        v.setSalarioMaximo(req.salarioMaximo());
        v.setStatus(req.status() == null ? (v.getStatus() == null ? VagaStatus.ABERTA : v.getStatus()) : req.status());
        v.setDataAbertura(req.dataAbertura() == null ? (v.getDataAbertura() == null ? LocalDate.now() : v.getDataAbertura()) : req.dataAbertura());
        v.setDataFechamento(req.dataFechamento());
        v.setResponsavelId(req.responsavelId());
        v.setEtapasTemplate(texto(req.etapasTemplate()));
    }

    // --- Candidatos ---
    @Transactional
    public CandidatoResponse criarCandidato(CandidatoRequest req) {
        Candidato c = new Candidato();
        aplicarCandidato(c, req);
        return CandidatoResponse.from(candidatoRepository.save(c));
    }

    @Transactional
    public CandidatoResponse atualizarCandidato(UUID id, CandidatoRequest req) {
        Candidato c = candidatoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato não encontrado"));
        aplicarCandidato(c, req);
        return CandidatoResponse.from(candidatoRepository.save(c));
    }

    @Transactional(readOnly = true)
    public List<CandidatoResponse> listarCandidatos(Boolean bancoTalentos, String q, String cidade, String fonte) {
        List<Candidato> lista = Boolean.TRUE.equals(bancoTalentos)
                ? candidatoRepository.findByBancoTalentosTrue()
                : candidatoRepository.findAll();
        String fq = texto(q);
        String fcidade = texto(cidade);
        String ffonte = texto(fonte);
        return lista.stream()
                .filter(c -> fq == null || contem(c.getNome(), fq) || contem(c.getEmail(), fq) || contem(c.getTelefone(), fq))
                .filter(c -> fcidade == null || contem(c.getCidade(), fcidade))
                .filter(c -> ffonte == null || contem(c.getFonte(), ffonte))
                .map(CandidatoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidatoResponse buscarCandidato(UUID id) {
        return CandidatoResponse.from(candidatoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato não encontrado")));
    }

    @Transactional
    public CandidatoResponse marcarBancoTalentos(UUID id, boolean bancoTalentos) {
        Candidato c = candidatoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato não encontrado"));
        c.setBancoTalentos(bancoTalentos);
        return CandidatoResponse.from(candidatoRepository.save(c));
    }

    @Transactional(readOnly = true)
    public byte[] exportarCandidatosCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("id;nome;cpf;email;telefone;cidade;estado;fonte;bancoTalentos;consentimentoLgpd;anonimizadoEm\n");
        for (Candidato c : candidatoRepository.findAll()) {
            sb.append(valorCsv(c.getId())).append(';')
                    .append(valorCsv(c.getNome())).append(';')
                    .append(valorCsv(mascararCpf(c.getCpf()))).append(';')
                    .append(valorCsv(c.getEmail())).append(';')
                    .append(valorCsv(c.getTelefone())).append(';')
                    .append(valorCsv(c.getCidade())).append(';')
                    .append(valorCsv(c.getEstado())).append(';')
                    .append(valorCsv(c.getFonte())).append(';')
                    .append(Boolean.TRUE.equals(c.getBancoTalentos())).append(';')
                    .append(Boolean.TRUE.equals(c.getConsentimentoLgpd())).append(';')
                    .append(valorCsv(c.getAnonimizadoEm())).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void aplicarCandidato(Candidato c, CandidatoRequest req) {
        c.setNome(req.nome().trim());
        String cpfNormalizado = normalizarCpf(req.cpf());
        String hash = cpfNormalizado == null ? null : lgpdCryptoService.hashCpf(cpfNormalizado);
        if (hash != null && !hash.equals(c.getCpfHash())) {
            candidatoRepository.findByCpfHash(hash).ifPresent(existente -> {
                if (!existente.getId().equals(c.getId())) {
                    throw new BusinessException("Já existe candidato cadastrado com este CPF");
                }
            });
        }
        c.setCpf(cpfNormalizado);
        c.setCpfHash(hash);
        c.setEmail(texto(req.email()));
        c.setTelefone(texto(req.telefone()));
        c.setCidade(texto(req.cidade()));
        c.setEstado(texto(req.estado()));
        c.setLinkedinUrl(texto(req.linkedinUrl()));
        c.setCurriculoUrl(texto(req.curriculoUrl()));
        c.setFonte(texto(req.fonte()));
        c.setObservacoes(texto(req.observacoes()));
        c.setBancoTalentos(Boolean.TRUE.equals(req.bancoTalentos()));
        boolean consentimento = Boolean.TRUE.equals(req.consentimentoLgpd());
        c.setConsentimentoLgpd(consentimento);
        if (consentimento) {
            if (c.getConsentimentoEm() == null) c.setConsentimentoEm(LocalDateTime.now());
            c.setConsentimentoOrigem(texto(req.consentimentoOrigem()));
            c.setConsentimentoVersao(texto(req.consentimentoVersao()));
        } else {
            c.setConsentimentoEm(null);
            c.setConsentimentoOrigem(null);
            c.setConsentimentoVersao(null);
        }
    }

    // --- Candidaturas / Kanban ---
    @Transactional
    public CandidaturaResponse criarCandidatura(CandidaturaRequest req) {
        Vaga vaga = vagaRepository.findById(req.vagaId())
                .orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada"));
        if (vaga.getStatus() != VagaStatus.ABERTA) {
            throw new BusinessException("Vaga não está aberta para candidaturas");
        }
        Candidato candidato = candidatoRepository.findById(req.candidatoId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidato não encontrado"));
        candidaturaRepository.findByVagaIdAndCandidatoId(req.vagaId(), req.candidatoId()).ifPresent(c -> {
            throw new BusinessException("Candidato já inscrito nesta vaga");
        });

        List<String> etapas = parseEtapasTemplate(vaga.getEtapasTemplate());
        String etapaInicial = etapas.isEmpty() ? "TRIAGEM" : etapas.get(0);
        Candidatura c = new Candidatura();
        c.setVagaId(req.vagaId());
        c.setCandidatoId(req.candidatoId());
        c.setOrigem(texto(req.origem()));
        c.setObservacoes(texto(req.observacoes()));
        c.setStatus(CandidaturaStatus.TRIAGEM);
        c.setEtapaAtual(etapaInicial);
        c.setDataInscricao(LocalDate.now());
        c.setDataUltimaMovimentacao(LocalDateTime.now());
        Candidatura salva = candidaturaRepository.save(c);
        criarEtapasPadrao(salva.getId(), vaga.getEtapasTemplate());
        return toCandidaturaResponse(salva);
    }

    @Transactional
    public CandidaturaResponse moverCandidatura(UUID id, MoverCandidaturaRequest req) {
        Candidatura c = candidaturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada"));
        if (req.status() != null) {
            c.setStatus(req.status());
            c.setEtapaAtual(req.etapaAtual() != null && !req.etapaAtual().isBlank() ? req.etapaAtual() : req.status().name());
            if (req.status() == CandidaturaStatus.BANCO_TALENTOS) {
                candidatoRepository.findById(c.getCandidatoId()).ifPresent(cand -> {
                    cand.setBancoTalentos(true);
                    candidatoRepository.save(cand);
                });
            }
        } else if (req.etapaAtual() != null && !req.etapaAtual().isBlank()) {
            c.setEtapaAtual(req.etapaAtual());
        }
        if (req.observacoes() != null) {
            c.setObservacoes(texto(req.observacoes()));
        }
        c.setDataUltimaMovimentacao(LocalDateTime.now());
        sincronizarEtapas(c);
        return toCandidaturaResponse(candidaturaRepository.save(c));
    }

    @Transactional
    public CandidaturaResponse aprovar(UUID id, UUID funcionarioId, LocalDate dataAdmissao) {
        Candidatura c = candidaturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada"));
        c.setStatus(CandidaturaStatus.APROVADA);
        c.setEtapaAtual("APROVADA");
        c.setDataUltimaMovimentacao(LocalDateTime.now());

        if (funcionarioId != null) {
            funcionarioRepository.findById(funcionarioId)
                    .orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado para admissão"));
            AdmissaoDto dto = new AdmissaoDto();
            dto.setFuncionarioId(funcionarioId);
            dto.setDataAdmissao(dataAdmissao != null ? dataAdmissao : LocalDate.now());
            dto.setObservacoes("Admissão originada da candidatura " + c.getId());
            var admissao = admissaoService.criar(dto);
            c.setFuncionarioId(funcionarioId);
            c.setAdmissaoId(admissao.getId());
        }

        sincronizarEtapas(c);
        return toCandidaturaResponse(candidaturaRepository.save(c));
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResponse> listarCandidaturas(UUID vagaId, CandidaturaStatus status, String q) {
        List<Candidatura> lista;
        if (vagaId != null) {
            lista = candidaturaRepository.findByVagaId(vagaId);
        } else if (status != null) {
            lista = candidaturaRepository.findByStatus(status);
        } else {
            lista = candidaturaRepository.findAll();
        }
        if (status != null && vagaId != null) {
            lista = lista.stream().filter(c -> c.getStatus() == status).toList();
        }
        String fq = texto(q);
        return lista.stream()
                .map(this::toCandidaturaResponse)
                .filter(c -> fq == null || contem(c.candidatoNome(), fq) || contem(c.vagaTitulo(), fq) || contem(c.etapaAtual(), fq))
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, List<CandidaturaResponse>> kanbanPorVaga(UUID vagaId) {
        List<CandidaturaResponse> candidaturas = listarCandidaturas(vagaId, null, null);
        Map<String, List<CandidaturaResponse>> mapa = new LinkedHashMap<>();
        for (CandidaturaStatus st : CandidaturaStatus.values()) {
            mapa.put(st.name(), new ArrayList<>());
        }
        for (CandidaturaResponse c : candidaturas) {
            mapa.computeIfAbsent(c.status().name(), k -> new ArrayList<>()).add(c);
        }
        return mapa;
    }

    @Transactional(readOnly = true)
    public CandidaturaResponse buscarCandidatura(UUID id) {
        return toCandidaturaResponse(candidaturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada")));
    }

    @Transactional(readOnly = true)
    public List<CandidaturaEtapaResponse> listarEtapas(UUID candidaturaId) {
        candidaturaRepository.findById(candidaturaId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada"));
        return candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(candidaturaId)
                .stream().map(CandidaturaEtapaResponse::from).toList();
    }

    @Transactional
    public CandidaturaResponse admitir(UUID candidaturaId, AdmitirCandidatoRequest request) {
        Candidatura c = candidaturaRepository.findById(candidaturaId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada"));
        if (c.getStatus() == CandidaturaStatus.REPROVADA || c.getStatus() == CandidaturaStatus.DESISTIU) {
            throw new BusinessException("Candidatura não elegível para admissão");
        }

        FuncionarioDto dto = request.funcionario();
        preencherFuncionarioComCandidato(dto, c.getCandidatoId());

        var funcionarioCriado = funcionarioService.criar(dto);
        AdmissaoDto admissaoDto = new AdmissaoDto();
        admissaoDto.setFuncionarioId(funcionarioCriado.getId());
        admissaoDto.setDataAdmissao(dto.getDataAdmissao() != null ? dto.getDataAdmissao() : LocalDate.now());
        admissaoDto.setObservacoes("Admissão originada da candidatura " + c.getId());
        var admissao = admissaoService.criar(admissaoDto);

        c.setStatus(CandidaturaStatus.APROVADA);
        c.setEtapaAtual("ADMISSAO");
        c.setFuncionarioId(funcionarioCriado.getId());
        c.setAdmissaoId(admissao.getId());
        c.setDataUltimaMovimentacao(LocalDateTime.now());
        sincronizarEtapas(c);
        candidaturaRepository.save(c);

        candidatoRepository.findById(c.getCandidatoId()).ifPresent(cand -> {
            if (Boolean.TRUE.equals(request.marcarBancoTalentos())) {
                cand.setBancoTalentos(true);
            } else {
                cand.setBancoTalentos(false);
            }
            candidatoRepository.save(cand);
        });

        return toCandidaturaResponse(c);
    }

    private void preencherFuncionarioComCandidato(FuncionarioDto dto, UUID candidatoId) {
        Candidato candidato = candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato não encontrado"));
        if (dto.getNome() == null || dto.getNome().isBlank()) dto.setNome(candidato.getNome());
        if ((dto.getCpf() == null || dto.getCpf().isBlank()) && candidato.getCpf() != null) dto.setCpf(candidato.getCpf());
        if ((dto.getEmail() == null || dto.getEmail().isBlank()) && candidato.getEmail() != null) dto.setEmail(candidato.getEmail());
        if ((dto.getTelefone() == null || dto.getTelefone().isBlank()) && candidato.getTelefone() != null) dto.setTelefone(candidato.getTelefone());
        if ((dto.getTelefoneCelular() == null || dto.getTelefoneCelular().isBlank()) && candidato.getTelefone() != null) dto.setTelefoneCelular(candidato.getTelefone());
        if ((dto.getCidade() == null || dto.getCidade().isBlank()) && candidato.getCidade() != null) dto.setCidade(candidato.getCidade());
        if ((dto.getEstado() == null || dto.getEstado().isBlank()) && candidato.getEstado() != null) dto.setEstado(candidato.getEstado());
    }

    @Transactional
    public CandidaturaEtapaResponse atualizarEtapa(UUID candidaturaId, UUID etapaId, EtapaUpdateRequest req) {
        Candidatura c = candidaturaRepository.findById(candidaturaId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura n�o encontrada"));
        CandidaturaEtapa etapa = candidaturaEtapaRepository.findById(etapaId)
                .orElseThrow(() -> new ResourceNotFoundException("Etapa n�o encontrada"));
        if (!etapa.getCandidaturaId().equals(candidaturaId)) {
            throw new BusinessException("Etapa n�o pertence � candidatura");
        }
        if (req.status() != null) etapa.setStatus(req.status());
        if (req.resultado() != null) etapa.setResultado(texto(req.resultado()));
        if (req.observacoes() != null) etapa.setObservacoes(texto(req.observacoes()));
        if (req.responsavelId() != null) etapa.setResponsavelId(req.responsavelId());
        if (req.status() == EtapaCandidaturaStatus.EM_ANDAMENTO && etapa.getDataInicio() == null) etapa.setDataInicio(LocalDateTime.now());
        if ((req.status() == EtapaCandidaturaStatus.CONCLUIDA || req.status() == EtapaCandidaturaStatus.REPROVADA) && etapa.getDataFim() == null) {
            etapa.setDataFim(LocalDateTime.now());
        }
        candidaturaEtapaRepository.save(etapa);
        c.setEtapaAtual(etapa.getNome());
        c.setDataUltimaMovimentacao(LocalDateTime.now());
        candidaturaRepository.save(c);
        return CandidaturaEtapaResponse.from(etapa);
    }

    @Transactional
    public CandidaturaEtapaResponse adicionarEtapa(UUID candidaturaId, EtapaUpdateRequest req) {
        candidaturaRepository.findById(candidaturaId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura n�o encontrada"));
        List<CandidaturaEtapa> existentes = candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(candidaturaId);
        int ordem = existentes.stream().mapToInt(e -> e.getOrdem() == null ? 0 : e.getOrdem()).max().orElse(0) + 1;
        CandidaturaEtapa etapa = new CandidaturaEtapa();
        etapa.setCandidaturaId(candidaturaId);
        etapa.setNome(req.nome() == null || req.nome().isBlank() ? "ETAPA_" + ordem : req.nome().trim().toUpperCase(Locale.ROOT));
        etapa.setOrdem(req.ordem() != null ? req.ordem() : ordem);
        etapa.setStatus(req.status() == null ? EtapaCandidaturaStatus.PENDENTE : req.status());
        etapa.setResultado(texto(req.resultado()));
        etapa.setObservacoes(texto(req.observacoes()));
        etapa.setResponsavelId(req.responsavelId());
        return CandidaturaEtapaResponse.from(candidaturaEtapaRepository.save(etapa));
    }

    @Transactional
    public CandidatoResponse registrarConsentimento(UUID candidatoId, ConsentimentoCandidatoRequest req) {
        Candidato c = candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato n�o encontrado"));
        boolean consentimento = Boolean.TRUE.equals(req.consentimentoLgpd());
        c.setConsentimentoLgpd(consentimento);
        c.setConsentimentoOrigem(texto(req.origem()));
        c.setConsentimentoVersao(texto(req.versao()));
        LocalDateTime consentimentoEm = null; // NOPMD - null representa ausencia/revogacao de consentimento
        if (consentimento) {
            consentimentoEm = LocalDateTime.now();
        }
        c.setConsentimentoEm(consentimentoEm);
        return CandidatoResponse.from(candidatoRepository.save(c));
    }

    @Transactional
    public CandidatoResponse anonimizarCandidato(UUID candidatoId, String motivo) {
        Candidato c = candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato n?o encontrado"));
        if (c.getAnonimizadoEm() != null) {
            return CandidatoResponse.from(c);
        }
        c.setNome("Candidato anonimizado");
        c.setCpf(null);
        c.setEmail(null);
        c.setTelefone(null);
        c.setCidade(null);
        c.setEstado(null);
        c.setLinkedinUrl(null);
        c.setCurriculoUrl(null);
        c.setCurriculoNome(null);
        c.setObservacoes(texto(motivo) != null ? "Anonimizado: " + texto(motivo) : "Anonimizado por solicitacao LGPD");
        c.setConsentimentoLgpd(false);
        c.setConsentimentoEm(null);
        c.setConsentimentoOrigem(null);
        c.setConsentimentoVersao(null);
        c.setConsentimentoEvidenciaNome(null);
        c.setConsentimentoEvidenciaUrl(null);
        c.setAnonimizadoEm(LocalDate.now());
        return CandidatoResponse.from(candidatoRepository.save(c));
    }

    @Transactional
    public CandidatoResponse registrarEvidenciaConsentimento(UUID candidatoId, String nomeArquivo, String urlOuCaminho) {
        Candidato c = candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato n�o encontrado"));
        c.setConsentimentoEvidenciaNome(texto(nomeArquivo));
        c.setConsentimentoEvidenciaUrl(texto(urlOuCaminho));
        return CandidatoResponse.from(candidatoRepository.save(c));
    }

    @Transactional
    public CandidatoDocumentoResponse registrarDocumentoCandidato(UUID candidatoId, TipoDocumentoCandidato tipo,
                                                                 String nomeArquivo, String caminho, String mime,
                                                                 Long tamanho, byte[] conteudo) {
        candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato n�o encontrado"));
        List<CandidatoDocumento> existentes = candidatoDocumentoRepository.findByCandidatoIdAndTipoOrderByVersaoDesc(candidatoId, tipo);
        for (CandidatoDocumento doc : existentes) {
            if (Boolean.TRUE.equals(doc.getAtivo())) {
                doc.setAtivo(false);
                candidatoDocumentoRepository.save(doc);
            }
        }
        int versao = existentes.stream().mapToInt(d -> d.getVersao() == null ? 0 : d.getVersao()).max().orElse(0) + 1;
        CandidatoDocumento doc = new CandidatoDocumento();
        doc.setCandidatoId(candidatoId);
        doc.setTipo(tipo);
        doc.setNomeArquivo(texto(nomeArquivo));
        doc.setCaminhoArquivo(texto(caminho));
        doc.setTipoMime(texto(mime));
        doc.setTamanhoBytes(tamanho);
        doc.setSha256(sha256(conteudo));
        doc.setVersao(versao);
        doc.setAtivo(true);
        return CandidatoDocumentoResponse.from(candidatoDocumentoRepository.save(doc));
    }

    @Transactional(readOnly = true)
    public List<CandidatoDocumentoResponse> listarDocumentosCandidato(UUID candidatoId, TipoDocumentoCandidato tipo) {
        candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato n�o encontrado"));
        List<CandidatoDocumento> docs = tipo == null
                ? candidatoDocumentoRepository.findByCandidatoIdOrderByCreatedAtDesc(candidatoId)
                : candidatoDocumentoRepository.findByCandidatoIdAndTipoOrderByVersaoDesc(candidatoId, tipo);
        return docs.stream().map(CandidatoDocumentoResponse::from).toList();
    }

    @Transactional
    public CandidatoResponse registrarCurriculo(UUID candidatoId, String nomeArquivo, String urlOuCaminho) {
        Candidato c = candidatoRepository.findById(candidatoId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidato n�o encontrado"));
        c.setCurriculoNome(texto(nomeArquivo));
        c.setCurriculoUrl(texto(urlOuCaminho));
        return CandidatoResponse.from(candidatoRepository.save(c));
    }

    @Transactional(readOnly = true)
    public IndicadoresRecrutamentoResponse indicadores() {
        long vagasAbertas = vagaRepository.findByStatus(VagaStatus.ABERTA).size();
        long candidatos = candidatoRepository.count();
        long candidaturas = candidaturaRepository.count();
        long banco = candidatoRepository.findByBancoTalentosTrue().size();
        Map<String, Long> porStatus = new LinkedHashMap<>();
        for (CandidaturaStatus st : CandidaturaStatus.values()) porStatus.put(st.name(), 0L);
        for (Object[] row : candidaturaRepository.contarPorStatus()) {
            porStatus.put(((CandidaturaStatus) row[0]).name(), ((Number) row[1]).longValue());
        }
        return new IndicadoresRecrutamentoResponse(vagasAbertas, candidatos, candidaturas, banco, porStatus);
    }

    // --- Entrevistas ---
    @Transactional
    public EntrevistaResponse agendarEntrevista(EntrevistaRequest req) {
        candidaturaRepository.findById(req.candidaturaId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada"));
        Entrevista e = new Entrevista();
        e.setCandidaturaId(req.candidaturaId());
        e.setEtapaId(req.etapaId());
        e.setDataHora(req.dataHora());
        e.setTipo(req.tipo() == null ? TipoEntrevista.ONLINE : req.tipo());
        e.setLocal(texto(req.local()));
        e.setEntrevistadorId(req.entrevistadorId());
        e.setFeedback(texto(req.feedback()));
        e.setStatus(StatusEntrevista.AGENDADA);
        return EntrevistaResponse.from(entrevistaRepository.save(e));
    }

    @Transactional(readOnly = true)
    public List<EntrevistaResponse> listarEntrevistas(UUID candidaturaId) {
        List<Entrevista> lista = candidaturaId == null
                ? entrevistaRepository.findAll()
                : entrevistaRepository.findByCandidaturaIdOrderByDataHoraDesc(candidaturaId);
        return lista.stream().map(EntrevistaResponse::from).toList();
    }

    // --- helpers ---
    private void criarEtapasPadrao(UUID candidaturaId, String template) {
        List<String> nomes = parseEtapasTemplate(template);
        int ordem = 1;
        for (String nome : nomes) {
            CandidaturaEtapa etapa = new CandidaturaEtapa();
            etapa.setCandidaturaId(candidaturaId);
            etapa.setNome(nome);
            etapa.setOrdem(ordem++);
            boolean primeira = ordem == 2;
            etapa.setStatus(primeira ? EtapaCandidaturaStatus.EM_ANDAMENTO : EtapaCandidaturaStatus.PENDENTE);
            if (primeira) etapa.setDataInicio(LocalDateTime.now());
            candidaturaEtapaRepository.save(etapa);
        }
    }

    private List<String> parseEtapasTemplate(String template) {
        String[] padrao = {"TRIAGEM", "ENTREVISTA", "TESTE", "OFERTA", "ADMISSAO"};
        if (template == null || template.isBlank()) return new ArrayList<>(Arrays.asList(padrao));
        List<String> nomes = Arrays.stream(template.split("[,;\\n]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_ ]", "").replace(' ', '_'))
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        return nomes.isEmpty() ? new ArrayList<>(Arrays.asList(padrao)) : new ArrayList<>(nomes);
    }

    private void sincronizarEtapas(Candidatura c) {
        List<CandidaturaEtapa> etapas = candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(c.getId());
        if (etapas.isEmpty()) return;
        boolean encontrouAtual = false;
        for (CandidaturaEtapa etapa : etapas) {
            boolean atual = etapa.getNome().equalsIgnoreCase(c.getEtapaAtual()) || etapa.getNome().equalsIgnoreCase(c.getStatus().name());
            if (atual) {
                encontrouAtual = true;
                if (c.getStatus() == CandidaturaStatus.APROVADA || c.getStatus() == CandidaturaStatus.REPROVADA || c.getStatus() == CandidaturaStatus.DESISTIU) {
                    etapa.setStatus(c.getStatus() == CandidaturaStatus.APROVADA ? EtapaCandidaturaStatus.CONCLUIDA : EtapaCandidaturaStatus.REPROVADA);
                    etapa.setDataFim(LocalDateTime.now());
                } else {
                    etapa.setStatus(EtapaCandidaturaStatus.EM_ANDAMENTO);
                    if (etapa.getDataInicio() == null) etapa.setDataInicio(LocalDateTime.now());
                }
            } else if (!encontrouAtual) {
                etapa.setStatus(EtapaCandidaturaStatus.CONCLUIDA);
                if (etapa.getDataFim() == null) etapa.setDataFim(LocalDateTime.now());
            } else {
                if (etapa.getStatus() == EtapaCandidaturaStatus.EM_ANDAMENTO) etapa.setStatus(EtapaCandidaturaStatus.PENDENTE);
            }
            candidaturaEtapaRepository.save(etapa);
        }
    }

    private CandidaturaResponse toCandidaturaResponse(Candidatura c) {
        String nome = candidatoRepository.findById(c.getCandidatoId()).map(Candidato::getNome).orElse(null);
        String vagaTitulo = vagaRepository.findById(c.getVagaId()).map(Vaga::getTitulo).orElse(null);
        return CandidaturaResponse.from(c, nome, vagaTitulo);
    }

    private String normalizarCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) return null;
        String digitos = cpf.replaceAll("\\D", "");
        if (digitos.length() != 11) throw new BusinessException("CPF deve conter 11 dígitos");
        return digitos;
    }

    private String mascararCpf(String cpf) {
        if (cpf == null || cpf.length() < 4) return cpf;
        String digitos = cpf.replaceAll("\\D", "");
        if (digitos.length() != 11) return "***";
        return "***.***.***-" + digitos.substring(9);
    }

    private String texto(String v) {
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    private String valorCsv(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v).replace(";", ",").replace("\n", " ").replace("\r", " ");
        return s;
    }

    private boolean contem(String valor, String filtro) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(filtro.toLowerCase(Locale.ROOT));
    }

    private String sha256(byte[] conteudo) {
        if (conteudo == null) return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(conteudo);
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}
