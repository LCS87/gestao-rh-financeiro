package br.com.callcenter.modulosst.domain.entity;
import br.com.callcenter.core.lgpd.LgpdStringCryptoConverter;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.UUID;
@Entity @Table(name="sst_exames_aso") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExameAso {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Enumerated(EnumType.STRING) @Column(name="tipo_exame",nullable=false,length=40) private TipoExameAso tipoExame;
    @Column(name="data_exame",nullable=false) private LocalDate dataExame;
    @Column(name="data_vencimento") private LocalDate dataVencimento;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private ResultadoAso resultado;
    @Column(name="medico_nome",length=150) private String medicoNome;
    @Column(length=30) private String crm;
    @Column(length=150) private String clinica;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(columnDefinition="TEXT") private String observacoes;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(columnDefinition="TEXT") private String restricoes;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(resultado==null) resultado=ResultadoAso.APTO; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
