package br.com.callcenter.moduloqualidade.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.UUID;
@Entity @Table(name="qa_feedbacks") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeedbackDesempenho {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Column(name="avaliador_id") private UUID avaliadorId;
    @Column(name="data_feedback",nullable=false) private LocalDate dataFeedback;
    @Column(nullable=false,length=30) private String tipo;
    @Column(nullable=false,columnDefinition="TEXT") private String texto;
    @Column(name="plano_acao",columnDefinition="TEXT") private String planoAcao;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @PrePersist void onCreate(){ createdAt=LocalDateTime.now(); if(dataFeedback==null) dataFeedback=LocalDate.now(); if(tipo==null) tipo="FEEDBACK"; }
}
