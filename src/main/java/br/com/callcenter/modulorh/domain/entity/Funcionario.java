package br.com.callcenter.modulorh.domain.entity;

import br.com.callcenter.core.lgpd.LgpdStringCryptoConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "funcionarios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Funcionario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String cpf;

    /** Blind index HMAC-SHA256 do CPF para busca/unicidade sem texto claro. */
    @Column(name = "cpf_hash", unique = true, length = 64)
    private String cpfHash;

    @Column
    private String email;

    private String telefone;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(name = "data_admissao")
    private LocalDate dataAdmissao;

    @Column(name = "data_demissao")
    private LocalDate dataDemissao;

    @Enumerated(EnumType.STRING)
    private StatusFuncionario status;

    @Column(name = "departamento_id")
    private UUID departamentoId;

    @Column(name = "cargo_id")
    private UUID cargoId;

    @Column(name = "equipe_id")
    private UUID equipeId;

    @Column(name = "escala_id")
    private UUID escalaId;

    @Column(name = "salario_base")
    private Double salarioBase;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "anonimizado_em")
    private LocalDate anonimizadoEm;

    @Column(name = "updated_at")
    private LocalDate updatedAt;

    // --- Dados pessoais ---
    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String rg;

    @Column(name = "orgao_emissor", length = 20)
    private String orgaoEmissor;

    @Column(name = "estado_civil", length = 30)
    private String estadoCivil;

    @Column(length = 30)
    private String genero;

    @Column(length = 60)
    private String nacionalidade;

    @Column(length = 100)
    private String naturalidade;

    @Column(name = "nome_mae")
    private String nomeMae;

    @Column(name = "nome_pai")
    private String nomePai;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String deficiencia;

    // --- Contato ---
    @Column(length = 255)
    private String endereco;

    @Column(length = 20)
    private String numero;

    @Column(length = 100)
    private String complemento;

    @Column(length = 100)
    private String bairro;

    @Column(length = 100)
    private String cidade;

    @Column(length = 2)
    private String estado;

    @Column(length = 10)
    private String cep;

    @Column(name = "telefone_celular", length = 20)
    private String telefoneCelular;

    @Column(name = "telefone_fixo", length = 20)
    private String telefoneFixo;

    @Column(name = "email_pessoal")
    private String emailPessoal;

    @Column(name = "email_corporativo")
    private String emailCorporativo;

    // --- Documentos e dados trabalhistas ---
    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String pis;

    @Column(name = "ctps_numero", length = 20)
    private String ctpsNumero;

    @Column(name = "ctps_serie", length = 20)
    private String ctpsSerie;

    @Column(name = "ctps_uf", length = 2)
    private String ctpsUf;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(name = "titulo_eleitor", columnDefinition = "TEXT")
    private String tituloEleitor;

    @Column(name = "titulo_zona", length = 10)
    private String tituloZona;

    @Column(name = "titulo_secao", length = 10)
    private String tituloSecao;

    @Column(length = 30)
    private String reservista;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String cnh;

    @Column(name = "cnh_categoria", length = 5)
    private String cnhCategoria;

    @Column(length = 40)
    private String escolaridade;

    @Column(length = 100)
    private String profissao;

    // --- Dados bancarios ---
    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String banco;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String agencia;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(columnDefinition = "TEXT")
    private String conta;

    @Column(name = "tipo_conta", length = 30)
    private String tipoConta;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(name = "chave_pix", columnDefinition = "TEXT")
    private String chavePix;

    // --- Contrato ---
    @Column(name = "tipo_contrato", length = 30)
    private String tipoContrato;

    @Column(name = "horario_trabalho", length = 100)
    private String horarioTrabalho;

    @Column(name = "centro_custo", length = 100)
    private String centroCusto;

    private String supervisor;

    // --- Contato de emergencia ---
    @Column(name = "emergencia_nome")
    private String emergenciaNome;

    @Column(name = "emergencia_parentesco", length = 50)
    private String emergenciaParentesco;

    @Column(name = "emergencia_telefone", length = 20)
    private String emergenciaTelefone;

    // --- Beneficios ---
    @Column(name = "tamanho_uniforme", length = 10)
    private String tamanhoUniforme;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(name = "plano_saude", columnDefinition = "TEXT")
    private String planoSaude;

    @Convert(converter = LgpdStringCryptoConverter.class)
    @Column(name = "restricao_alimentar", columnDefinition = "TEXT")
    private String restricaoAlimentar;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }

    public enum StatusFuncionario {
        ATIVO, INATIVO, AFASTADO, FERIAS
    }
}
