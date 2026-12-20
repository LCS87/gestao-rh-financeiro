package br.com.callcenter.modulorh.api.dto;

import br.com.callcenter.modulorh.domain.entity.Funcionario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Payload de cadastro/atualizacao de funcionario. Aceita tanto os nomes
 * classicos da API (salarioBase, cargoId, departamentoId, email, telefone)
 * quanto os campos enviados pelo formulario do frontend (salario, cargo,
 * departamento, emailPessoal/emailCorporativo, telefoneCelular etc.).
 */
@Data
public class FuncionarioDto {

    private UUID id;

    @NotBlank
    private String nome;

    @NotBlank
    private String cpf;

    private String email;
    private String telefone;

    @NotNull
    private LocalDate dataNascimento;

    private LocalDate dataAdmissao;
    private LocalDate dataDemissao;
    private Funcionario.StatusFuncionario status;

    private UUID departamentoId;
    private UUID cargoId;
    private UUID equipeId;
    private UUID escalaId;

    // Aliases usados pelo formulario do frontend.
    private String departamento;
    private String cargo;

    @PositiveOrZero
    private Double salarioBase;

    @PositiveOrZero
    private Double salario;

    // --- Dados pessoais ---
    private String rg;
    private String orgaoEmissor;
    private String estadoCivil;
    private String genero;
    private String nacionalidade;
    private String naturalidade;
    private String nomeMae;
    private String nomePai;
    private String deficiencia;

    // --- Contato ---
    private String endereco;
    private String numero;
    private String complemento;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;
    private String telefoneCelular;
    private String telefoneFixo;
    private String emailPessoal;
    private String emailCorporativo;

    // --- Documentos e dados trabalhistas ---
    private String pis;
    private String ctpsNumero;
    private String ctpsSerie;
    private String ctpsUf;
    private String tituloEleitor;
    private String tituloZona;
    private String tituloSecao;
    private String reservista;
    private String cnh;
    private String cnhCategoria;
    private String escolaridade;
    private String profissao;

    // --- Dados bancarios ---
    private String banco;
    private String agencia;
    private String conta;
    private String tipoConta;
    private String chavePix;

    // --- Contrato ---
    private String tipoContrato;
    private String horarioTrabalho;
    private String centroCusto;
    private String supervisor;

    // --- Contato de emergencia ---
    private String emergenciaNome;
    private String emergenciaParentesco;
    private String emergenciaTelefone;

    // --- Beneficios ---
    private String tamanhoUniforme;
    private String planoSaude;
    private String restricaoAlimentar;
}
