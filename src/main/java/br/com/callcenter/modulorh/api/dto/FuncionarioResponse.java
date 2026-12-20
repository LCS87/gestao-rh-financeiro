package br.com.callcenter.modulorh.api.dto;

import br.com.callcenter.modulorh.domain.entity.Funcionario;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Resposta da API de funcionarios. Expoe os campos persistidos, os nomes
 * resolvidos de cargo/departamento e aliases usados pelo frontend
 * ({@code cargo}, {@code departamento}, {@code salario}).
 */
@Getter
@Builder(toBuilder = true)
public class FuncionarioResponse {

    private UUID id;
    private String nome;
    private String cpf;
    private String rg;
    private String orgaoEmissor;
    private String dataNascimento;
    private String estadoCivil;
    private String genero;
    private String nacionalidade;
    private String naturalidade;
    private String nomeMae;
    private String nomePai;
    private String deficiencia;

    private String email;
    private String emailPessoal;
    private String emailCorporativo;
    private String telefone;
    private String telefoneCelular;
    private String telefoneFixo;
    private String endereco;
    private String numero;
    private String complemento;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;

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

    private String banco;
    private String agencia;
    private String conta;
    private String tipoConta;
    private String chavePix;

    private LocalDate dataAdmissao;
    private LocalDate dataDemissao;
    private Funcionario.StatusFuncionario status;

    private UUID departamentoId;
    private UUID cargoId;
    private UUID equipeId;
    private UUID escalaId;

    // Nomes resolvidos e aliases de compatibilidade com o formulario.
    private String cargo;
    private String departamento;
    private Double salarioBase;
    private Double salario;

    private String tipoContrato;
    private String horarioTrabalho;
    private String centroCusto;
    private String supervisor;

    private String emergenciaNome;
    private String emergenciaParentesco;
    private String emergenciaTelefone;

    private String tamanhoUniforme;
    private String planoSaude;
    private String restricaoAlimentar;

    private LocalDate createdAt;
    private LocalDate updatedAt;

    public static FuncionarioResponse from(Funcionario f, String cargoNome, String departamentoNome) {
        return FuncionarioResponse.builder()
                .id(f.getId())
                .nome(f.getNome())
                .cpf(f.getCpf())
                .rg(f.getRg())
                .orgaoEmissor(f.getOrgaoEmissor())
                .dataNascimento(f.getDataNascimento() != null ? f.getDataNascimento().toString() : null)
                .estadoCivil(f.getEstadoCivil())
                .genero(f.getGenero())
                .nacionalidade(f.getNacionalidade())
                .naturalidade(f.getNaturalidade())
                .nomeMae(f.getNomeMae())
                .nomePai(f.getNomePai())
                .deficiencia(f.getDeficiencia())
                .email(f.getEmail())
                .emailPessoal(f.getEmailPessoal())
                .emailCorporativo(f.getEmailCorporativo())
                .telefone(f.getTelefone())
                .telefoneCelular(f.getTelefoneCelular())
                .telefoneFixo(f.getTelefoneFixo())
                .endereco(f.getEndereco())
                .numero(f.getNumero())
                .complemento(f.getComplemento())
                .bairro(f.getBairro())
                .cidade(f.getCidade())
                .estado(f.getEstado())
                .cep(f.getCep())
                .pis(f.getPis())
                .ctpsNumero(f.getCtpsNumero())
                .ctpsSerie(f.getCtpsSerie())
                .ctpsUf(f.getCtpsUf())
                .tituloEleitor(f.getTituloEleitor())
                .tituloZona(f.getTituloZona())
                .tituloSecao(f.getTituloSecao())
                .reservista(f.getReservista())
                .cnh(f.getCnh())
                .cnhCategoria(f.getCnhCategoria())
                .escolaridade(f.getEscolaridade())
                .profissao(f.getProfissao())
                .banco(f.getBanco())
                .agencia(f.getAgencia())
                .conta(f.getConta())
                .tipoConta(f.getTipoConta())
                .chavePix(f.getChavePix())
                .dataAdmissao(f.getDataAdmissao())
                .dataDemissao(f.getDataDemissao())
                .status(f.getStatus())
                .departamentoId(f.getDepartamentoId())
                .cargoId(f.getCargoId())
                .equipeId(f.getEquipeId())
                .escalaId(f.getEscalaId())
                .cargo(cargoNome)
                .departamento(departamentoNome)
                .salarioBase(f.getSalarioBase())
                .salario(f.getSalarioBase())
                .tipoContrato(f.getTipoContrato())
                .horarioTrabalho(f.getHorarioTrabalho())
                .centroCusto(f.getCentroCusto())
                .supervisor(f.getSupervisor())
                .emergenciaNome(f.getEmergenciaNome())
                .emergenciaParentesco(f.getEmergenciaParentesco())
                .emergenciaTelefone(f.getEmergenciaTelefone())
                .tamanhoUniforme(f.getTamanhoUniforme())
                .planoSaude(f.getPlanoSaude())
                .restricaoAlimentar(f.getRestricaoAlimentar())
                .createdAt(f.getCreatedAt())
                .updatedAt(f.getUpdatedAt())
                .build();
    }
}
