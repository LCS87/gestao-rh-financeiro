package br.com.callcenter.modulorelatorios.application;

import br.com.callcenter.modulofinanceiro.domain.entity.ContaPagar;
import br.com.callcenter.modulofinanceiro.domain.entity.ContaReceber;
import br.com.callcenter.modulofinanceiro.domain.entity.FolhaPagamento;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.ContaPagarRepository;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.ContaReceberRepository;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.FolhaPagamentoRepository;
import br.com.callcenter.modulorelatorios.domain.entity.DRE;
import br.com.callcenter.modulorelatorios.domain.entity.FluxoCaixa;
import br.com.callcenter.modulorelatorios.domain.repository.DRERepository;
import br.com.callcenter.modulorelatorios.domain.repository.FluxoCaixaRepository;
import br.com.callcenter.modulorh.domain.entity.Afastamento;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.AfastamentoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelatoriosServiceTest {

    @Mock private ContaPagarRepository contaPagarRepository;
    @Mock private ContaReceberRepository contaReceberRepository;
    @Mock private FolhaPagamentoRepository folhaPagamentoRepository;
    @Mock private DRERepository dreRepository;
    @Mock private FluxoCaixaRepository fluxoCaixaRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private AfastamentoRepository afastamentoRepository;
    @InjectMocks private RelatoriosService service;

    private ContaReceber cr(double valor, String status) {
        ContaReceber c = new ContaReceber();
        c.setValorTotal(BigDecimal.valueOf(valor));
        c.setDescricao("rec");
        try { c.setCategoria(ContaReceber.CategoriaReceita.valueOf("OUTROS")); } catch (Exception ignored) {}
        if (status != null) {
            try { c.setStatus(ContaReceber.StatusConta.valueOf(status)); } catch (Exception ignored) {}
        }
        return c;
    }

    private ContaPagar cp(double valor, String status, String categoria) {
        ContaPagar c = new ContaPagar();
        c.setValorTotal(BigDecimal.valueOf(valor));
        c.setDescricao("pag");
        if (categoria != null) {
            try { c.setCategoria(ContaPagar.CategoriaConta.valueOf(categoria)); } catch (Exception ignored) {}
        }
        if (status != null) {
            try { c.setStatus(ContaPagar.StatusConta.valueOf(status)); } catch (Exception ignored) {}
        }
        return c;
    }

    @Test
    void gerarDREMensal_semExistente_salvaNova() {
        when(contaReceberRepository.findByPeriodo(anyString())).thenReturn(List.of(cr(1000, "PAGO")));
        FolhaPagamento f = new FolhaPagamento(); f.setTotalProventos(new BigDecimal("300"));
        when(folhaPagamentoRepository.findByAnoMes(anyString())).thenReturn(List.of(f));
        ContaPagar adm = cp(100, "PAGO", "ALUGUEL");
        ContaPagar com = cp(50, "PAGO", "OUTROS");
        ContaPagar fin = cp(30, "PAGO", "OUTROS");
        ContaPagar outro = cp(20, "PAGO", "OUTROS");
        when(contaPagarRepository.findByPeriodo(anyString())).thenReturn(List.of(adm, com, fin, outro));
        when(dreRepository.findByPeriodo(anyString())).thenReturn(Optional.empty());
        when(dreRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.gerarDREMensal();

        verify(dreRepository).save(any(DRE.class));
    }

    @Test
    void gerarDREMensal_existente_atualiza() {
        when(contaReceberRepository.findByPeriodo(anyString())).thenReturn(List.of());
        when(folhaPagamentoRepository.findByAnoMes(anyString())).thenReturn(List.of());
        when(contaPagarRepository.findByPeriodo(anyString())).thenReturn(List.of());
        DRE existente = DRE.builder().periodo("x").build();
        existente.setId(UUID.randomUUID());
        when(dreRepository.findByPeriodo(anyString())).thenReturn(Optional.of(existente));
        when(dreRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.gerarDREMensal();

        verify(dreRepository).save(any(DRE.class));
    }

    @Test
    void gerarFluxoCaixaDiario_salvaEntradasESaidasPagas() {
        ContaReceber pago = cr(200, "PAGO");
        ContaReceber aberto = cr(100, "PENDENTE");
        when(contaReceberRepository.findByDataVencimento(any())).thenReturn(List.of(pago, aberto));
        ContaPagar pagoP = cp(150, "PAGO", "OUTROS");
        ContaPagar abertoP = cp(50, "PENDENTE", "OUTROS");
        when(contaPagarRepository.findByDataVencimento(any())).thenReturn(List.of(pagoP, abertoP));
        when(fluxoCaixaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.gerarFluxoCaixaDiario();

        verify(fluxoCaixaRepository, times(2)).save(any(FluxoCaixa.class));
    }

    @Test
    void listarEConsultas() {
        when(dreRepository.findByPeriodoBetweenOrderByPeriodoDesc("2026-01","2026-12")).thenReturn(List.of(new DRE()));
        when(fluxoCaixaRepository.findByPeriodo("2026-12")).thenReturn(List.of(new FluxoCaixa()));
        assertEquals(1, service.listarDRE("2026-01","2026-12").size());
        assertEquals(1, service.listarFluxoCaixa("2026-12").size());
    }

    @Test
    void getSaldoAtual_calcula() {
        when(folhaPagamentoRepository.sumTotalPagoNoMes(anyString())).thenReturn(1000.0);
        when(contaReceberRepository.findByPeriodo(anyString())).thenReturn(List.of(cr(500, "PAGO"), cr(100, "PENDENTE")));
        when(contaPagarRepository.findByPeriodo(anyString())).thenReturn(List.of(cp(200, "PAGO", "OUTROS"), cp(50, "PENDENTE", "OUTROS")));

        Double saldo = service.getSaldoAtual();
        assertEquals(-700.0, saldo);
    }

    @Test
    void getSaldoAtual_semFolha() {
        when(folhaPagamentoRepository.sumTotalPagoNoMes(anyString())).thenReturn(null);
        when(contaReceberRepository.findByPeriodo(anyString())).thenReturn(List.of());
        when(contaPagarRepository.findByPeriodo(anyString())).thenReturn(List.of());
        assertEquals(0.0, service.getSaldoAtual());
    }

    @Test
    void extratoProvisoesFolha_agrega() {
        FolhaPagamento f1 = new FolhaPagamento();
        f1.setFgts(new BigDecimal("100")); f1.setInss(new BigDecimal("200")); f1.setDecimoTerceiro(new BigDecimal("50"));
        f1.setFerias(new BigDecimal("30")); f1.setComissoes(new BigDecimal("20")); f1.setTotalProventos(new BigDecimal("1000"));
        FolhaPagamento f2 = new FolhaPagamento(); // nulls
        when(folhaPagamentoRepository.findByAnoMes("2026-12")).thenReturn(List.of(f1, f2));

        Map<String, Object> r = service.extratoProvisoesFolha("2026-12");

        assertEquals("2026-12", r.get("periodo"));
        assertEquals(2, r.get("quantidadeFolhas"));
        assertEquals(100.0, r.get("provisaoFGTS"));
        assertEquals(200.0, r.get("provisaoINSS"));
        assertEquals(50.0, r.get("provisaoDecimoTerceiro"));
        assertEquals(30.0, r.get("provisaoFerias"));
        assertEquals(20.0, r.get("comissoesAPagar"));
    }

    @Test
    void turnoverAbsenteismoPorDepartamento_calcula() {
        UUID depto = UUID.randomUUID();
        Funcionario ativo = new Funcionario(); ativo.setId(UUID.randomUUID()); ativo.setDepartamentoId(depto);
        ativo.setDataAdmissao(LocalDate.of(2025,1,1));
        Funcionario desligado = new Funcionario(); desligado.setId(UUID.randomUUID()); desligado.setDepartamentoId(depto);
        desligado.setDataAdmissao(LocalDate.of(2025,1,1)); desligado.setDataDemissao(LocalDate.of(2026,12,10));
        Funcionario semDepto = new Funcionario(); semDepto.setId(UUID.randomUUID()); semDepto.setDepartamentoId(null);
        when(funcionarioRepository.findAll()).thenReturn(List.of(ativo, desligado, semDepto));

        Afastamento a = new Afastamento();
        a.setFuncionarioId(ativo.getId());
        a.setDataInicio(LocalDate.of(2026,12,5));
        a.setDataFim(LocalDate.of(2026,12,6));
        when(afastamentoRepository.findAll()).thenReturn(List.of(a));

        List<Map<String, Object>> r = service.turnoverAbsenteismoPorDepartamento("2026-12");

        assertEquals(1, r.size());
        Map<String, Object> d = r.get(0);
        assertEquals(depto, d.get("departamentoId"));
        assertEquals(2, d.get("totalFuncionarios"));
        assertEquals(1L, d.get("desligadosNoPeriodo"));
    }
}
