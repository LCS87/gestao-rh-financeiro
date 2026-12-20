package br.com.callcenter.modulosst.domain.entity;
import br.com.callcenter.core.lgpd.LgpdStringCryptoConverter;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.UUID;
@Entity @Table(name="sst_atestados") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AtestadoMedico {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Column(name="data_inicio",nullable=false) private LocalDate dataInicio;
    @Column(name="data_fim",nullable=false) private LocalDate dataFim;
    @Column(name="dias_afastamento") private Integer diasAfastamento;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(name="cid_codigo",columnDefinition="TEXT") private String cidCodigo;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(name="cid_descricao",columnDefinition="TEXT") private String cidDescricao;
    @Column(name="tipo_afastamento",length=40) private String tipoAfastamento;
    @Column(name="medico_nome",length=150) private String medicoNome;
    @Column(length=30) private String crm;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(columnDefinition="TEXT") private String observacoes;
    @Column(name="documento_nome") private String documentoNome;
    @Column(name="documento_url",length=500) private String documentoUrl;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(diasAfastamento==null && dataInicio!=null && dataFim!=null){ diasAfastamento=(int)(dataFim.toEpochDay()-dataInicio.toEpochDay())+1; } }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
