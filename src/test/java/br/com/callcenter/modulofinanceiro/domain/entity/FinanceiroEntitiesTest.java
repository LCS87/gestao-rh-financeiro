package br.com.callcenter.modulofinanceiro.domain.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FinanceiroEntitiesTest {

    @Test
    void folhaPagamentoRecalculaTotais() {
        FolhaPagamento vazia = new FolhaPagamento();
        vazia.recalcularTotais();
        assertEquals(BigDecimal.ZERO, vazia.getTotalProventos());
        assertEquals(BigDecimal.ZERO, vazia.getTotalDescontos());
        assertEquals(BigDecimal.ZERO, vazia.getSalarioLiquido());

        FolhaPagamento folha = new FolhaPagamento();
        folha.setSalarioBase(new BigDecimal("1000"));
        folha.setHorasExtras(new BigDecimal("100"));
        folha.setAdicionalNoturno(new BigDecimal("50"));
        folha.setComissoes(new BigDecimal("200"));
        folha.setBonus(new BigDecimal("100"));
        folha.setFerias(new BigDecimal("300"));
        folha.setDecimoTerceiro(new BigDecimal("400"));
        folha.setOutrosProventos(new BigDecimal("50"));
        folha.setInss(new BigDecimal("100"));
        folha.setIrrf(new BigDecimal("50"));
        folha.setFgts(new BigDecimal("80"));
        folha.setValeTransporte(new BigDecimal("20"));
        folha.setValeRefeicao(new BigDecimal("30"));
        folha.setPlanoSaude(new BigDecimal("40"));
        folha.setOutrosDescontos(new BigDecimal("10"));
        folha.onCreate();
        assertEquals(new BigDecimal("2200"), folha.getTotalProventos());
        assertEquals(new BigDecimal("330"), folha.getTotalDescontos());
        assertEquals(new BigDecimal("1870"), folha.getSalarioLiquido());
        folha.onUpdate();
        assertNotNull(folha.getUpdatedAt());
    }

    @Test
    void contaPagarRegras() {
        LocalDate hoje = LocalDate.now();
        ContaPagar conta = new ContaPagar();
        conta.setValorTotal(new BigDecimal("100"));
        conta.setDataVencimento(hoje.minusDays(1));
        conta.onCreate();
        assertEquals(BigDecimal.ZERO, conta.getValorPago());
        assertNotNull(conta.getCreatedAt());
        assertEquals(new BigDecimal("100"), conta.getValorRestante());
        assertTrue(conta.isVencida());

        conta.setStatus(ContaPagar.StatusConta.PAGO);
        assertFalse(conta.isVencida());

        conta.setValorPago(null);
        conta.setStatus(ContaPagar.StatusConta.PENDENTE);
        conta.setDataVencimento(hoje.plusDays(2));
        assertFalse(conta.isVencida());
        conta.onUpdate();
        assertEquals(BigDecimal.ZERO, conta.getValorPago());
        assertEquals(ContaPagar.StatusConta.PENDENTE, conta.getStatus());

        conta.setValorPago(new BigDecimal("50"));
        conta.onUpdate();
        assertEquals(ContaPagar.StatusConta.PARCIAL, conta.getStatus());
        assertEquals(new BigDecimal("50"), conta.getValorRestante());

        conta.setValorPago(new BigDecimal("100"));
        conta.onUpdate();
        assertEquals(ContaPagar.StatusConta.PAGO, conta.getStatus());
    }

    @Test
    void contaReceberRegras() {
        LocalDate hoje = LocalDate.now();
        ContaReceber conta = new ContaReceber();
        conta.setValorTotal(new BigDecimal("200"));
        conta.setDataVencimento(hoje.minusDays(1));
        conta.onCreate();
        assertEquals(BigDecimal.ZERO, conta.getValorRecebido());
        assertNotNull(conta.getCreatedAt());
        assertEquals(new BigDecimal("200"), conta.getValorRestante());
        assertTrue(conta.isVencida());

        conta.setStatus(ContaReceber.StatusConta.PAGO);
        assertFalse(conta.isVencida());

        conta.setValorRecebido(null);
        conta.setStatus(ContaReceber.StatusConta.PENDENTE);
        conta.setDataVencimento(hoje.plusDays(2));
        assertFalse(conta.isVencida());
        conta.onUpdate();
        assertEquals(BigDecimal.ZERO, conta.getValorRecebido());

        conta.setValorRecebido(new BigDecimal("50"));
        conta.onUpdate();
        assertEquals(ContaReceber.StatusConta.PARCIAL, conta.getStatus());
        assertEquals(new BigDecimal("150"), conta.getValorRestante());

        conta.setValorRecebido(new BigDecimal("200"));
        conta.onUpdate();
        assertEquals(ContaReceber.StatusConta.PAGO, conta.getStatus());
    }

    @Test
    void parametroFolhaEFilhos() {
        LocalDate hoje = LocalDate.now();
        ParametroFolha parametro = new ParametroFolha(TipoParametroFolha.INSS, hoje, hoje.plusYears(1));
        assertEquals(TipoParametroFolha.INSS, parametro.getTipo());
        assertEquals(hoje, parametro.getVigenciaInicio());
        assertEquals(hoje.plusYears(1), parametro.getVigenciaFim());
        assertNotNull(parametro.getFaixas());
        assertNotNull(parametro.getValores());

        ParametroFolhaFaixa faixa = parametro.adicionarFaixa(BigDecimal.ZERO, new BigDecimal("1000"),
                new BigDecimal("0.075"), null);
        assertEquals(BigDecimal.ZERO, faixa.getDeducao());
        assertEquals(1, parametro.getFaixas().size());
        ParametroFolhaFaixa faixa2 = parametro.adicionarFaixa(new BigDecimal("1000"), null,
                new BigDecimal("0.09"), new BigDecimal("10"));
        assertEquals(new BigDecimal("10"), faixa2.getDeducao());

        ParametroFolhaValor valor = parametro.adicionarValor("TETO", new BigDecimal("5000"));
        assertEquals("TETO", valor.getNome());
        assertEquals(1, parametro.getValores().size());
    }
}
