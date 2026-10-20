package br.com.callcenter.moduloclientes.application;

import br.com.callcenter.core.application.CampanhaValidator;
import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.moduloclientes.api.dto.ContratoRequest;
import br.com.callcenter.moduloclientes.api.dto.ContratoResponse;
import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratoService {

    private final ContratoRepository contratoRepository;
    private final ClienteRepository clienteRepository;
    private final CampanhaValidator campanhaValidator;

    @Transactional(readOnly = true)
    public List<ContratoResponse> listar() {
        Map<UUID, String> nomesClientes = nomesDosClientes();
        return contratoRepository.findAllByOrderByDataInicioDesc().stream()
                .map(contrato -> ContratoResponse.from(
                        contrato,
                        nomesClientes.getOrDefault(contrato.getClienteId(), "Cliente removido")
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContratoResponse> listarPorCliente(UUID clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado."));

        return contratoRepository.findByClienteIdOrderByDataInicioDesc(clienteId).stream()
                .map(contrato -> ContratoResponse.from(contrato, cliente.getRazaoSocial()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ContratoResponse buscarPorId(UUID id) {
        Contrato contrato = buscarEntidade(id);
        String clienteNome = clienteRepository.findById(contrato.getClienteId())
                .map(Cliente::getRazaoSocial)
                .orElse("Cliente removido");
        return ContratoResponse.from(contrato, clienteNome);
    }

    public ContratoResponse criar(ContratoRequest request) {
        validar(request, null);
        Contrato contrato = Contrato.builder()
                .clienteId(request.clienteId())
                .numero(request.numero().trim())
                .descricao(limpar(request.descricao()))
                .modeloCobranca(request.modeloCobranca() != null
                        ? request.modeloCobranca()
                        : Contrato.ModeloCobranca.POSICAO)
                .valorMensal(request.valorMensal() != null ? request.valorMensal() : BigDecimal.ZERO)
                .dataInicio(request.dataInicio())
                .dataFim(request.dataFim())
                .sla(limpar(request.sla()))
                .status(request.status() != null ? request.status() : Contrato.StatusContrato.ATIVO)
                .build();

        Contrato salvo = contratoRepository.save(contrato);
        return ContratoResponse.from(salvo, nomeCliente(salvo.getClienteId()));
    }

    public ContratoResponse atualizar(UUID id, ContratoRequest request) {
        Contrato contrato = buscarEntidade(id);
        validar(request, id);

        contrato.setClienteId(request.clienteId());
        contrato.setNumero(request.numero().trim());
        contrato.setDescricao(limpar(request.descricao()));
        contrato.setModeloCobranca(request.modeloCobranca() != null
                ? request.modeloCobranca()
                : Contrato.ModeloCobranca.POSICAO);
        contrato.setValorMensal(request.valorMensal() != null ? request.valorMensal() : BigDecimal.ZERO);
        contrato.setDataInicio(request.dataInicio());
        contrato.setDataFim(request.dataFim());
        contrato.setSla(limpar(request.sla()));
        if (request.status() != null) {
            contrato.setStatus(request.status());
        }

        Contrato salvo = contratoRepository.save(contrato);
        return ContratoResponse.from(salvo, nomeCliente(salvo.getClienteId()));
    }

    public void deletar(UUID id) {
        Contrato contrato = buscarEntidade(id);
        if (campanhaValidator.existePorContrato(id)) {
            throw new BusinessException(
                    "Contrato possui campanhas vinculadas. Exclua ou transfira as campanhas antes de removê-lo."
            );
        }
        contratoRepository.delete(contrato);
    }

    private void validar(ContratoRequest request, UUID idAtual) {
        clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new BusinessException("Cliente informado não existe."));

        boolean numeroDuplicado = idAtual == null
                ? contratoRepository.existsByNumero(request.numero().trim())
                : contratoRepository.existsByNumeroAndIdNot(request.numero().trim(), idAtual);
        if (numeroDuplicado) {
            throw new BusinessException("Já existe um contrato com este número.");
        }

        if (request.dataFim() != null && request.dataFim().isBefore(request.dataInicio())) {
            throw new BusinessException("A data de fim não pode ser anterior à data de início.");
        }
    }

    private Contrato buscarEntidade(UUID id) {
        return contratoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrato não encontrado."));
    }

    private Map<UUID, String> nomesDosClientes() {
        return clienteRepository.findAll().stream()
                .collect(Collectors.toMap(Cliente::getId, Cliente::getRazaoSocial));
    }

    private String nomeCliente(UUID clienteId) {
        return clienteRepository.findById(clienteId)
                .map(Cliente::getRazaoSocial)
                .orElse("Cliente removido");
    }

    private String limpar(String valor) {
        if (valor == null) {
            return null;
        }
        String trimmed = valor.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
