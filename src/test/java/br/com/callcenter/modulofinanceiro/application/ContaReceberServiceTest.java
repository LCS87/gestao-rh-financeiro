package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.modulofinanceiro.domain.entity.ContaReceber;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.ContaReceberRepository;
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
class ContaReceberServiceTest {

    @Mock private ContaReceberRepository repo;
    @InjectMocks private ContaReceberService service;

    @Test
    void deveListarEBuscar() {
        UUID id = UUID.randomUUID();
        ContaReceber conta = new ContaReceber();
        when(repo.findAll()).thenReturn(List.of(conta));
        when(repo.findById(id)).thenReturn(Optional.of(conta));
        when(repo.findByStatus(ContaReceber.StatusConta.PENDENTE)).thenReturn(List.of(conta));
        when(repo.findByCategoria(ContaReceber.CategoriaReceita.OUTROS)).thenReturn(List.of(conta));

        assertEquals(1, service.listarTodas().size());
        assertSame(conta, service.buscarPorId(id));
        assertEquals(1, service.listarPorStatus(ContaReceber.StatusConta.PENDENTE).size());
        assertEquals(1, service.listarPorCategoria(ContaReceber.CategoriaReceita.OUTROS).size());
    }

    @Test
    void deveListarPorVencimentoVencidasEAVencer() {
        when(repo.findByVencimentoBetween(any(), any())).thenReturn(List.of(new ContaReceber()));
        when(repo.findVencidas(any())).thenReturn(List.of(new ContaReceber()));
        when(repo.findAVencerNoPeriodo(any(), any())).thenReturn(List.of(new ContaReceber()));
        when(repo.findByClienteContainingIgnoreCase("cli")).thenReturn(List.of(new ContaReceber()));

        assertEquals(1, service.listarPorVencimento(LocalDate.now(), LocalDate.now().plusDays(1)).size());
        assertEquals(1, service.listarVencidas().size());
        assertEquals(1, service.listarAVencerNoPeriodo(5).size());
        assertEquals(1, service.buscarPorCliente("cli").size());
    }

    @Test
    void deveCalcularTotalEContar() {
        when(repo.sumValorRestante()).thenReturn(250.0);
        when(repo.countVencimentosHoje(any())).thenReturn(3L);
        assertEquals(250.0, service.calcularTotalPendente());
        assertEquals(3L, service.contarVencimentosHoje());
        when(repo.sumValorRestante()).thenReturn(null);
        assertEquals(0.0, service.calcularTotalPendente());
    }

    @Test
    void deveCriar() {
        ContaReceber conta = new ContaReceber();
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        ContaReceber salva = service.criar(conta);
        assertEquals(ContaReceber.StatusConta.PENDENTE, salva.getStatus());
        assertEquals(BigDecimal.ZERO, salva.getValorRecebido());
    }

    @Test
    void deveAtualizar() {
        UUID id = UUID.randomUUID();
        ContaReceber existente = new ContaReceber();
        ContaReceber atualizada = new ContaReceber();
        atualizada.setDescricao("desc");
        atualizada.setCliente("cli");
        atualizada.setValorTotal(new BigDecimal("100"));
        atualizada.setDataVencimento(LocalDate.now());
        atualizada.setCategoria(ContaReceber.CategoriaReceita.OUTROS);
        atualizada.setObservacoes("obs");
        atualizada.setNumeroDocumento("1");
        when(repo.findById(id)).thenReturn(Optional.of(existente));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        ContaReceber r = service.atualizar(id, atualizada);
        assertEquals("desc", r.getDescricao());
        assertEquals("cli", r.getCliente());
    }

    @Test
    void deveReceberParcialETotal() {
        UUID id = UUID.randomUUID();
        ContaReceber conta = new ContaReceber();
        conta.setValorTotal(new BigDecimal("100"));
        conta.setValorRecebido(BigDecimal.ZERO);
        conta.setStatus(ContaReceber.StatusConta.PENDENTE);
        when(repo.findById(id)).thenReturn(Optional.of(conta));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        ContaReceber parcial = service.receber(id, new BigDecimal("30"));
        assertEquals(new BigDecimal("30"), parcial.getValorRecebido());

        ContaReceber total = service.receberTotal(id);
        assertEquals(new BigDecimal("100"), total.getValorRecebido());
    }

    @Test
    void deveValidarRecebimento() {
        UUID id = UUID.randomUUID();
        ContaReceber conta = new ContaReceber();
        conta.setValorTotal(new BigDecimal("100"));
        conta.setValorRecebido(BigDecimal.ZERO);
        conta.setStatus(ContaReceber.StatusConta.PENDENTE);
        when(repo.findById(id)).thenReturn(Optional.of(conta));

        assertThrows(RuntimeException.class, () -> service.receber(id, BigDecimal.ZERO));
        assertThrows(RuntimeException.class, () -> service.receber(id, new BigDecimal("200")));

        conta.setStatus(ContaReceber.StatusConta.PAGO);
        assertThrows(RuntimeException.class, () -> service.receber(id, BigDecimal.TEN));
        assertThrows(RuntimeException.class, () -> service.receberTotal(id));
    }

    @Test
    void deveCancelarEDeletar() {
        UUID id = UUID.randomUUID();
        ContaReceber conta = new ContaReceber();
        when(repo.findById(id)).thenReturn(Optional.of(conta));

        service.cancelar(id);
        assertEquals(ContaReceber.StatusConta.CANCELADO, conta.getStatus());

        service.deletar(id);
        verify(repo).deleteById(id);
    }
}
