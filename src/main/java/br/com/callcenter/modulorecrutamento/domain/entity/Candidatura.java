package br.com.callcenter.modulorecrutamento.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "candidaturas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "vaga_id", nullable = false)
    private UUID vagaId;

    @Column(name = "candidato_id", nullable = false)
    private UUID candidatoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private CandidaturaStatus status;

    @Column(name = "etapa_atual", nullable = false, length = 60)
    private String etapaAtual;

    @Column(length = 60)
    private String origem;

    @Column(name = "nota_geral", precision = 5, scale = 2)
    private BigDecimal notaGeral;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "data_inscricao", nullable = false)
    private LocalDate dataInscricao;

    @Column(name = "data_ultima_movimentacao", nullable = false)
    private LocalDateTime dataUltimaMovimentacao;

    @Column(name = "funcionario_id")
    private UUID funcionarioId;

    @Column(name = "admissao_id")
    private UUID admissaoId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime agora = LocalDateTime.now();
        createdAt = agora;
        updatedAt = agora;
        if (dataInscricao == null) dataInscricao = LocalDate.now();
        if (dataUltimaMovimentacao == null) dataUltimaMovimentacao = agora;
        if (status == null) status = CandidaturaStatus.TRIAGEM;
        if (etapaAtual == null) etapaAtual = status.name();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
