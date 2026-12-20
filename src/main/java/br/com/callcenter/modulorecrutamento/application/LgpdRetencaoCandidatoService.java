package br.com.callcenter.modulorecrutamento.application;

import br.com.callcenter.modulorecrutamento.domain.entity.Candidato;
import br.com.callcenter.modulorecrutamento.domain.entity.Candidatura;
import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaStatus;
import br.com.callcenter.modulorecrutamento.domain.repository.CandidatoRepository;
import br.com.callcenter.modulorecrutamento.domain.repository.CandidaturaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class LgpdRetencaoCandidatoService {

    private static final Set<CandidaturaStatus> STATUS_ATIVOS = EnumSet.of(
            CandidaturaStatus.TRIAGEM,
            CandidaturaStatus.ENTREVISTA,
            CandidaturaStatus.TESTE,
            CandidaturaStatus.OFERTA
    );

    private final CandidatoRepository candidatoRepository;
    private final CandidaturaRepository candidaturaRepository;
    private final int anosRetencao;
    private final boolean habilitada;

    public LgpdRetencaoCandidatoService(
            CandidatoRepository candidatoRepository,
            CandidaturaRepository candidaturaRepository,
            @Value("${app.lgpd.retencao-candidatos.anos:2}") int anosRetencao,
            @Value("${app.lgpd.retencao-candidatos.habilitada:false}") boolean habilitada) {
        this.candidatoRepository = candidatoRepository;
        this.candidaturaRepository = candidaturaRepository;
        this.anosRetencao = anosRetencao;
        this.habilitada = habilitada;
    }

    @Scheduled(cron = "${app.lgpd.retencao-candidatos.cron:0 45 2 * * *}", zone = "America/Sao_Paulo")
    public void executarAgendado() {
        if (!habilitada) return;
        int n = executarRetencao();
        log.info("Retenção LGPD candidatos: {} cadastro(s) anonimizados", n);
    }

    @Transactional
    public int executarRetencao() {
        if (!habilitada || anosRetencao <= 0) return 0;
        LocalDateTime limite = LocalDateTime.now().minusYears(anosRetencao);
        List<Candidato> candidatos = candidatoRepository.findByAnonimizadoEmIsNullAndBancoTalentosFalseAndCreatedAtBefore(limite);
        int total = 0;
        LocalDate hoje = LocalDate.now();
        for (Candidato c : candidatos) {
            if (Boolean.TRUE.equals(c.getConsentimentoLgpd())) continue;
            List<Candidatura> candidaturas = candidaturaRepository.findByCandidatoId(c.getId());
            boolean temAtiva = candidaturas.stream().anyMatch(cc -> STATUS_ATIVOS.contains(cc.getStatus()));
            if (temAtiva) continue;
            anonimizar(c, hoje);
            total++;
        }
        return total;
    }

    private void anonimizar(Candidato c, LocalDate hoje) {
        c.setNome("Candidato anonimizado");
        c.setCpf(null);
        c.setCpfHash(null);
        c.setEmail(null);
        c.setTelefone(null);
        c.setCidade(null);
        c.setEstado(null);
        c.setLinkedinUrl(null);
        c.setCurriculoUrl(null);
        c.setCurriculoNome(null);
        c.setObservacoes(null);
        c.setConsentimentoLgpd(false);
        c.setConsentimentoEm(null);
        c.setConsentimentoOrigem(null);
        c.setConsentimentoVersao(null);
        c.setConsentimentoEvidenciaUrl(null);
        c.setConsentimentoEvidenciaNome(null);
        c.setAnonimizadoEm(hoje);
    }
}
