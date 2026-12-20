package br.com.callcenter.moduloqualidade.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.*; import java.util.UUID;
@Entity @Table(name="qa_monitorias") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MonitoriaQualidade {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Column(name="avaliador_id") private UUID avaliadorId;
    @Column(name="data_avaliacao",nullable=false) private LocalDate dataAvaliacao;
    @Column(length=30) private String canal;
    @Column(length=80) private String protocolo;
    @Column(nullable=false,precision=5,scale=2) private BigDecimal nota;
    @Column(name="criterio_json",columnDefinition="TEXT") private String criterioJson;
    @Column(columnDefinition="TEXT") private String feedback;
    @Column(columnDefinition="TEXT") private String observacoes;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(dataAvaliacao==null) dataAvaliacao=LocalDate.now(); }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
