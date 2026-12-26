package br.com.callcenter.modulosst.domain.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime; import java.util.UUID;
@Entity @Table(name="sst_anexos") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SstAnexo {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="referencia_tipo", nullable=false, length=20) private String referenciaTipo; // ASO, ATESTADO
    @Column(name="referencia_id", nullable=false) private UUID referenciaId;
    @Column(name="funcionario_id") private UUID funcionarioId;
    @Column(name="nome_arquivo", nullable=false, length=255) private String nomeArquivo;
    @Column(name="caminho_arquivo", nullable=false, length=500) private String caminhoArquivo;
    @Column(name="tipo_mime", length=120) private String tipoMime;
    @Column(name="tamanho_bytes") private Long tamanhoBytes;
    @Column(name="uploaded_by") private UUID uploadedBy;
    @Column(columnDefinition="TEXT") private String observacoes;
    @Column(name="created_at", nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
