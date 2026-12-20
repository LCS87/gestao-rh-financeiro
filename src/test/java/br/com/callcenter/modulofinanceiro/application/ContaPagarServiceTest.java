package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulofinanceiro.domain.entity.ContaPagar;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.ContaPagarRepository;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContaPagarServiceTest {

    @Mock private ContaPagarRepository repo;
    @InjectMocks private ContaPagarService service;

    @Test
    void deveListarEBuscar() {
        UUID id = UUID.randomUUID();
        ContaPagar conta = new ContaPagar();
        when(repo.findAll()).thenReturn(List.of(conta));
        when(repo.findById(id)).thenReturn(Optional.of(conta));
        when(repo.findByStatus(ContaPagar.StatusConta.PENDENTE)).thenReturn(List.of(conta));
        when(repo.findByCategoria(ContaPagar.CategoriaConta.OUTROS)).thenReturn(List.of(conta));

        assertEquals(1, service.listarTodas().size());
        assertSame(conta, service.buscarPorId(id));
        assertEquals(1, service.listarPorStatus(ContaPagar.StatusConta.PENDENTE).size());
        assertEquals(1, service.listarPorCategoria(ContaPagar.CategoriaConta.OUTROS).size());
    }

    @Test
    void deveLancarQuandoNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(id));
    }

    @Test
    void deveListarPorVencimentoEVencidasEAVencer() {
        when(repo.findByVencimentoBetween(any(), any())).thenReturn(List.of(new ContaPagar()));
        when(repo.findVencidas(any())).thenReturn(List.of(new ContaPagar()));
        when(repo.findAVencerNoPeriodo(any(), any())).thenReturn(List.of(new ContaPagar()));

        assertEquals(1, service.listarPorVencimento(LocalDate.now(), LocalDate.now().plusDays(1)).size());
        assertEquals(1, service.listarVencidas().size());
        assertEquals(1, service.listarAVencerNoPeriodo(7).size());
    }

    @Test
    void deveCriar() {
        ContaPagar conta = new ContaPagar();
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        ContaPagar salva = service.criar(conta);

        assertEquals(ContaPagar.StatusConta.PENDENTE, salva.getStatus());
    }

    @Test
    void deveAtualizar() {
        UUID id = UUID.randomUUID();
        ContaPagar existente = new ContaPagar();
        ContaPagar atualizada = new ContaPagar();
        atualizada.setDescricao("Nova");
        atualizada.setFornecedor("F");
        atualizada.setValorTotal(new BigDecimal("100"));
        atualizada.setDataVencimento(LocalDate.now());
        atualizada.setCategoria(ContaPagar.CategoriaConta.OUTROS);
        atualizada.setObservacoes("obs");
        atualizada.setNumeroDocumento("123");
        when(repo.findById(id)).thenReturn(Optional.of(existente));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        ContaPagar result = service.atualizar(id, atualizada);

        assertEquals("Nova", result.getDescricao());
        assertEquals("F", result.getFornecedor());
        assertEquals(new BigDecimal("100"), result.getValorTotal());
    }

    @Test
    void devePagarParcialETotal() {
        UUID id = UUID.randomUUID();
        ContaPagar conta = new ContaPagar();
        conta.setValorTotal(new BigDecimal("100"));
        conta.setValorPago(BigDecimal.ZERO);
        when(repo.findById(id)).thenReturn(Optional.of(conta));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        ContaPagar parcial = service.pagar(id, new BigDecimal("40"));
        assertEquals(ContaPagar.StatusConta.PARCIAL, parcial.getStatus());

        ContaPagar total = service.pagarTotal(id);
        assertEquals(ContaPagar.StatusConta.PAGO, total.getStatus());
    }

    @Test
    void deveCancelarEDeletar() {
        UUID id = UUID.randomUUID();
        ContaPagar conta = new ContaPagar();
        when(repo.findById(id)).thenReturn(Optional.of(conta));

        service.cancelar(id);
        assertEquals(ContaPagar.StatusConta.CANCELADO, conta.getStatus());

        service.deletar(id);
        verify(repo).delete(conta);
    }

    @Test
    void deveCalcularTotalPendenteEContagens() {
        when(repo.sumValorRestante()).thenReturn(500.0);
        when(repo.countVencimentosHoje(any())).thenReturn(2L);
        when(repo.findByFornecedorContainingIgnoreCase("acme")).thenReturn(List.of(new ContaPagar()));

        assertEquals(BigDecimal.valueOf(500.0), service.calcularTotalPendente());
        assertEquals(2L, service.contarVencimentosHoje());
        assertEquals(1, service.buscarPorFornecedor("acme").size());

        when(repo.sumValorRestante()).thenReturn(null);
        assertEquals(BigDecimal.ZERO, service.calcularTotalPendente());
    }
}
