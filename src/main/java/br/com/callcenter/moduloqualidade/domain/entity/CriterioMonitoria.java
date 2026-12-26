package br.com.callcenter.moduloqualidade.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.UUID;
@Entity @Table(name="qualidade_criterios_monitoria") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CriterioMonitoria {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable=false,length=120) private String nome;
    @Column(length=500) private String descricao;
    @Column(nullable=false, precision=5, scale=2) private BigDecimal peso;
    @Column(nullable=false) private Boolean ativo;
    @Column(nullable=false) private Integer ordem;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(ativo==null) ativo=true; if(peso==null) peso=BigDecimal.ONE; if(ordem==null) ordem=0; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
