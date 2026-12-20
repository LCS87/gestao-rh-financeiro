package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.application.CampanhaValidator;
import br.com.callcenter.core.application.ParametroSistemaService;
import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.modulorh.api.dto.HistoricoVendasDto;
import br.com.callcenter.modulorh.api.dto.RankingVendedorDto;
import br.com.callcenter.modulorh.api.dto.ResumoVendasDto;
import br.com.callcenter.modulorh.api.dto.VendaDto;
import br.com.callcenter.modulorh.domain.entity.Departamento;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.domain.entity.Venda;
import br.com.callcenter.modulorh.infrastructure.repository.DepartamentoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import br.com.callcenter.modulorh.infrastructure.repository.VendaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendaServiceTest {

    @Mock private VendaRepository vendaRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private DepartamentoRepository departamentoRepository;
    @Mock private ParametroSistemaService parametroService;
    @Mock private CampanhaValidator campanhaValidator;

    @InjectMocks private VendaService service;

    @Test
    void deveRegistrarVenda() {
        UUID funcId = UUID.randomUUID();
        UUID campanhaId = UUID.randomUUID();
        Funcionario f = new Funcionario();
        f.setId(funcId);
        f.setNome("Joao");

        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(f));
        when(campanhaValidator.existe(campanhaId)).thenReturn(true);
        when(campanhaValidator.estaAtiva(campanhaId)).thenReturn(true);
        when(vendaRepository.save(any(Venda.class))).thenAnswer(i -> {
            Venda v = i.getArgument(0);
            v.setId(UUID.randomUUID());
            return v;
        });

        VendaDto dto = service.registrarVenda(funcId, new BigDecimal("100"), campanhaId);

        assertEquals(funcId, dto.getVendedorId());
        assertEquals(new BigDecimal("100"), dto.getValor());
        assertEquals(campanhaId, dto.getCampanhaId());
    }

    @Test
    void deveValidarCampanhaAoRegistrar() {
        UUID funcId = UUID.randomUUID();
        UUID campanhaId = UUID.randomUUID();
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        when(campanhaValidator.existe(campanhaId)).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.registrarVenda(funcId, BigDecimal.TEN, campanhaId));

        when(campanhaValidator.existe(campanhaId)).thenReturn(true);
        when(campanhaValidator.estaAtiva(campanhaId)).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.registrarVenda(funcId, BigDecimal.TEN, campanhaId));
    }

    @Test
    void deveListarResumoERanking() {
        when(vendaRepository.sumValorByPeriodo(any(), any())).thenReturn(10.0);

        ResumoVendasDto resumo = service.getResumoVendas();
        assertEquals(new BigDecimal("10.0"), resumo.getTotalDiario());

        Departamento dep = Departamento.builder().id(UUID.randomUUID()).nome("Comercial").build();
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        f.setNome("Ana");
        when(departamentoRepository.findByNome("Comercial")).thenReturn(Optional.of(dep));
        when(funcionarioRepository.findByDepartamentoId(dep.getId())).thenReturn(List.of(f));
        when(vendaRepository.sumValorByVendedorIdAndPeriodo(any(), any(), any())).thenReturn(5.0);
        when(parametroService.getValorParametro("META_VENDAS_DIARIA", "1400.00")).thenReturn("1400.00");

        List<RankingVendedorDto> ranking = service.getRankingDiario();
        assertEquals(1, ranking.size());
        assertEquals("Ana", ranking.get(0).getVendedorNome());
    }

    @Test
    void deveGerarHistorico() {
        when(parametroService.getValorParametro("globalGoal", "150000.00")).thenReturn("150000.00");
        List<Object[]> histGlobal = new java.util.ArrayList<>(); histGlobal.add(new Object[]{LocalDate.now().toString(), "100.00"}); when(vendaRepository.findHistoricoGlobal(any())).thenReturn(histGlobal);

        List<HistoricoVendasDto> global = service.getHistoricoGlobal(2);
        assertEquals(2, global.size());
        assertTrue(global.stream().anyMatch(h -> h.getVendas().compareTo(BigDecimal.ZERO) > 0));

        when(parametroService.getValorParametro("META_VENDAS_DIARIA", "1400.00")).thenReturn("1400.00");
        List<Object[]> histPessoal = new java.util.ArrayList<>(); histPessoal.add(new Object[]{LocalDate.now().minusDays(1).toString(), "50.00"}); when(vendaRepository.findHistoricoByVendedor(any(), any())).thenReturn(histPessoal);
        List<HistoricoVendasDto> pessoal = service.getHistoricoPessoal(UUID.randomUUID(), 2);
        assertEquals(2, pessoal.size());
    }

    @Test
    void deveListarVendas() {
        Funcionario f = new Funcionario();
        f.setId(UUID.randomUUID());
        f.setNome("Joao");
        Venda v = Venda.builder().id(UUID.randomUUID()).vendedor(f).valor(new BigDecimal("10")).dataVenda(LocalDateTime.now()).build();
        when(vendaRepository.findAll()).thenReturn(List.of(v));

        List<VendaDto> lista = service.listarVendas();
        assertEquals(1, lista.size());
        assertEquals("Joao", lista.get(0).getVendedorNome());
    }
}
