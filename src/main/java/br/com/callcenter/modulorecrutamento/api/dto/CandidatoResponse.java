package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.Candidato;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CandidatoResponse(
        UUID id, String nome, String cpf, String email, String telefone, String cidade, String estado,
        String linkedinUrl, String curriculoUrl, String curriculoNome, String fonte, String observacoes,
        Boolean bancoTalentos, Boolean consentimentoLgpd, LocalDateTime consentimentoEm,
        String consentimentoOrigem, String consentimentoVersao,
        String consentimentoEvidenciaUrl, String consentimentoEvidenciaNome,
        LocalDate anonimizadoEm
) {
    public static CandidatoResponse from(Candidato c) {
        return new CandidatoResponse(c.getId(), c.getNome(), c.getCpf(), c.getEmail(), c.getTelefone(),
                c.getCidade(), c.getEstado(), c.getLinkedinUrl(), c.getCurriculoUrl(), c.getCurriculoNome(),
                c.getFonte(), c.getObservacoes(), c.getBancoTalentos(), c.getConsentimentoLgpd(),
                c.getConsentimentoEm(), c.getConsentimentoOrigem(), c.getConsentimentoVersao(),
                c.getConsentimentoEvidenciaUrl(), c.getConsentimentoEvidenciaNome(),
                c.getAnonimizadoEm());
    }
}
