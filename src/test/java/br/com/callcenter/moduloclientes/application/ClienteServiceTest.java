package br.com.callcenter.moduloclientes.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.moduloclientes.api.dto.ClienteRequest;
import br.com.callcenter.moduloclientes.api.dto.ClienteResponse;
import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock private ClienteRepository clienteRepository;
    @Mock private ContratoRepository contratoRepository;
    @InjectMocks private ClienteService service;

    private ClienteRequest request(String cnpj, Cliente.StatusCliente status, String fantasia) {
        return new ClienteRequest(" ACME Ltda ", fantasia, cnpj, "  ", "  1199999 ", "  ", status, " obs ");
    }

    @Test
    void listarContaContratosPorCliente() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Cliente c1 = Cliente.builder().id(id1).razaoSocial("A").cnpj("1").status(Cliente.StatusCliente.ATIVO).build();
        Cliente c2 = Cliente.builder().id(id2).razaoSocial("B").cnpj("2").status(Cliente.StatusCliente.ATIVO).build();
        Contrato k1 = Contrato.builder().id(UUID.randomUUID()).clienteId(id1).build();
        Contrato k2 = Contrato.builder().id(UUID.randomUUID()).clienteId(id1).build();
        when(contratoRepository.findAll()).thenReturn(List.of(k1, k2));
        when(clienteRepository.findAllByOrderByRazaoSocialAsc()).thenReturn(List.of(c1, c2));

        List<ClienteResponse> out = service.listar();

        assertEquals(2, out.size());
        assertEquals(2L, out.get(0).contratos());
        assertEquals(0L, out.get(1).contratos());
    }

    @Test
    void buscarPorId() {
        UUID id = UUID.randomUUID();
        Cliente c = Cliente.builder().id(id).razaoSocial("ACME").cnpj("123").status(Cliente.StatusCliente.ATIVO)
                .createdAt(LocalDate.now()).build();
        when(clienteRepository.findById(id)).thenReturn(Optional.of(c));
        when(contratoRepository.findByClienteIdOrderByDataInicioDesc(id)).thenReturn(List.of(Contrato.builder().build()));

        ClienteResponse r = service.buscarPorId(id);
        assertEquals("ACME", r.razaoSocial());
        assertEquals(1L, r.contratos());

        when(clienteRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(id));
    }

    @Test
    void criarNormalizaCamposEDefineStatusPadrao() {
        when(clienteRepository.existsByCnpj("12345678000190")).thenReturn(false);
        when(clienteRepository.save(any())).thenAnswer(i -> {
            Cliente c = i.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });

        ClienteResponse r = service.criar(request("12.345.678/0001-90", null, "  "));

        assertEquals("ACME Ltda", r.razaoSocial());
        assertEquals("12345678000190", r.cnpj());
        assertNull(r.nomeFantasia());
        assertNull(r.email());
        assertEquals("1199999", r.telefone());
        assertNull(r.contatoResponsavel());
        assertEquals("obs", r.observacoes());
        assertEquals(Cliente.StatusCliente.ATIVO, r.status());
        assertEquals(0L, r.contratos());
    }

    @Test
    void criarCnpjDuplicadoLanca() {
        when(clienteRepository.existsByCnpj("12345678000190")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.criar(request("12.345.678/0001-90", null, null)));
    }

    @Test
    void criarCnpjNulo() {
        when(clienteRepository.existsByCnpj(null)).thenReturn(false);
        when(clienteRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        ClienteResponse r = service.criar(request(null, Cliente.StatusCliente.INATIVO, "  Fantasia  "));
        assertNull(r.cnpj());
        assertEquals(Cliente.StatusCliente.INATIVO, r.status());
        assertEquals("Fantasia", r.nomeFantasia());
    }

    @Test
    void atualizarSucesso() {
        UUID id = UUID.randomUUID();
        Cliente c = Cliente.builder().id(id).razaoSocial("Antiga").cnpj("1").status(Cliente.StatusCliente.ATIVO).build();
        when(clienteRepository.findById(id)).thenReturn(Optional.of(c));
        when(clienteRepository.existsByCnpjAndIdNot("12345678000190", id)).thenReturn(false);
        when(clienteRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(contratoRepository.findByClienteIdOrderByDataInicioDesc(id)).thenReturn(List.of());

        ClienteResponse r = service.atualizar(id, request("12.345.678/0001-90", Cliente.StatusCliente.INATIVO, "Nova"));

        assertEquals("ACME Ltda", r.razaoSocial());
        assertEquals("Nova", r.nomeFantasia());
        assertEquals(Cliente.StatusCliente.INATIVO, r.status());
        assertEquals(0L, r.contratos());
    }

    @Test
    void atualizarCnpjDuplicadoENaoEncontrado() {
        UUID id = UUID.randomUUID();
        Cliente c = Cliente.builder().id(id).razaoSocial("Antiga").cnpj("1").status(Cliente.StatusCliente.ATIVO).build();
        when(clienteRepository.findById(id)).thenReturn(Optional.of(c));
        when(clienteRepository.existsByCnpjAndIdNot("12345678000190", id)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.atualizar(id, request("12.345.678/0001-90", null, null)));

        when(clienteRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.atualizar(id, request("1", null, null)));
    }

    @Test
    void deletar() {
        UUID id = UUID.randomUUID();
        Cliente c = Cliente.builder().id(id).razaoSocial("A").cnpj("1").build();
        when(clienteRepository.findById(id)).thenReturn(Optional.of(c));
        when(contratoRepository.existsByClienteId(id)).thenReturn(false);
        service.deletar(id);
        verify(clienteRepository).delete(c);

        when(contratoRepository.existsByClienteId(id)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.deletar(id));

        when(clienteRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deletar(id));
    }
}
