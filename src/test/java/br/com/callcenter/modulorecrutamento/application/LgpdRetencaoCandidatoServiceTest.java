package br.com.callcenter.modulorecrutamento.application;

import br.com.callcenter.modulorecrutamento.domain.entity.Candidato;
import br.com.callcenter.modulorecrutamento.domain.entity.Candidatura;
import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaStatus;
import br.com.callcenter.modulorecrutamento.domain.repository.CandidatoRepository;
import br.com.callcenter.modulorecrutamento.domain.repository.CandidaturaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LgpdRetencaoCandidatoServiceTest {

    @Mock
    private CandidatoRepository candidatoRepository;
    @Mock
    private CandidaturaRepository candidaturaRepository;

    @Test
    void anonimizaCandidatoElegivelSemConsentimentoENaoAtivo() {
        UUID id = UUID.randomUUID();
        Candidato candidato = Candidato.builder()
                .id(id)
                .nome("Ana")
                .cpf("12345678901")
                .cpfHash("hash")
                .email("ana@teste.local")
                .telefone("11999990000")
                .consentimentoLgpd(false)
                .bancoTalentos(false)
                .createdAt(LocalDateTime.now().minusYears(3))
                .build();
        when(candidatoRepository.findByAnonimizadoEmIsNullAndBancoTalentosFalseAndCreatedAtBefore(any()))
                .thenReturn(List.of(candidato));
        when(candidaturaRepository.findByCandidatoId(id))
                .thenReturn(List.of(Candidatura.builder().status(CandidaturaStatus.REPROVADA).build()));

        LgpdRetencaoCandidatoService service = new LgpdRetencaoCandidatoService(candidatoRepository, candidaturaRepository, 2, true);
        int total = service.executarRetencao();

        assertThat(total).isEqualTo(1);
        assertThat(candidato.getNome()).isEqualTo("Candidato anonimizado");
        assertThat(candidato.getCpf()).isNull();
        assertThat(candidato.getCpfHash()).isNull();
        assertThat(candidato.getEmail()).isNull();
        assertThat(candidato.getTelefone()).isNull();
        assertThat(candidato.getAnonimizadoEm()).isEqualTo(LocalDate.now());
    }

    @Test
    void naoAnonimizaQuandoDesabilitadoOuComProcessoAtivo() {
        LgpdRetencaoCandidatoService desabilitado = new LgpdRetencaoCandidatoService(candidatoRepository, candidaturaRepository, 2, false);
        assertThat(desabilitado.executarRetencao()).isZero();
        verifyNoInteractions(candidatoRepository);

        UUID id = UUID.randomUUID();
        Candidato candidato = Candidato.builder().id(id).nome("Ana").consentimentoLgpd(false).bancoTalentos(false).createdAt(LocalDateTime.now().minusYears(3)).build();
        when(candidatoRepository.findByAnonimizadoEmIsNullAndBancoTalentosFalseAndCreatedAtBefore(any())).thenReturn(List.of(candidato));
        when(candidaturaRepository.findByCandidatoId(id)).thenReturn(List.of(Candidatura.builder().status(CandidaturaStatus.ENTREVISTA).build()));

        LgpdRetencaoCandidatoService habilitado = new LgpdRetencaoCandidatoService(candidatoRepository, candidaturaRepository, 2, true);
        assertThat(habilitado.executarRetencao()).isZero();
        assertThat(candidato.getNome()).isEqualTo("Ana");
        assertThat(candidato.getAnonimizadoEm()).isNull();
    }
}
