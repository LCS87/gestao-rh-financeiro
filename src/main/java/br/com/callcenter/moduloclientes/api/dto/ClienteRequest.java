package br.com.callcenter.moduloclientes.api.dto;

import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "Razão social é obrigatória")
        @Size(max = 200, message = "Razão social deve ter no máximo 200 caracteres")
        String razaoSocial,

        @Size(max = 200, message = "Nome fantasia deve ter no máximo 200 caracteres")
        String nomeFantasia,

        @NotBlank(message = "CNPJ é obrigatório")
        @Size(max = 18, message = "CNPJ deve ter no máximo 18 caracteres")
        String cnpj,

        @Email(message = "E-mail inválido")
        @Size(max = 200, message = "E-mail deve ter no máximo 200 caracteres")
        String email,

        @Size(max = 30, message = "Telefone deve ter no máximo 30 caracteres")
        String telefone,

        @Size(max = 150, message = "Contato responsável deve ter no máximo 150 caracteres")
        String contatoResponsavel,

        Cliente.StatusCliente status,

        @Size(max = 1000, message = "Observações devem ter no máximo 1000 caracteres")
        String observacoes
) {
}
