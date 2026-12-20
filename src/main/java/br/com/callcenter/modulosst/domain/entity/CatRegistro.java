package br.com.callcenter.modulosst.domain.entity;
import br.com.callcenter.core.lgpd.LgpdStringCryptoConverter;
import jakarta.persistence.*; import lombok.*; import java.time.*; import java.util.UUID;
@Entity @Table(name="sst_cat") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CatRegistro {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="funcionario_id",nullable=false) private UUID funcionarioId;
    @Column(name="data_acidente",nullable=false) private LocalDateTime dataAcidente;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=40) private TipoCat tipo;
    @Column(name="houve_afastamento",nullable=false) private Boolean houveAfastamento;
    @Column(name="local_acidente") private String localAcidente;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(columnDefinition="TEXT") private String descricao;
    @Column(name="parte_corpo_atingida",length=150) private String parteCorpoAtingida;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(name="cid_codigo",columnDefinition="TEXT") private String cidCodigo;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(name="cid_descricao",columnDefinition="TEXT") private String cidDescricao;
    @Column(name="numero_cat",length=60) private String numeroCat;
    @Convert(converter=LgpdStringCryptoConverter.class) @Column(columnDefinition="TEXT") private String observacoes;
    @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ var now=LocalDateTime.now(); createdAt=now; updatedAt=now; if(houveAfastamento==null) houveAfastamento=false; }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
