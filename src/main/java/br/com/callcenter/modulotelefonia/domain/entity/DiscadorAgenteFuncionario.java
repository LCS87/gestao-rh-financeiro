package br.com.callcenter.modulotelefonia.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime; import java.util.UUID;
@Entity @Table(name="discador_agente_funcionario") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DiscadorAgenteFuncionario {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable=false,length=30) private String source;
    @Column(name="agent_id",nullable=false,length=80) private String agentId;
    @Column(name="agent_name",length=150) private String agentName;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Column(nullable=false) private Boolean ativo;
    @Column(columnDefinition="TEXT") private String observacoes;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(source==null) source="MIRROR_DB"; if(ativo==null) ativo=true; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
