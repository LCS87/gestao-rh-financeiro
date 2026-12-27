package br.com.callcenter.modulorecrutamento.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorecrutamento.api.dto.CandidatoResponse;
import br.com.callcenter.modulorecrutamento.api.dto.ConsentimentoCandidatoRequest;
import br.com.callcenter.modulorecrutamento.domain.entity.Candidato;
import br.com.callcenter.modulorecrutamento.domain.repository.*;
import br.com.callcenter.modulorh.application.AdmissaoService;
import br.com.callcenter.modulorh.application.FuncionarioService;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import br.com.callcenter.core.lgpd.LgpdCryptoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecrutamentoServiceLgpdTest {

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
    private UUID candidatoId;

    @BeforeEach
    void setUp() {
        service = new RecrutamentoService(vagaRepository, candidatoRepository, candidaturaRepository,
                candidaturaEtapaRepository, entrevistaRepository, candidatoDocumentoRepository,
                funcionarioRepository, funcionarioService, admissaoService, lgpdCryptoService);
        candidatoId = UUID.randomUUID();
    }

    private Candidato candidato() {
        Candidato c = new Candidato();
        c.setId(candidatoId);
        c.setNome("Ana Souza");
        c.setCpf("12345678901");
        c.setEmail("ana@email.com");
        c.setTelefone("11999990000");
        c.setCidade("Sao Paulo");
        c.setEstado("SP");
        c.setLinkedinUrl("https://linkedin.com/in/ana");
        c.setCurriculoUrl("/docs/cv.pdf");
        c.setCurriculoNome("cv.pdf");
        c.setConsentimentoLgpd(true);
        c.setConsentimentoEm(java.time.LocalDateTime.of(2026, 1, 1, 10, 0));
        c.setConsentimentoOrigem("PORTAL");
        c.setConsentimentoVersao("v1");
        return c;
    }

    @Test
    void anonimizarCandidato_removePiiEMarcaData() {
        Candidato c = candidato();
        when(candidatoRepository.findById(candidatoId)).thenReturn(Optional.of(c));
        when(candidatoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CandidatoResponse resp = service.anonimizarCandidato(candidatoId, "Solicitação titular");

        assertEquals("Candidato anonimizado", resp.nome());
        assertNull(resp.cpf());
        assertNull(resp.email());
        assertNull(resp.telefone());
        assertFalse(Boolean.TRUE.equals(resp.consentimentoLgpd()));
        assertNotNull(resp.anonimizadoEm());
        assertEquals(LocalDate.now(), resp.anonimizadoEm());

        ArgumentCaptor<Candidato> captor = ArgumentCaptor.forClass(Candidato.class);
        verify(candidatoRepository).save(captor.capture());
        Candidato salvo = captor.getValue();
        assertNull(salvo.getCidade());
        assertNull(salvo.getLinkedinUrl());
        assertNull(salvo.getCurriculoUrl());
        assertEquals("Anonimizado: Solicitação titular", salvo.getObservacoes());
    }

    @Test
    void anonimizarCandidato_jaAnonimizado_eIdempotente() {
        Candidato c = candidato();
        c.setAnonimizadoEm(LocalDate.of(2026, 12, 1));
        c.setNome("Candidato anonimizado");
        when(candidatoRepository.findById(candidatoId)).thenReturn(Optional.of(c));

        CandidatoResponse resp = service.anonimizarCandidato(candidatoId, "outra");

        assertEquals(LocalDate.of(2026, 12, 1), resp.anonimizadoEm());
        verify(candidatoRepository, never()).save(any());
    }

    @Test
    void anonimizarCandidato_inexistente_lanca404() {
        when(candidatoRepository.findById(candidatoId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.anonimizarCandidato(candidatoId, null));
    }

    @Test
    void registrarConsentimento_revogacaoLimpaData() {
        Candidato c = candidato();
        when(candidatoRepository.findById(candidatoId)).thenReturn(Optional.of(c));
        when(candidatoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CandidatoResponse resp = service.registrarConsentimento(candidatoId, new ConsentimentoCandidatoRequest(false, "PORTAL", "v2"));

        assertFalse(Boolean.TRUE.equals(resp.consentimentoLgpd()));
        assertNull(resp.consentimentoEm());
        assertEquals("PORTAL", resp.consentimentoOrigem());
        assertEquals("v2", resp.consentimentoVersao());
    }

    @Test
    void registrarConsentimento_concessaoDefineData() {
        Candidato c = candidato();
        c.setConsentimentoLgpd(false);
        c.setConsentimentoEm(null);
        when(candidatoRepository.findById(candidatoId)).thenReturn(Optional.of(c));
        when(candidatoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CandidatoResponse resp = service.registrarConsentimento(candidatoId, new ConsentimentoCandidatoRequest(true, "RH", "v3"));

        assertTrue(Boolean.TRUE.equals(resp.consentimentoLgpd()));
        assertNotNull(resp.consentimentoEm());
        assertEquals("RH", resp.consentimentoOrigem());
    }

    @Test
    void exportarCandidatosCsv_mascaraCpfEIncluiAnonimizado() {
        Candidato c = candidato();
        c.setAnonimizadoEm(LocalDate.of(2026, 12, 1));
        Candidato c2 = candidato();
        c2.setId(UUID.randomUUID());
        c2.setNome("Bruno");
        c2.setCpf(null);
        c2.setAnonimizadoEm(null);
        when(candidatoRepository.findAll()).thenReturn(List.of(c, c2));

        String csv = new String(service.exportarCandidatosCsv(), java.nio.charset.StandardCharsets.UTF_8);

        assertTrue(csv.startsWith("id;nome;cpf;email;telefone;cidade;estado;fonte;bancoTalentos;consentimentoLgpd;anonimizadoEm"));
        assertTrue(csv.contains("Ana Souza"));
        assertFalse(csv.contains("12345678901"));
        assertTrue(csv.contains("***.***.***-01"));
        assertTrue(csv.contains("2026-12-01"));
        assertTrue(csv.contains("Bruno"));
    }
}
