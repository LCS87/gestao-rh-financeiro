package br.com.callcenter.modulorecrutamento.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.core.lgpd.LgpdCryptoService;
import br.com.callcenter.modulorecrutamento.api.dto.*;
import br.com.callcenter.modulorecrutamento.domain.entity.*;
import br.com.callcenter.modulorecrutamento.domain.repository.*;
import br.com.callcenter.modulorh.api.dto.AdmissaoDto;
import br.com.callcenter.modulorh.api.dto.FuncionarioDto;
import br.com.callcenter.modulorh.api.dto.FuncionarioResponse;
import br.com.callcenter.modulorh.application.AdmissaoService;
import br.com.callcenter.modulorh.application.FuncionarioService;
import br.com.callcenter.modulorh.domain.entity.Admissao;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecrutamentoServiceExtraTest {

    @Mock private VagaRepository vagaRepository;
    @Mock private CandidatoRepository candidatoRepository;
    @Mock private CandidaturaRepository candidaturaRepository;
    @Mock private CandidaturaEtapaRepository candidaturaEtapaRepository;
    @Mock private EntrevistaRepository entrevistaRepository;
    @Mock private CandidatoDocumentoRepository candidatoDocumentoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private FuncionarioService funcionarioService;
    @Mock private AdmissaoService admissaoService;
    @Mock private LgpdCryptoService lgpdCryptoService;

    private RecrutamentoService service;

    @BeforeEach
    void setUp() {
        service = new RecrutamentoService(vagaRepository, candidatoRepository, candidaturaRepository,
                candidaturaEtapaRepository, entrevistaRepository, candidatoDocumentoRepository,
                funcionarioRepository, funcionarioService, admissaoService, lgpdCryptoService);
    }

    private VagaRequest vagaReq(String titulo, Integer qtd, VagaStatus status, LocalDate abertura, String template) {
        return new VagaRequest(titulo, null, null, "descricao", "requisitos", qtd, "CLT", "REMOTO",
                "Sao Paulo", BigDecimal.ONE, BigDecimal.TEN, status, abertura, null, null, template);
    }

    private CandidatoRequest candReq(String nome, String cpf, Boolean banco, Boolean consentimento) {
        return new CandidatoRequest(nome, cpf, " ana@email.com ", "1199", " Campinas ", "SP", null, null,
                "PORTAL", " obs ", banco, consentimento, "PORTAL", "v1");
    }

    private Candidato candidato(UUID id) {
        Candidato c = new Candidato();
        c.setId(id);
        c.setNome("Ana Souza");
        c.setCpf("12345678901");
        c.setEmail("ana@email.com");
        c.setTelefone("11999990000");
        c.setCidade("Sao Paulo");
        c.setEstado("SP");
        c.setBancoTalentos(false);
        return c;
    }

    private Vaga vaga(UUID id, VagaStatus status, String template) {
        Vaga v = new Vaga();
        v.setId(id);
        v.setTitulo("Dev Java");
        v.setStatus(status);
        v.setDataAbertura(LocalDate.now());
        v.setLocalidade("Sao Paulo");
        v.setDescricao("Backend");
        v.setEtapasTemplate(template);
        return v;
    }

    private Candidatura candidatura(UUID id, UUID vagaId, UUID candidatoId, CandidaturaStatus status, String etapa) {
        Candidatura c = new Candidatura();
        c.setId(id);
        c.setVagaId(vagaId);
        c.setCandidatoId(candidatoId);
        c.setStatus(status);
        c.setEtapaAtual(etapa);
        c.setDataInscricao(LocalDate.now());
        c.setDataUltimaMovimentacao(LocalDateTime.now());
        return c;
    }

    private void stubCandidaturaSave() {
        when(candidaturaRepository.save(any())).thenAnswer(i -> {
            Candidatura c = i.getArgument(0);
            if (c.getId() == null) c.setId(UUID.randomUUID());
            return c;
        });
    }

    private void stubToResponse(UUID vagaId, UUID candId) {
        when(vagaRepository.findById(vagaId)).thenReturn(Optional.of(vaga(vagaId, VagaStatus.ABERTA, null)));
    }

    @Test
    void vagasCriarAtualizarListarEBuscar() {
        when(vagaRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        var criada = service.criarVaga(vagaReq(" Dev ", null, null, null, "  "));
        assertEquals("Dev", criada.titulo());
        assertEquals(VagaStatus.ABERTA, criada.status());
        assertEquals(1, criada.quantidadeVagas());
        assertNotNull(criada.dataAbertura());

        UUID id = UUID.randomUUID();
        Vaga existente = vaga(id, VagaStatus.PAUSADA, "TRIAGEM");
        existente.setQuantidadeVagas(3);
        when(vagaRepository.findById(id)).thenReturn(Optional.of(existente));
        var atualizada = service.atualizarVaga(id, vagaReq("Novo", null, null, null, null));
        assertEquals("Novo", atualizada.titulo());
        assertEquals(VagaStatus.PAUSADA, atualizada.status());
        assertEquals(1, atualizada.quantidadeVagas());
        assertNull(atualizada.etapasTemplate());

        when(vagaRepository.findAll()).thenReturn(List.of(existente));
        when(vagaRepository.findByStatus(VagaStatus.ABERTA)).thenReturn(List.of(existente));
        assertEquals(1, service.listarVagas(null, "novo").size());
        assertEquals(1, service.listarVagas(null, "sao paulo").size());
        assertEquals(1, service.listarVagas(null, "descricao").size());
        assertEquals(0, service.listarVagas(null, "inexistente").size());
        assertEquals(1, service.listarVagas(VagaStatus.ABERTA, " ").size());

        assertEquals("Novo", service.buscarVaga(id).titulo());
        when(vagaRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarVaga(id));
        assertThrows(ResourceNotFoundException.class, () -> service.atualizarVaga(id, vagaReq("X", 1, null, null, null)));
    }

    @Test
    void candidatosCriarAtualizarDuplicidadeEFiltros() {
        UUID id = UUID.randomUUID();
        when(lgpdCryptoService.hashCpf("12345678901")).thenReturn("hash");
        when(candidatoRepository.findByCpfHash("hash")).thenReturn(Optional.empty());
        when(candidatoRepository.save(any())).thenAnswer(i -> {
            Candidato c = i.getArgument(0);
            c.setId(id);
            return c;
        });
        var criado = service.criarCandidato(candReq(" Ana ", "123.456.789-01", true, true));
        assertEquals("Ana", criado.nome());
        assertEquals("Campinas", criado.cidade());
        assertNotNull(criado.consentimentoEm());
        assertEquals("PORTAL", criado.consentimentoOrigem());

        Candidato existente = candidato(id);
        existente.setCpfHash("outro");
        when(candidatoRepository.findById(id)).thenReturn(Optional.of(existente));
        when(candidatoRepository.findByCpfHash("hash")).thenReturn(Optional.of(candidato(UUID.randomUUID())));
        assertThrows(BusinessException.class, () -> service.atualizarCandidato(id, candReq("Ana", "12345678901", false, false)));

        when(candidatoRepository.findByCpfHash("hash")).thenReturn(Optional.of(existente));
        var atualizado = service.atualizarCandidato(id, candReq("Ana 2", "12345678901", false, false));
        assertEquals("Ana 2", atualizado.nome());
        assertFalse(atualizado.consentimentoLgpd());
        assertNull(atualizado.consentimentoEm());

        when(candidatoRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.atualizarCandidato(id, candReq("X", "", null, false)));
        assertThrows(BusinessException.class, () -> service.criarCandidato(candReq("X", "123", null, false)));
        assertThrows(ResourceNotFoundException.class, () -> service.buscarCandidato(id));
        assertThrows(ResourceNotFoundException.class, () -> service.marcarBancoTalentos(id, true));

        when(candidatoRepository.findById(id)).thenReturn(Optional.of(existente));
        assertTrue(service.marcarBancoTalentos(id, true).bancoTalentos());

        Candidato c1 = candidato(UUID.randomUUID());
        c1.setBancoTalentos(true);
        Candidato c2 = candidato(UUID.randomUUID());
        c2.setNome("Bruno");
        c2.setEmail("bruno@x.com");
        c2.setTelefone("8888");
        c2.setCidade("Rio");
        c2.setFonte("LINKEDIN");
        when(candidatoRepository.findByBancoTalentosTrue()).thenReturn(List.of(c1));
        when(candidatoRepository.findAll()).thenReturn(List.of(c1, c2));
        assertEquals(1, service.listarCandidatos(true, null, null, null).size());
        assertEquals(2, service.listarCandidatos(false, null, null, null).size());
        assertEquals(1, service.listarCandidatos(null, "bruno", null, null).size());
        assertEquals(1, service.listarCandidatos(null, "8888", null, null).size());
        assertEquals(1, service.listarCandidatos(null, null, "rio", null).size());
        assertEquals(1, service.listarCandidatos(null, null, null, "linkedin").size());
    }

    @Test
    void criarCandidaturaFluxoEValidacoes() {
        UUID vagaId = UUID.randomUUID();
        UUID candId = UUID.randomUUID();
        CandidaturaRequest req = new CandidaturaRequest(vagaId, candId, " PORTAL ", " obs ");

        when(vagaRepository.findById(vagaId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.criarCandidatura(req));

        when(vagaRepository.findById(vagaId)).thenReturn(Optional.of(vaga(vagaId, VagaStatus.FECHADA, null)));
        assertThrows(BusinessException.class, () -> service.criarCandidatura(req));

        Vaga aberta = vaga(vagaId, VagaStatus.ABERTA, "triagem;entrevista;teste");
        when(vagaRepository.findById(vagaId)).thenReturn(Optional.of(aberta));
        when(candidatoRepository.findById(candId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.criarCandidatura(req));

        when(candidatoRepository.findById(candId)).thenReturn(Optional.of(candidato(candId)));
        when(candidaturaRepository.findByVagaIdAndCandidatoId(vagaId, candId)).thenReturn(Optional.of(new Candidatura()));
        assertThrows(BusinessException.class, () -> service.criarCandidatura(req));

        when(candidaturaRepository.findByVagaIdAndCandidatoId(vagaId, candId)).thenReturn(Optional.empty());
        stubCandidaturaSave();

        var resp = service.criarCandidatura(req);
        assertEquals("TRIAGEM", resp.etapaAtual());
        assertEquals("PORTAL", resp.origem());
        ArgumentCaptor<CandidaturaEtapa> captor = ArgumentCaptor.forClass(CandidaturaEtapa.class);
        verify(candidaturaEtapaRepository, times(3)).save(captor.capture());
        assertEquals(EtapaCandidaturaStatus.EM_ANDAMENTO, captor.getAllValues().get(0).getStatus());
        assertEquals(EtapaCandidaturaStatus.PENDENTE, captor.getAllValues().get(1).getStatus());
        assertNotNull(captor.getAllValues().get(0).getDataInicio());
    }

    @Test
    void criarCandidaturaComTemplateVazioUsaEtapasPadrao() {
        UUID vagaId = UUID.randomUUID();
        UUID candId = UUID.randomUUID();
        when(vagaRepository.findById(vagaId)).thenReturn(Optional.of(vaga(vagaId, VagaStatus.ABERTA, "!!!; ;")));
        when(candidatoRepository.findById(candId)).thenReturn(Optional.of(candidato(candId)));
        when(candidaturaRepository.findByVagaIdAndCandidatoId(vagaId, candId)).thenReturn(Optional.empty());
        stubCandidaturaSave();

        var resp = service.criarCandidatura(new CandidaturaRequest(vagaId, candId, null, null));
        assertEquals("TRIAGEM", resp.etapaAtual());
        verify(candidaturaEtapaRepository, times(5)).save(any());
    }

    @Test
    void moverCandidaturaStatusEtapaEObservacoes() {
        UUID id = UUID.randomUUID();
        UUID vagaId = UUID.randomUUID();
        UUID candId = UUID.randomUUID();
        when(candidaturaRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.moverCandidatura(id, new MoverCandidaturaRequest(null, null, null)));

        Candidatura c = candidatura(id, vagaId, candId, CandidaturaStatus.TRIAGEM, "TRIAGEM");
        when(candidaturaRepository.findById(id)).thenReturn(Optional.of(c));
        Candidato cand = candidato(candId);
        when(candidatoRepository.findById(candId)).thenReturn(Optional.of(cand));
        when(candidatoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(id)).thenReturn(List.of());
        stubCandidaturaSave();
        stubToResponse(vagaId, candId);

        var r = service.moverCandidatura(id, new MoverCandidaturaRequest(
                CandidaturaStatus.BANCO_TALENTOS, null, " mudou "));
        assertEquals(CandidaturaStatus.BANCO_TALENTOS, r.status());
        assertEquals("BANCO_TALENTOS", r.etapaAtual());
        assertEquals("mudou", r.observacoes());
        assertTrue(cand.getBancoTalentos());
        verify(candidatoRepository).save(cand);

        var r2 = service.moverCandidatura(id, new MoverCandidaturaRequest(
                CandidaturaStatus.ENTREVISTA, "Entrevista", null));
        assertEquals("Entrevista", r2.etapaAtual());

        var r3 = service.moverCandidatura(id, new MoverCandidaturaRequest(null, "TESTE", null));
        assertEquals(CandidaturaStatus.ENTREVISTA, r3.status());
        assertEquals("TESTE", r3.etapaAtual());

        var r4 = service.moverCandidatura(id, new MoverCandidaturaRequest(null, "", null));
        assertEquals("TESTE", r4.etapaAtual());
    }

    @Test
    void moverCandidaturaSincronizaEtapas() {
        UUID id = UUID.randomUUID();
        UUID vagaId = UUID.randomUUID();
        UUID candId = UUID.randomUUID();
        Candidatura c = candidatura(id, vagaId, candId, CandidaturaStatus.TRIAGEM, "TRIAGEM");
        CandidaturaEtapa antes = new CandidaturaEtapa();
        antes.setId(UUID.randomUUID());
        antes.setCandidaturaId(id);
        antes.setNome("TRIAGEM");
        antes.setOrdem(1);
        antes.setStatus(EtapaCandidaturaStatus.PENDENTE);
        CandidaturaEtapa atual = new CandidaturaEtapa();
        atual.setId(UUID.randomUUID());
        atual.setCandidaturaId(id);
        atual.setNome("ENTREVISTA");
        atual.setOrdem(2);
        atual.setStatus(EtapaCandidaturaStatus.PENDENTE);
        CandidaturaEtapa depois = new CandidaturaEtapa();
        depois.setId(UUID.randomUUID());
        depois.setCandidaturaId(id);
        depois.setNome("TESTE");
        depois.setOrdem(3);
        depois.setStatus(EtapaCandidaturaStatus.EM_ANDAMENTO);

        when(candidaturaRepository.findById(id)).thenReturn(Optional.of(c));
        when(candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(id)).thenReturn(List.of(antes, atual, depois));
        when(candidaturaEtapaRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        stubCandidaturaSave();
        stubToResponse(vagaId, candId);

        service.moverCandidatura(id, new MoverCandidaturaRequest(CandidaturaStatus.ENTREVISTA, null, null));
        assertEquals(EtapaCandidaturaStatus.CONCLUIDA, antes.getStatus());
        assertNotNull(antes.getDataFim());
        assertEquals(EtapaCandidaturaStatus.EM_ANDAMENTO, atual.getStatus());
        assertNotNull(atual.getDataInicio());
        assertEquals(EtapaCandidaturaStatus.PENDENTE, depois.getStatus());

        atual.setDataInicio(null);
        service.moverCandidatura(id, new MoverCandidaturaRequest(null, "ENTREVISTA", null));
        assertNotNull(atual.getDataInicio());

        c.setStatus(CandidaturaStatus.APROVADA);
        service.moverCandidatura(id, new MoverCandidaturaRequest(null, "ENTREVISTA", null));
        assertEquals(EtapaCandidaturaStatus.CONCLUIDA, atual.getStatus());

        c.setStatus(CandidaturaStatus.REPROVADA);
        service.moverCandidatura(id, new MoverCandidaturaRequest(null, "ENTREVISTA", null));
        assertEquals(EtapaCandidaturaStatus.REPROVADA, atual.getStatus());
    }

    @Test
    void aprovarComESemFuncionario() {
        UUID id = UUID.randomUUID();
        UUID vagaId = UUID.randomUUID();
        UUID candId = UUID.randomUUID();
        Candidatura c = candidatura(id, vagaId, candId, CandidaturaStatus.TESTE, "TESTE");
        when(candidaturaRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.aprovar(id, null, null));

        when(candidaturaRepository.findById(id)).thenReturn(Optional.of(c));
        when(candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(id)).thenReturn(List.of());
        stubCandidaturaSave();
        stubToResponse(vagaId, candId);

        var semFunc = service.aprovar(id, null, null);
        assertEquals(CandidaturaStatus.APROVADA, semFunc.status());
        assertEquals("APROVADA", semFunc.etapaAtual());

        UUID funcId = UUID.randomUUID();
        UUID admissaoId = UUID.randomUUID();
        Funcionario func = new Funcionario();
        func.setId(funcId);
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(func));
        when(admissaoService.criar(any(AdmissaoDto.class))).thenReturn(Admissao.builder().id(admissaoId).build());

        var comFunc = service.aprovar(id, funcId, LocalDate.of(2026, 2, 1));
        assertEquals(funcId, comFunc.funcionarioId());
        assertEquals(admissaoId, comFunc.admissaoId());

        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.aprovar(id, funcId, null));
    }

    @Test
    void listarCandidaturasEBuscarKanban() {
        UUID vagaId = UUID.randomUUID();
        UUID candId = UUID.randomUUID();
        UUID c1 = UUID.randomUUID();
        UUID c2 = UUID.randomUUID();
        Candidatura cand1 = candidatura(c1, vagaId, candId, CandidaturaStatus.TRIAGEM, "TRIAGEM");
        Candidatura cand2 = candidatura(c2, vagaId, candId, CandidaturaStatus.APROVADA, "APROVADA");
        stubToResponse(vagaId, candId);
        when(candidatoRepository.findById(candId)).thenReturn(Optional.of(candidato(candId)));

        when(candidaturaRepository.findByVagaId(vagaId)).thenReturn(List.of(cand1, cand2));
        assertEquals(1, service.listarCandidaturas(vagaId, CandidaturaStatus.TRIAGEM, null).size());
        assertEquals(2, service.listarCandidaturas(vagaId, null, "dev").size());
        assertEquals(1, service.listarCandidaturas(vagaId, null, "aprovada").size());
        var kanban = service.kanbanPorVaga(vagaId);
        assertEquals(CandidaturaStatus.values().length, kanban.size());
        assertEquals(1, kanban.get("TRIAGEM").size());
        assertEquals(1, kanban.get("APROVADA").size());

        when(candidaturaRepository.findByStatus(CandidaturaStatus.APROVADA)).thenReturn(List.of(cand2));
        assertEquals(1, service.listarCandidaturas(null, CandidaturaStatus.APROVADA, null).size());

        when(candidaturaRepository.findAll()).thenReturn(List.of(cand1, cand2));
        assertEquals(2, service.listarCandidaturas(null, null, "ana").size());
        assertEquals(1, service.listarCandidaturas(null, null, "aprovada").size());

        when(candidaturaRepository.findById(c1)).thenReturn(Optional.of(cand1));
        assertEquals(c1, service.buscarCandidatura(c1).id());
        when(candidaturaRepository.findById(c1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarCandidatura(c1));
    }

    @Test
    void etapasListarAdicionarEAtualizar() {
        UUID candId = UUID.randomUUID();
        UUID vagaId = UUID.randomUUID();
        Candidatura c = candidatura(candId, vagaId, UUID.randomUUID(), CandidaturaStatus.TRIAGEM, "TRIAGEM");
        when(candidaturaRepository.findById(candId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.listarEtapas(candId));
        assertThrows(ResourceNotFoundException.class, () -> service.adicionarEtapa(candId, new EtapaUpdateRequest(null, null, null, null, null, null)));

        when(candidaturaRepository.findById(candId)).thenReturn(Optional.of(c));
        CandidaturaEtapa etapa = new CandidaturaEtapa();
        etapa.setId(UUID.randomUUID());
        etapa.setCandidaturaId(candId);
        etapa.setNome("TRIAGEM");
        etapa.setOrdem(1);
        when(candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(candId)).thenReturn(List.of(etapa));
        assertEquals(1, service.listarEtapas(candId).size());

        when(candidaturaEtapaRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        var nova = service.adicionarEtapa(candId, new EtapaUpdateRequest(null, null, null, null, null, null));
        assertEquals("ETAPA_2", nova.nome());
        assertEquals(2, nova.ordem());
        assertEquals(EtapaCandidaturaStatus.PENDENTE, nova.status());

        UUID respId = UUID.randomUUID();
        var nova2 = service.adicionarEtapa(candId, new EtapaUpdateRequest(" teste final ", 7,
                EtapaCandidaturaStatus.EM_ANDAMENTO, " ok ", " obs ", respId));
        assertEquals("TESTE FINAL", nova2.nome());
        assertEquals(7, nova2.ordem());
        assertEquals(EtapaCandidaturaStatus.EM_ANDAMENTO, nova2.status());
        assertEquals(respId, nova2.responsavelId());

        UUID otherCand = UUID.randomUUID();
        UUID etapaId = etapa.getId();
        when(candidaturaEtapaRepository.findById(etapaId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.atualizarEtapa(candId, etapaId,
                new EtapaUpdateRequest(null, null, null, null, null, null)));

        when(candidaturaEtapaRepository.findById(etapaId)).thenReturn(Optional.of(etapa));
        etapa.setCandidaturaId(otherCand);
        assertThrows(BusinessException.class, () -> service.atualizarEtapa(candId, etapaId,
                new EtapaUpdateRequest(null, null, null, null, null, null)));

        etapa.setCandidaturaId(candId);
        when(candidaturaEtapaRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        stubCandidaturaSave();
        var upd = service.atualizarEtapa(candId, etapaId, new EtapaUpdateRequest(null, null,
                EtapaCandidaturaStatus.EM_ANDAMENTO, " avancou ", " obs ", respId));
        assertEquals(EtapaCandidaturaStatus.EM_ANDAMENTO, upd.status());
        assertNotNull(upd.dataInicio());
        assertNull(upd.dataFim());

        var upd2 = service.atualizarEtapa(candId, etapaId, new EtapaUpdateRequest(null, null,
                EtapaCandidaturaStatus.CONCLUIDA, null, null, null));
        assertEquals(EtapaCandidaturaStatus.CONCLUIDA, upd2.status());
        assertNotNull(upd2.dataFim());

        when(candidaturaRepository.findById(candId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.atualizarEtapa(candId, etapaId,
                new EtapaUpdateRequest(null, null, null, null, null, null)));
    }

    @Test
    void documentosEvidenciasECurriculo() {
        UUID candId = UUID.randomUUID();
        when(candidatoRepository.findById(candId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.registrarEvidenciaConsentimento(candId, "a", "b"));
        assertThrows(ResourceNotFoundException.class, () -> service.registrarDocumentoCandidato(candId,
                TipoDocumentoCandidato.CURRICULO, "a", "b", "m", 1L, new byte[]{1}));
        assertThrows(ResourceNotFoundException.class, () -> service.listarDocumentosCandidato(candId, null));
        assertThrows(ResourceNotFoundException.class, () -> service.registrarCurriculo(candId, "a", "b"));

        Candidato cand = candidato(candId);
        when(candidatoRepository.findById(candId)).thenReturn(Optional.of(cand));
        when(candidatoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var ev = service.registrarEvidenciaConsentimento(candId, " termo.pdf ", " /docs/termo.pdf ");
        assertEquals("termo.pdf", ev.consentimentoEvidenciaNome());
        assertEquals("/docs/termo.pdf", ev.consentimentoEvidenciaUrl());

        CandidatoDocumento ativo = new CandidatoDocumento();
        ativo.setId(UUID.randomUUID());
        ativo.setAtivo(true);
        ativo.setVersao(2);
        CandidatoDocumento inativo = new CandidatoDocumento();
        inativo.setId(UUID.randomUUID());
        inativo.setAtivo(false);
        inativo.setVersao(1);
        when(candidatoDocumentoRepository.findByCandidatoIdAndTipoOrderByVersaoDesc(candId, TipoDocumentoCandidato.CURRICULO))
                .thenReturn(List.of(ativo, inativo));
        when(candidatoDocumentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        var doc = service.registrarDocumentoCandidato(candId, TipoDocumentoCandidato.CURRICULO,
                " cv.pdf ", " /docs/cv.pdf ", " application/pdf ", 10L, "abc".getBytes());
        assertEquals(3, doc.versao());
        assertFalse(ativo.getAtivo());
        assertNotNull(doc.sha256());
        verify(candidatoDocumentoRepository).save(ativo);

        var docSemHash = service.registrarDocumentoCandidato(candId, TipoDocumentoCandidato.CONSENTIMENTO_LGPD,
                null, null, null, null, null);
        assertNull(docSemHash.sha256());
        assertNull(docSemHash.nomeArquivo());

        when(candidatoDocumentoRepository.findByCandidatoIdOrderByCreatedAtDesc(candId)).thenReturn(List.of(inativo));
        when(candidatoDocumentoRepository.findByCandidatoIdAndTipoOrderByVersaoDesc(candId, TipoDocumentoCandidato.CONSENTIMENTO_LGPD))
                .thenReturn(List.of(inativo));
        assertEquals(1, service.listarDocumentosCandidato(candId, null).size());
        assertEquals(1, service.listarDocumentosCandidato(candId, TipoDocumentoCandidato.CONSENTIMENTO_LGPD).size());

        var cur = service.registrarCurriculo(candId, " curriculo.pdf ", " /docs/c.pdf ");
        assertEquals("curriculo.pdf", cur.curriculoNome());
        assertEquals("/docs/c.pdf", cur.curriculoUrl());
    }

    @Test
    void admitirCandidato() {
        UUID candId = UUID.randomUUID();
        UUID vagaId = UUID.randomUUID();
        UUID candDocId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        UUID admissaoId = UUID.randomUUID();
        Candidatura c = candidatura(candDocId, vagaId, candId, CandidaturaStatus.APROVADA, "APROVADA");

        when(candidaturaRepository.findById(candDocId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.admitir(candDocId,
                new AdmitirCandidatoRequest(new FuncionarioDto(), true)));

        when(candidaturaRepository.findById(candDocId)).thenReturn(Optional.of(c));
        c.setStatus(CandidaturaStatus.REPROVADA);
        assertThrows(BusinessException.class, () -> service.admitir(candDocId,
                new AdmitirCandidatoRequest(new FuncionarioDto(), true)));
        c.setStatus(CandidaturaStatus.DESISTIU);
        assertThrows(BusinessException.class, () -> service.admitir(candDocId,
                new AdmitirCandidatoRequest(new FuncionarioDto(), true)));

        c.setStatus(CandidaturaStatus.APROVADA);
        Candidato cand = candidato(candId);
        when(candidatoRepository.findById(candId)).thenReturn(Optional.of(cand));
        when(candidatoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FuncionarioDto dto = new FuncionarioDto();
        when(funcionarioService.criar(any(FuncionarioDto.class)))
                .thenReturn(FuncionarioResponse.builder().id(funcId).build());
        when(admissaoService.criar(any(AdmissaoDto.class)))
                .thenReturn(Admissao.builder().id(admissaoId).build());
        when(candidaturaEtapaRepository.findByCandidaturaIdOrderByOrdemAsc(candDocId)).thenReturn(List.of());
        stubCandidaturaSave();
        stubToResponse(vagaId, candId);

        var resp = service.admitir(candDocId, new AdmitirCandidatoRequest(dto, true));
        assertEquals(CandidaturaStatus.APROVADA, resp.status());
        assertEquals("ADMISSAO", resp.etapaAtual());
        assertEquals(funcId, resp.funcionarioId());
        assertEquals(admissaoId, resp.admissaoId());
        assertEquals("Ana Souza", dto.getNome());
        assertEquals("12345678901", dto.getCpf());
        assertEquals("ana@email.com", dto.getEmail());
        assertEquals("11999990000", dto.getTelefone());
        assertEquals("11999990000", dto.getTelefoneCelular());
        assertEquals("Sao Paulo", dto.getCidade());
        assertEquals("SP", dto.getEstado());
        assertTrue(cand.getBancoTalentos());

        FuncionarioDto preenchido = new FuncionarioDto();
        preenchido.setNome("Bia");
        preenchido.setCpf("999");
        preenchido.setEmail("bia@x.com");
        preenchido.setTelefone("1");
        preenchido.setTelefoneCelular("2");
        preenchido.setCidade("Rio");
        preenchido.setEstado("RJ");
        var resp2 = service.admitir(candDocId, new AdmitirCandidatoRequest(preenchido, false));
        assertEquals(funcId, resp2.funcionarioId());
        assertEquals("Bia", preenchido.getNome());
        assertFalse(cand.getBancoTalentos());

        when(candidatoRepository.findById(candId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.admitir(candDocId,
                new AdmitirCandidatoRequest(new FuncionarioDto(), true)));
    }

    @Test
    void indicadoresEntrevistasEConsentimento() {
        when(vagaRepository.findByStatus(VagaStatus.ABERTA)).thenReturn(List.of(new Vaga(), new Vaga()));
        when(candidatoRepository.count()).thenReturn(5L);
        when(candidaturaRepository.count()).thenReturn(3L);
        when(candidatoRepository.findByBancoTalentosTrue()).thenReturn(List.of(new Candidato()));
        when(candidaturaRepository.contarPorStatus())
                .thenReturn(List.<Object[]>of(new Object[]{CandidaturaStatus.TRIAGEM, 2L}));
        var ind = service.indicadores();
        assertEquals(2L, ind.totalVagasAbertas());
        assertEquals(5L, ind.totalCandidatos());
        assertEquals(3L, ind.totalCandidaturas());
        assertEquals(1L, ind.totalBancoTalentos());
        assertEquals(2L, ind.candidaturasPorStatus().get("TRIAGEM"));
        assertEquals(0L, ind.candidaturasPorStatus().get("APROVADA"));

        UUID candId = UUID.randomUUID();
        LocalDateTime agora = LocalDateTime.of(2026, 3, 1, 10, 0);
        when(candidaturaRepository.findById(candId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.agendarEntrevista(
                new EntrevistaRequest(candId, null, agora, null, null, null, null)));

        Candidatura c = candidatura(candId, UUID.randomUUID(), UUID.randomUUID(), CandidaturaStatus.TRIAGEM, "TRIAGEM");
        when(candidaturaRepository.findById(candId)).thenReturn(Optional.of(c));
        when(entrevistaRepository.save(any())).thenAnswer(i -> {
            Entrevista e = i.getArgument(0);
            e.setId(UUID.randomUUID());
            return e;
        });
        var entrevista = service.agendarEntrevista(new EntrevistaRequest(candId, null, agora, null, " Sala 1 ", null, " feed "));
        assertEquals(TipoEntrevista.ONLINE, entrevista.tipo());
        assertEquals(StatusEntrevista.AGENDADA, entrevista.status());
        assertEquals("Sala 1", entrevista.local());
        assertEquals("feed", entrevista.feedback());

        Entrevista e = new Entrevista();
        e.setId(UUID.randomUUID());
        e.setCandidaturaId(candId);
        e.setDataHora(agora);
        e.setTipo(TipoEntrevista.PRESENCIAL);
        e.setStatus(StatusEntrevista.AGENDADA);
        when(entrevistaRepository.findAll()).thenReturn(List.of(e));
        when(entrevistaRepository.findByCandidaturaIdOrderByDataHoraDesc(candId)).thenReturn(List.of(e));
        assertEquals(1, service.listarEntrevistas(null).size());
        assertEquals(1, service.listarEntrevistas(candId).size());

        ConsentimentoCandidatoRequest cons = new ConsentimentoCandidatoRequest(true, " SITE ", " v2 ");
        when(candidatoRepository.findById(candId)).thenReturn(Optional.of(candidato(candId)));
        when(candidatoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        var cand = service.registrarConsentimento(candId, cons);
        assertTrue(cand.consentimentoLgpd());
        assertEquals("SITE", cand.consentimentoOrigem());
        assertEquals("v2", cand.consentimentoVersao());
        assertNotNull(cand.consentimentoEm());
    }

    @Test
    @SuppressWarnings("unused")
    void kanbanVazio() {
        UUID vagaId = UUID.randomUUID();
        when(candidaturaRepository.findByVagaId(vagaId)).thenReturn(List.of());
        Map<String, List<CandidaturaResponse>> mapa = service.kanbanPorVaga(vagaId);
        assertEquals(CandidaturaStatus.values().length, mapa.size());
    }
}
