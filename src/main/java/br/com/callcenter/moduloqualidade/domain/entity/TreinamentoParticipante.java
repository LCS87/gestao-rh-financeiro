package br.com.callcenter.moduloqualidade.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.*; import java.util.UUID;
@Entity @Table(name="qa_treinamento_participantes") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TreinamentoParticipante {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="treinamento_id",nullable=false) private UUID treinamentoId;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Column(nullable=false,length=30) private String status;
    @Column(precision=5,scale=2) private BigDecimal nota;
    @Column(name="certificado_emitido",nullable=false) private Boolean certificadoEmitido;
    @Column(name="certificado_codigo",length=80) private String certificadoCodigo;
    @Column(name="data_conclusao") private LocalDate dataConclusao;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(status==null) status="INSCRITO"; if(certificadoEmitido==null) certificadoEmitido=false; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
