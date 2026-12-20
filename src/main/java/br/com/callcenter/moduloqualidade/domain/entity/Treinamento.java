package br.com.callcenter.moduloqualidade.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.UUID;
@Entity @Table(name="qa_treinamentos") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Treinamento {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable=false,length=150) private String titulo;
    @Column(columnDefinition="TEXT") private String descricao;
    @Column(length=150) private String instrutor;
    @Column(name="data_inicio") private LocalDate dataInicio;
    @Column(name="data_fim") private LocalDate dataFim;
    @Column(name="carga_horaria") private Integer cargaHoraria;
    @Column(nullable=false,length=30) private String status;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(status==null) status="PLANEJADO"; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
