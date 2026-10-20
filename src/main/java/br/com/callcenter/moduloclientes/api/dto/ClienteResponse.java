package br.com.callcenter.moduloclientes.api.dto;

import br.com.callcenter.moduloclientes.domain.entity.Cliente;

import java.time.LocalDate;
import java.util.UUID;

public record ClienteResponse(
        UUID id,
        String razaoSocial,
        String nomeFantasia,
        String cnpj,
        String email,
        String telefone,
        String contatoResponsavel,
        Cliente.StatusCliente status,
        String observacoes,
        long contratos,
        LocalDate createdAt
) {
    public static ClienteResponse from(Cliente cliente, long contratos) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getRazaoSocial(),
                cliente.getNomeFantasia(),
                cliente.getCnpj(),
                cliente.getEmail(),
                cliente.getTelefone(),
                cliente.getContatoResponsavel(),
                cliente.getStatus(),
                cliente.getObservacoes(),
                contratos,
                cliente.getCreatedAt()
        );
    }
}
