package br.com.callcenter.modulosst.domain.entity;
import br.com.callcenter.core.lgpd.LgpdStringCryptoConverter;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.UUID;
@Entity @Table(name="sst_pcmso_eventos") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PcmsoEvento {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="funcionario_id") private UUID funcionarioId;
    @Column(name="tipo_evento",nullable=false,length=60) private String tipoEvento;
    @Column(nullable=false,length=150) private String titulo;
    @Column(name="data_prevista",nullable=false) private LocalDate dataPrevista;
    @Column(name="data_realizacao") private LocalDate dataRealizacao;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private StatusPcmsoEvento status;
    @Column(length=150) private String responsavel;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(columnDefinition="TEXT") private String observacoes;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(status==null) status=StatusPcmsoEvento.PENDENTE; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
