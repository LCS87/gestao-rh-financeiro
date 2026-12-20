package br.com.callcenter.moduloqualidade.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.UUID;
@Entity @Table(name="qa_pdis") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Pdi {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Column(name="responsavel_id") private UUID responsavelId;
    @Column(nullable=false,columnDefinition="TEXT") private String objetivo;
    @Column(columnDefinition="TEXT") private String acao;
    @Column(name="data_inicio",nullable=false) private LocalDate dataInicio;
    @Column(name="data_fim_prevista") private LocalDate dataFimPrevista;
    @Column(name="data_conclusao") private LocalDate dataConclusao;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private StatusPdi status;
    @Column(columnDefinition="TEXT") private String resultado;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(dataInicio==null) dataInicio=LocalDate.now(); if(status==null) status=StatusPdi.ABERTO; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
