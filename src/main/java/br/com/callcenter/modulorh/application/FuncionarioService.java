package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.core.lgpd.LgpdCryptoService;
import br.com.callcenter.modulorh.api.dto.FuncionarioDto;
import br.com.callcenter.modulorh.api.dto.FuncionarioResponse;
import br.com.callcenter.modulorh.domain.entity.Cargo;
import br.com.callcenter.modulorh.domain.entity.Departamento;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.CargoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.DepartamentoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final DepartamentoRepository departamentoRepository;
    private final CargoRepository cargoRepository;
    private final LgpdCryptoService lgpdCryptoService;
    private final LgpdAcessoService lgpdAcessoService;

    public FuncionarioService(FuncionarioRepository funcionarioRepository,
                              DepartamentoRepository departamentoRepository,
                              CargoRepository cargoRepository,
                              LgpdCryptoService lgpdCryptoService,
                              LgpdAcessoService lgpdAcessoService) {
        this.funcionarioRepository = funcionarioRepository;
        this.departamentoRepository = departamentoRepository;
        this.cargoRepository = cargoRepository;
        this.lgpdCryptoService = lgpdCryptoService;
        this.lgpdAcessoService = lgpdAcessoService;
    }

    public List<FuncionarioResponse> listarTodos() {
        Map<UUID, String> departamentos = departamentoRepository.findAll().stream()
                .collect(Collectors.toMap(Departamento::getId, Departamento::getNome));
        Map<UUID, String> cargos = cargoRepository.findAll().stream()
                .collect(Collectors.toMap(Cargo::getId, Cargo::getNome));

        return funcionarioRepository.findAll().stream()
                .map(f -> FuncionarioResponse.from(
                        f,
                        f.getCargoId() != null ? cargos.get(f.getCargoId()) : null,
                        f.getDepartamentoId() != null ? departamentos.get(f.getDepartamentoId()) : null))
                .toList();
    }

    @Cacheable(value = "funcionarios", key = "#id")
    public FuncionarioResponse buscarPorId(UUID id) {
        return toResponse(buscarEntidade(id));
    }

    @CacheEvict(value = "funcionarios", allEntries = true)
    public FuncionarioResponse criar(FuncionarioDto dto) {
        String cpf = normalizarCpf(dto.getCpf());
        String cpfHash = lgpdCryptoService.hashCpf(cpf);
        funcionarioRepository.findByCpfHash(cpfHash).ifPresent(f -> {
            throw new BusinessException("Já existe funcionário cadastrado com este CPF");
        });

        Funcionario funcionario = new Funcionario();
        aplicarDados(funcionario, dto, cpf);
        return toResponse(funcionarioRepository.save(funcionario));
    }

    @CacheEvict(value = "funcionarios", allEntries = true)
    public FuncionarioResponse atualizar(UUID id, FuncionarioDto dto) {
        Funcionario existente = buscarEntidade(id);
        String cpf = normalizarCpf(dto.getCpf());
        String cpfHash = lgpdCryptoService.hashCpf(cpf);

        if (!cpfHash.equals(existente.getCpfHash())) {
            funcionarioRepository.findByCpfHash(cpfHash).ifPresent(f -> {
                throw new BusinessException("Já existe funcionário cadastrado com este CPF");
            });
        }

        aplicarDados(existente, dto, cpf);
        return toResponse(funcionarioRepository.save(existente));
    }

    @CacheEvict(value = "funcionarios", allEntries = true)
    public void deletar(UUID id) {
        funcionarioRepository.delete(buscarEntidade(id));
    }

    private Funcionario buscarEntidade(UUID id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado"));
    }

    private FuncionarioResponse toResponse(Funcionario funcionario) {
        String cargoNome = funcionario.getCargoId() != null
                ? cargoRepository.findById(funcionario.getCargoId()).map(Cargo::getNome).orElse(null)
                : null;
        String departamentoNome = funcionario.getDepartamentoId() != null
                ? departamentoRepository.findById(funcionario.getDepartamentoId())
                        .map(Departamento::getNome).orElse(null)
                : null;
        return lgpdAcessoService.mascararSeNecessario(
                FuncionarioResponse.from(funcionario, cargoNome, departamentoNome));
    }

    private void aplicarDados(Funcionario funcionario, FuncionarioDto dto, String cpfNormalizado) {
        funcionario.setNome(dto.getNome().trim());
        funcionario.setCpf(cpfNormalizado);
        funcionario.setCpfHash(lgpdCryptoService.hashCpf(cpfNormalizado));

        Double salarioBase = dto.getSalarioBase() != null ? dto.getSalarioBase() : dto.getSalario();
        funcionario.setSalarioBase(salarioBase);

        funcionario.setEmail(primeiroTexto(dto.getEmail(), dto.getEmailCorporativo(), dto.getEmailPessoal()));
        funcionario.setTelefone(primeiroTexto(dto.getTelefone(), dto.getTelefoneCelular(), dto.getTelefoneFixo()));
        funcionario.setEmailPessoal(textoOuNull(dto.getEmailPessoal()));
        funcionario.setEmailCorporativo(textoOuNull(dto.getEmailCorporativo()));
        funcionario.setTelefoneCelular(textoOuNull(dto.getTelefoneCelular()));
        funcionario.setTelefoneFixo(textoOuNull(dto.getTelefoneFixo()));

        funcionario.setDataNascimento(dto.getDataNascimento());
        funcionario.setDataAdmissao(dto.getDataAdmissao());
        funcionario.setDataDemissao(dto.getDataDemissao());
        funcionario.setStatus(dto.getStatus() != null
                ? dto.getStatus()
                : (funcionario.getStatus() != null
                        ? funcionario.getStatus()
                        : Funcionario.StatusFuncionario.ATIVO));

        funcionario.setDepartamentoId(resolverDepartamentoId(dto));
        funcionario.setCargoId(resolverCargoId(dto, salarioBase));
        funcionario.setEquipeId(dto.getEquipeId());
        funcionario.setEscalaId(dto.getEscalaId());

        // Dados pessoais
        funcionario.setRg(textoOuNull(dto.getRg()));
        funcionario.setOrgaoEmissor(textoOuNull(dto.getOrgaoEmissor()));
        funcionario.setEstadoCivil(textoOuNull(dto.getEstadoCivil()));
        funcionario.setGenero(textoOuNull(dto.getGenero()));
        funcionario.setNacionalidade(textoOuNull(dto.getNacionalidade()));
        funcionario.setNaturalidade(textoOuNull(dto.getNaturalidade()));
        funcionario.setNomeMae(textoOuNull(dto.getNomeMae()));
        funcionario.setNomePai(textoOuNull(dto.getNomePai()));
        funcionario.setDeficiencia(textoOuNull(dto.getDeficiencia()));

        // Contato
        funcionario.setEndereco(textoOuNull(dto.getEndereco()));
        funcionario.setNumero(textoOuNull(dto.getNumero()));
        funcionario.setComplemento(textoOuNull(dto.getComplemento()));
        funcionario.setBairro(textoOuNull(dto.getBairro()));
        funcionario.setCidade(textoOuNull(dto.getCidade()));
        funcionario.setEstado(textoOuNull(dto.getEstado()));
        funcionario.setCep(textoOuNull(dto.getCep()));

        // Documentos e dados trabalhistas
        funcionario.setPis(textoOuNull(dto.getPis()));
        funcionario.setCtpsNumero(textoOuNull(dto.getCtpsNumero()));
        funcionario.setCtpsSerie(textoOuNull(dto.getCtpsSerie()));
        funcionario.setCtpsUf(textoOuNull(dto.getCtpsUf()));
        funcionario.setTituloEleitor(textoOuNull(dto.getTituloEleitor()));
        funcionario.setTituloZona(textoOuNull(dto.getTituloZona()));
        funcionario.setTituloSecao(textoOuNull(dto.getTituloSecao()));
        funcionario.setReservista(textoOuNull(dto.getReservista()));
        funcionario.setCnh(textoOuNull(dto.getCnh()));
        funcionario.setCnhCategoria(textoOuNull(dto.getCnhCategoria()));
        funcionario.setEscolaridade(textoOuNull(dto.getEscolaridade()));
        funcionario.setProfissao(textoOuNull(dto.getProfissao()));

        // Dados bancarios
        funcionario.setBanco(textoOuNull(dto.getBanco()));
        funcionario.setAgencia(textoOuNull(dto.getAgencia()));
        funcionario.setConta(textoOuNull(dto.getConta()));
        funcionario.setTipoConta(textoOuNull(dto.getTipoConta()));
        funcionario.setChavePix(textoOuNull(dto.getChavePix()));

        // Contrato
        funcionario.setTipoContrato(textoOuNull(dto.getTipoContrato()));
        funcionario.setHorarioTrabalho(textoOuNull(dto.getHorarioTrabalho()));
        funcionario.setCentroCusto(textoOuNull(dto.getCentroCusto()));
        funcionario.setSupervisor(textoOuNull(dto.getSupervisor()));

        // Emergencia
        funcionario.setEmergenciaNome(textoOuNull(dto.getEmergenciaNome()));
        funcionario.setEmergenciaParentesco(textoOuNull(dto.getEmergenciaParentesco()));
        funcionario.setEmergenciaTelefone(textoOuNull(dto.getEmergenciaTelefone()));

        // Beneficios
        funcionario.setTamanhoUniforme(textoOuNull(dto.getTamanhoUniforme()));
        funcionario.setPlanoSaude(textoOuNull(dto.getPlanoSaude()));
        funcionario.setRestricaoAlimentar(textoOuNull(dto.getRestricaoAlimentar()));
    }

    private UUID resolverDepartamentoId(FuncionarioDto dto) {
        String nome = textoOuNull(dto.getDepartamento());
        if (nome == null) {
            return dto.getDepartamentoId();
        }
        return departamentoRepository.findByNome(nome)
                .map(Departamento::getId)
                .orElseGet(() -> {
                    Departamento departamento = Departamento.builder()
                            .nome(nome)
                            .descricao("Criado pelo cadastro de funcionário")
                            .build();
                    return departamentoRepository.save(departamento).getId();
                });
    }

    private UUID resolverCargoId(FuncionarioDto dto, Double salarioBase) {
        String nome = textoOuNull(dto.getCargo());
        if (nome == null) {
            return dto.getCargoId();
        }
        return cargoRepository.findByNome(nome)
                .map(Cargo::getId)
                .orElseGet(() -> {
                    Cargo cargo = Cargo.builder()
                            .nome(nome)
                            .descricao("Criado pelo cadastro de funcionário")
                            .salarioBase(salarioBase)
                            .build();
                    return cargoRepository.save(cargo).getId();
                });
    }

    private String normalizarCpf(String cpf) {
        String digitos = cpf == null ? "" : cpf.replaceAll("\\D", "");
        if (digitos.length() != 11) {
            throw new BusinessException("CPF deve conter 11 dígitos");
        }
        return digitos;
    }

    private String textoOuNull(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado;
    }

    private String primeiroTexto(String... valores) {
        for (String valor : valores) {
            String normalizado = textoOuNull(valor);
            if (normalizado != null) {
                return normalizado;
            }
        }
        return null;
    }
}
