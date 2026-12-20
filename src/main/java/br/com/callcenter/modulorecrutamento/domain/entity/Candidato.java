package br.com.callcenter.modulorecrutamento.domain.entity;

import br.com.callcenter.core.lgpd.LgpdStringCryptoConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "candidatos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidato {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String cpf;

    @Column(name = "cpf_hash", unique = true, length = 64)
    private String cpfHash;

    private String email;

    @Column(length = 20)
    private String telefone;

    @Column(length = 100)
    private String cidade;

    @Column(length = 2)
    private String estado;

    @Column(name = "linkedin_url", length = 500)
    private String linkedinUrl;

    @Column(name = "curriculo_url", length = 500)
    private String curriculoUrl;

    @Column(length = 60)
    private String fonte;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "banco_talentos", nullable = false)
    private Boolean bancoTalentos;

    @Column(name = "consentimento_lgpd", nullable = false)
    private Boolean consentimentoLgpd;

    @Column(name = "consentimento_em")
    private LocalDateTime consentimentoEm;

    @Column(name = "consentimento_origem", length = 60)
    private String consentimentoOrigem;

    @Column(name = "consentimento_versao", length = 60)
    private String consentimentoVersao;

    @Column(name = "consentimento_evidencia_url", length = 500)
    private String consentimentoEvidenciaUrl;

    @Column(name = "consentimento_evidencia_nome")
    private String consentimentoEvidenciaNome;

    @Column(name = "curriculo_nome")
    private String curriculoNome;

    @Column(name = "anonimizado_em")
    private LocalDate anonimizadoEm;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime agora = LocalDateTime.now();
        createdAt = agora;
        updatedAt = agora;
        if (bancoTalentos == null) bancoTalentos = false;
        if (consentimentoLgpd == null) consentimentoLgpd = false;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
