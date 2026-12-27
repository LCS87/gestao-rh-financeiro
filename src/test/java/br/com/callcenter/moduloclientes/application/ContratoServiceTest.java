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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContratoServiceTest {

    @Mock private ContratoRepository contratoRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private CampanhaValidator campanhaValidator;
    @InjectMocks private ContratoService service;

    private ContratoRequest req(UUID clienteId, String numero, LocalDate inicio, LocalDate fim, Contrato.StatusContrato status) {
        return new ContratoRequest(clienteId, numero, " desc ", Contrato.ModeloCobranca.POSICAO,
                new BigDecimal("1000.00"), inicio, fim, " sla ", status);
    }

    @Test
    void listar_mapeiaNomeCliente() {
        UUID clienteId = UUID.randomUUID();
        Cliente cliente = new Cliente(); cliente.setId(clienteId); cliente.setRazaoSocial("ACME");
        Contrato c = Contrato.builder().id(UUID.randomUUID()).clienteId(clienteId).numero("C1")
                .modeloCobranca(Contrato.ModeloCobranca.POSICAO).valorMensal(BigDecimal.TEN)
                .dataInicio(LocalDate.now()).status(Contrato.StatusContrato.ATIVO).build();
        when(clienteRepository.findAll()).thenReturn(List.of(cliente));
        when(contratoRepository.findAllByOrderByDataInicioDesc()).thenReturn(List.of(c));

        List<ContratoResponse> out = service.listar();

        assertEquals(1, out.size());
        assertEquals("ACME", out.get(0).clienteNome());
    }

    @Test
    void listarPorCliente_clienteNaoExiste_lanca() {
        UUID id = UUID.randomUUID();
        when(clienteRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.listarPorCliente(id));
    }

    @Test
    void listarPorCliente_sucesso() {
        UUID clienteId = UUID.randomUUID();
        Cliente cliente = new Cliente(); cliente.setId(clienteId); cliente.setRazaoSocial("ACME");
        Contrato c = Contrato.builder().id(UUID.randomUUID()).clienteId(clienteId).numero("C1")
                .modeloCobranca(Contrato.ModeloCobranca.POSICAO).valorMensal(BigDecimal.TEN)
                .dataInicio(LocalDate.now()).status(Contrato.StatusContrato.ATIVO).build();
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
        when(contratoRepository.findByClienteIdOrderByDataInicioDesc(clienteId)).thenReturn(List.of(c));

        List<ContratoResponse> out = service.listarPorCliente(clienteId);
        assertEquals("ACME", out.get(0).clienteNome());
    }

    @Test
    void buscarPorId_clienteRemovido() {
        UUID id = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        Contrato c = Contrato.builder().id(id).clienteId(clienteId).numero("C1")
                .modeloCobranca(Contrato.ModeloCobranca.POSICAO).valorMensal(BigDecimal.TEN)
                .dataInicio(LocalDate.now()).status(Contrato.StatusContrato.ATIVO).build();
        when(contratoRepository.findById(id)).thenReturn(Optional.of(c));
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.empty());

        ContratoResponse r = service.buscarPorId(id);
        assertEquals("Cliente removido", r.clienteNome());
    }

    @Test
    void criar_sucesso_normalizaCampos() {
        UUID clienteId = UUID.randomUUID();
        Cliente cliente = new Cliente(); cliente.setId(clienteId); cliente.setRazaoSocial("ACME");
        ContratoRequest request = req(clienteId, " 123 ", LocalDate.of(2026,1,1), null, null);
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
        when(contratoRepository.existsByNumero("123")).thenReturn(false);
        when(contratoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ContratoResponse r = service.criar(request);

        assertEquals("123", r.numero());
        assertEquals(Contrato.StatusContrato.ATIVO, r.status());
        assertEquals("ACME", r.clienteNome());
    }

    @Test
    void criar_clienteInexistente_lanca() {
        UUID clienteId = UUID.randomUUID();
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.criar(req(clienteId, "1", LocalDate.now(), null, null)));
    }

    @Test
    void criar_numeroDuplicado_lanca() {
        UUID clienteId = UUID.randomUUID();
        Cliente cliente = new Cliente(); cliente.setId(clienteId); cliente.setRazaoSocial("ACME");
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
        when(contratoRepository.existsByNumero("1")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.criar(req(clienteId, "1", LocalDate.now(), null, null)));
    }

    @Test
    void criar_dataFimAntesInicio_lanca() {
        UUID clienteId = UUID.randomUUID();
        Cliente cliente = new Cliente(); cliente.setId(clienteId); cliente.setRazaoSocial("ACME");
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
        when(contratoRepository.existsByNumero("1")).thenReturn(false);
        ContratoRequest request = req(clienteId, "1", LocalDate.of(2026,5,1), LocalDate.of(2026,4,1), null);
        assertThrows(BusinessException.class, () -> service.criar(request));
    }

    @Test
    void atualizar_sucesso() {
        UUID id = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        Cliente cliente = new Cliente(); cliente.setId(clienteId); cliente.setRazaoSocial("ACME");
        Contrato existente = Contrato.builder().id(id).clienteId(clienteId).numero("OLD")
                .modeloCobranca(Contrato.ModeloCobranca.POSICAO).valorMensal(BigDecimal.ONE)
                .dataInicio(LocalDate.of(2026,1,1)).status(Contrato.StatusContrato.ATIVO).build();
        when(contratoRepository.findById(id)).thenReturn(Optional.of(existente));
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
        when(contratoRepository.existsByNumeroAndIdNot("NEW", id)).thenReturn(false);
        when(contratoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ContratoRequest request = new ContratoRequest(clienteId, "NEW", "d", Contrato.ModeloCobranca.HORA, new BigDecimal("2"), LocalDate.of(2026,1,1), LocalDate.of(2026,12,31), "sla", Contrato.StatusContrato.SUSPENSO);
        ContratoResponse r = service.atualizar(id, request);

        assertEquals("NEW", r.numero());
        assertEquals(Contrato.StatusContrato.SUSPENSO, r.status());
    }

    @Test
    void atualizar_naoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        when(contratoRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.atualizar(id, req(UUID.randomUUID(),"1",LocalDate.now(),null,null)));
    }

    @Test
    void deletar_comCampanhaVinculada_lanca() {
        UUID id = UUID.randomUUID();
        Contrato c = Contrato.builder().id(id).clienteId(UUID.randomUUID()).numero("C1")
                .modeloCobranca(Contrato.ModeloCobranca.POSICAO).valorMensal(BigDecimal.TEN)
                .dataInicio(LocalDate.now()).status(Contrato.StatusContrato.ATIVO).build();
        when(contratoRepository.findById(id)).thenReturn(Optional.of(c));
        when(campanhaValidator.existePorContrato(id)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.deletar(id));
        verify(contratoRepository, never()).delete(any());
    }

    @Test
    void deletar_sucesso() {
        UUID id = UUID.randomUUID();
        Contrato c = Contrato.builder().id(id).clienteId(UUID.randomUUID()).numero("C1")
                .modeloCobranca(Contrato.ModeloCobranca.POSICAO).valorMensal(BigDecimal.TEN)
                .dataInicio(LocalDate.now()).status(Contrato.StatusContrato.ATIVO).build();
        when(contratoRepository.findById(id)).thenReturn(Optional.of(c));
        when(campanhaValidator.existePorContrato(id)).thenReturn(false);

        service.deletar(id);
        verify(contratoRepository).delete(c);
    }
}
