package br.com.callcenter.modulooperacao.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;
import br.com.callcenter.modulooperacao.api.dto.CampanhaRequest;
import br.com.callcenter.modulooperacao.api.dto.CampanhaResponse;
import br.com.callcenter.modulooperacao.api.dto.EquipeCampanhaRequest;
import br.com.callcenter.modulooperacao.api.dto.EquipeCampanhaResponse;
import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import br.com.callcenter.modulooperacao.domain.entity.EquipeCampanha;
import br.com.callcenter.modulooperacao.domain.repository.CampanhaRepository;
import br.com.callcenter.modulooperacao.domain.repository.EquipeCampanhaRepository;
import br.com.callcenter.modulorh.domain.entity.Equipe;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.EquipeRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CampanhaService {

    private final CampanhaRepository campanhaRepository;
    private final EquipeCampanhaRepository equipeCampanhaRepository;
    private final ContratoRepository contratoRepository;
    private final ClienteRepository clienteRepository;
    private final EquipeRepository equipeRepository;
    private final FuncionarioRepository funcionarioRepository;

    @Transactional(readOnly = true)
    public List<CampanhaResponse> listar() {
        return montarRespostas(campanhaRepository.findAllByOrderByNomeAsc());
    }

    @Transactional(readOnly = true)
    public List<CampanhaResponse> listarPorContrato(UUID contratoId) {
        if (!contratoRepository.existsById(contratoId)) {
            throw new ResourceNotFoundException("Contrato não encontrado.");
        }
        return montarRespostas(campanhaRepository.findByContratoIdOrderByNomeAsc(contratoId));
    }

    @Transactional(readOnly = true)
    public CampanhaResponse buscarPorId(UUID id) {
        Campanha campanha = buscarEntidade(id);
        return montarRespostas(List.of(campanha)).get(0);
    }

    public CampanhaResponse criar(CampanhaRequest request) {
        validar(request);
        Campanha campanha = Campanha.builder()
                .contratoId(request.contratoId())
                .nome(request.nome().trim())
                .descricao(limpar(request.descricao()))
                .status(request.status() != null ? request.status() : Campanha.StatusCampanha.PLANEJADA)
                .dataInicio(request.dataInicio())
                .dataFim(request.dataFim())
                .metaVendasMensal(request.metaVendasMensal())
                .build();

        return montarRespostas(List.of(campanhaRepository.save(campanha))).get(0);
    }

    public CampanhaResponse atualizar(UUID id, CampanhaRequest request) {
        Campanha campanha = buscarEntidade(id);
        validar(request);

        campanha.setContratoId(request.contratoId());
        campanha.setNome(request.nome().trim());
        campanha.setDescricao(limpar(request.descricao()));
        campanha.setDataInicio(request.dataInicio());
        campanha.setDataFim(request.dataFim());
        campanha.setMetaVendasMensal(request.metaVendasMensal());
        if (request.status() != null) {
            campanha.setStatus(request.status());
        }

        return montarRespostas(List.of(campanhaRepository.save(campanha))).get(0);
    }

    public void deletar(UUID id) {
        Campanha campanha = buscarEntidade(id);
        equipeCampanhaRepository.deleteByCampanhaId(id);
        campanhaRepository.delete(campanha);
    }

    @Transactional(readOnly = true)
    public List<EquipeCampanhaResponse> listarEquipes(UUID campanhaId) {
        Campanha campanha = buscarEntidade(campanhaId);
        List<EquipeCampanha> alocacoes = equipeCampanhaRepository.findByCampanhaId(campanhaId);

        Map<UUID, Equipe> equipes = equipeRepository.findAllById(
                alocacoes.stream().map(EquipeCampanha::getEquipeId).toList()
        ).stream().collect(Collectors.toMap(Equipe::getId, Function.identity()));

        Map<UUID, String> supervisores = nomesDosSupervisores(equipes.values());
        return alocacoes.stream()
                .map(alocacao -> paraResposta(alocacao, campanha, equipes.get(alocacao.getEquipeId()), supervisores))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipeCampanhaResponse> listarCampanhasPorEquipe(UUID equipeId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada."));
        List<EquipeCampanha> alocacoes = equipeCampanhaRepository.findByEquipeId(equipeId);

        Map<UUID, Campanha> campanhas = campanhaRepository.findAllById(
                alocacoes.stream().map(EquipeCampanha::getCampanhaId).toList()
        ).stream().collect(Collectors.toMap(Campanha::getId, Function.identity()));

        Map<UUID, String> supervisores = nomesDosSupervisores(List.of(equipe));
        return alocacoes.stream()
                .map(alocacao -> paraResposta(
                        alocacao,
                        campanhas.get(alocacao.getCampanhaId()),
                        equipe,
                        supervisores
                ))
                .toList();
    }

    public EquipeCampanhaResponse alocarEquipe(EquipeCampanhaRequest request) {
        Campanha campanha = buscarEntidade(request.campanhaId());
        Equipe equipe = equipeRepository.findById(request.equipeId())
                .orElseThrow(() -> new BusinessException("Equipe informada não existe."));

        if (equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(request.campanhaId(), request.equipeId())) {
            throw new BusinessException("Esta equipe já está alocada na campanha.");
        }
        if (request.dataFim() != null && request.dataFim().isBefore(request.dataInicio())) {
            throw new BusinessException("A data de fim da alocação não pode ser anterior à data de início.");
        }

        EquipeCampanha alocacao = EquipeCampanha.builder()
                .campanhaId(request.campanhaId())
                .equipeId(request.equipeId())
                .dataInicio(request.dataInicio())
                .dataFim(request.dataFim())
                .build();

        EquipeCampanha salva = equipeCampanhaRepository.save(alocacao);
        return paraResposta(salva, campanha, equipe, nomesDosSupervisores(List.of(equipe)));
    }

    public void desalocarEquipe(UUID campanhaId, UUID equipeId) {
        if (!equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(campanhaId, equipeId)) {
            throw new ResourceNotFoundException("Alocação não encontrada.");
        }
        equipeCampanhaRepository.deleteByCampanhaIdAndEquipeId(campanhaId, equipeId);
    }

    private List<CampanhaResponse> montarRespostas(List<Campanha> campanhas) {
        if (campanhas.isEmpty()) {
            return List.of();
        }

        Map<UUID, Contrato> contratos = contratoRepository.findAllById(
                campanhas.stream().map(Campanha::getContratoId).toList()
        ).stream().collect(Collectors.toMap(Contrato::getId, Function.identity()));

        Map<UUID, String> clientes = clienteRepository.findAllById(
                contratos.values().stream().map(Contrato::getClienteId).toList()
        ).stream().collect(Collectors.toMap(Cliente::getId, Cliente::getRazaoSocial));

        return campanhas.stream()
                .map(campanha -> {
                    Contrato contrato = contratos.get(campanha.getContratoId());
                    String clienteNome = contrato == null ? "Cliente removido"
                            : clientes.getOrDefault(contrato.getClienteId(), "Cliente removido");
                    long equipes = equipeCampanhaRepository.countByCampanhaId(campanha.getId());

                    return new CampanhaResponse(
                            campanha.getId(),
                            campanha.getContratoId(),
                            contrato != null ? contrato.getNumero() : "Contrato removido",
                            contrato != null ? contrato.getClienteId() : null,
                            clienteNome,
                            campanha.getNome(),
                            campanha.getDescricao(),
                            campanha.getStatus(),
                            campanha.getDataInicio(),
                            campanha.getDataFim(),
                            campanha.getMetaVendasMensal(),
                            equipes
                    );
                })
                .toList();
    }

    private EquipeCampanhaResponse paraResposta(
            EquipeCampanha alocacao,
            Campanha campanha,
            Equipe equipe,
            Map<UUID, String> supervisores
    ) {
        UUID supervisorId = equipe != null ? equipe.getSupervisorId() : null;
        return new EquipeCampanhaResponse(
                alocacao.getId(),
                alocacao.getCampanhaId(),
                campanha != null ? campanha.getNome() : "Campanha removida",
                alocacao.getEquipeId(),
                equipe != null ? equipe.getNome() : "Equipe removida",
                supervisorId,
                supervisorId != null ? supervisores.get(supervisorId) : null,
                alocacao.getDataInicio(),
                alocacao.getDataFim()
        );
    }

    private Map<UUID, String> nomesDosSupervisores(Iterable<Equipe> equipes) {
        List<UUID> ids = new java.util.ArrayList<>();
        for (Equipe equipe : equipes) {
            if (equipe.getSupervisorId() != null) {
                ids.add(equipe.getSupervisorId());
            }
        }
        return funcionarioRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Funcionario::getId, Funcionario::getNome));
    }

    private void validar(CampanhaRequest request) {
        if (!contratoRepository.existsById(request.contratoId())) {
            throw new BusinessException("Contrato informado não existe.");
        }
        if (request.dataFim() != null && request.dataInicio() != null
                && request.dataFim().isBefore(request.dataInicio())) {
            throw new BusinessException("A data de fim não pode ser anterior à data de início.");
        }
    }

    private Campanha buscarEntidade(UUID id) {
        return campanhaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campanha não encontrada."));
    }

    private String limpar(String valor) {
        if (valor == null) {
            return null;
        }
        String trimmed = valor.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
