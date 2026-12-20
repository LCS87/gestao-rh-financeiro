package br.com.callcenter.modulotelefonia.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime; import java.util.UUID;
@Entity @Table(name="discador_sessoes") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DiscadorSessao {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable=false,length=30) private String source;
    @Column(name="external_id",length=120) private String externalId;
    @Column(name="agent_id",length=80) private String agentId;
    @Column(name="agent_name",length=150) private String agentName;
    @Column(name="funcionario_id") private UUID funcionarioId;
    @Column(name="login_at") private LocalDateTime loginAt;
    @Column(name="logout_at") private LocalDateTime logoutAt;
    @Column(name="duracao_segundos") private Integer duracaoSegundos;
    @Column(nullable=false,length=30) private String status;
    @Column(name="payload_hash",length=64) private String payloadHash;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(source==null) source="MIRROR_DB"; if(status==null) status="IMPORTADO"; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
