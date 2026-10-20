package br.com.callcenter.moduloclientes.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.moduloclientes.api.dto.ClienteRequest;
import br.com.callcenter.moduloclientes.api.dto.ClienteResponse;
import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ContratoRepository contratoRepository;

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        Map<UUID, Long> contratosPorCliente = contratoRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        contrato -> contrato.getClienteId(),
                        Collectors.counting()
                ));

        return clienteRepository.findAllByOrderByRazaoSocialAsc().stream()
                .map(cliente -> ClienteResponse.from(
                        cliente,
                        contratosPorCliente.getOrDefault(cliente.getId(), 0L)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(UUID id) {
        Cliente cliente = buscarEntidade(id);
        long contratos = contratoRepository.findByClienteIdOrderByDataInicioDesc(id).size();
        return ClienteResponse.from(cliente, contratos);
    }

    public ClienteResponse criar(ClienteRequest request) {
        String cnpj = normalizarCnpj(request.cnpj());
        if (clienteRepository.existsByCnpj(cnpj)) {
            throw new BusinessException("Já existe um cliente cadastrado com este CNPJ.");
        }

        Cliente cliente = Cliente.builder()
                .razaoSocial(request.razaoSocial().trim())
                .nomeFantasia(limpar(request.nomeFantasia()))
                .cnpj(cnpj)
                .email(limpar(request.email()))
                .telefone(limpar(request.telefone()))
                .contatoResponsavel(limpar(request.contatoResponsavel()))
                .status(request.status() != null ? request.status() : Cliente.StatusCliente.ATIVO)
                .observacoes(limpar(request.observacoes()))
                .build();

        return ClienteResponse.from(clienteRepository.save(cliente), 0L);
    }

    public ClienteResponse atualizar(UUID id, ClienteRequest request) {
        Cliente cliente = buscarEntidade(id);
        String cnpj = normalizarCnpj(request.cnpj());

        if (clienteRepository.existsByCnpjAndIdNot(cnpj, id)) {
            throw new BusinessException("Já existe outro cliente cadastrado com este CNPJ.");
        }

        cliente.setRazaoSocial(request.razaoSocial().trim());
        cliente.setNomeFantasia(limpar(request.nomeFantasia()));
        cliente.setCnpj(cnpj);
        cliente.setEmail(limpar(request.email()));
        cliente.setTelefone(limpar(request.telefone()));
        cliente.setContatoResponsavel(limpar(request.contatoResponsavel()));
        cliente.setObservacoes(limpar(request.observacoes()));
        if (request.status() != null) {
            cliente.setStatus(request.status());
        }

        Cliente salvo = clienteRepository.save(cliente);
        long contratos = contratoRepository.findByClienteIdOrderByDataInicioDesc(id).size();
        return ClienteResponse.from(salvo, contratos);
    }

    public void deletar(UUID id) {
        Cliente cliente = buscarEntidade(id);
        if (contratoRepository.existsByClienteId(id)) {
            throw new BusinessException(
                    "Cliente possui contratos vinculados. Encerre ou remova os contratos antes de excluí-lo."
            );
        }
        clienteRepository.delete(cliente);
    }

    private Cliente buscarEntidade(UUID id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado."));
    }

    private String normalizarCnpj(String cnpj) {
        return cnpj == null ? null : cnpj.replaceAll("\\D", "");
    }

    private String limpar(String valor) {
        if (valor == null) {
            return null;
        }
        String trimmed = valor.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
