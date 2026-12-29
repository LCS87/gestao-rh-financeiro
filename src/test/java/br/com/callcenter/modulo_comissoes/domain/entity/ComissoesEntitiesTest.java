package br.com.callcenter.modulo_comissoes.domain.entity;

import br.com.callcenter.modulorh.domain.entity.Funcionario;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ComissoesEntitiesTest {

    @Test
    void regraComissaoPorcentagemValorFixoEFaixa() {
        RegraComissao regra = new RegraComissao("R", TipoComissao.PORCENTAGEM_VENDA);
        regra.preUpdate();
        assertNotNull(regra.getDataAtualizacao());
        regra.setPorcentagem(new BigDecimal("10"));
        assertEquals(new BigDecimal("10.00"), regra.calcularComissao(new BigDecimal("100")));

        regra.setPorcentagem(null);
        regra.setValorFixo(new BigDecimal("7"));
        assertEquals(new BigDecimal("7"), regra.calcularComissao(new BigDecimal("100")));

        regra.setTipoComissao(TipoComissao.VALOR_FIXO);
        regra.setValorFixo(null);
        assertEquals(BigDecimal.ZERO, regra.calcularComissao(new BigDecimal("100")));
        regra.setValorFixo(new BigDecimal("5"));
        assertEquals(new BigDecimal("5"), regra.calcularComissao(new BigDecimal("100")));

        regra.setTipoComissao(TipoComissao.FAIXA_VENDA);
        regra.setValorMinimo(new BigDecimal("50"));
        regra.setValorMaximo(new BigDecimal("200"));
        regra.setValorFixo(new BigDecimal("8"));
        assertEquals(new BigDecimal("8"), regra.calcularComissao(new BigDecimal("100")));
        assertEquals(BigDecimal.ZERO, regra.calcularComissao(new BigDecimal("10")));
        regra.setValorMinimo(null);
        assertEquals(BigDecimal.ZERO, regra.calcularComissao(new BigDecimal("100")));

        regra.setTipoComissao(TipoComissao.BONUS_META);
        assertEquals(BigDecimal.ZERO, regra.calcularComissao(new BigDecimal("100")));
    }

    @Test
    void regraComissaoBonusEAcelerador() {
        RegraComissao regra = new RegraComissao();
        regra.setTipoComissao(TipoComissao.BONUS_META);
        regra.setValorFixo(new BigDecimal("20"));
        assertEquals(BigDecimal.ZERO, regra.simularComissao(new BigDecimal("100"), null));
        assertEquals(BigDecimal.ZERO, regra.simularComissao(new BigDecimal("100"), new BigDecimal("99")));
        assertEquals(new BigDecimal("20"), regra.simularComissao(new BigDecimal("100"), new BigDecimal("100")));

        regra.setMetaMinimaPercentual(new BigDecimal("80"));
        assertEquals(new BigDecimal("20"), regra.simularComissao(new BigDecimal("100"), new BigDecimal("85")));
        regra.setValorFixo(null);
        assertEquals(BigDecimal.ZERO, regra.simularComissao(new BigDecimal("100"), new BigDecimal("85")));

        RegraComissao acelerada = new RegraComissao("A", TipoComissao.PORCENTAGEM_VENDA);
        acelerada.setPorcentagem(new BigDecimal("10"));
        acelerada.setAceleradorPercentual(BigDecimal.ZERO);
        assertEquals(new BigDecimal("10.00"), acelerada.simularComissao(new BigDecimal("100"), new BigDecimal("120")));
        acelerada.setAceleradorPercentual(null);
        assertEquals(new BigDecimal("10.00"), acelerada.simularComissao(new BigDecimal("100"), new BigDecimal("120")));
        acelerada.setAceleradorPercentual(new BigDecimal("20"));
        acelerada.setMetaMinimaPercentual(new BigDecimal("100"));
        assertEquals(new BigDecimal("10.00"), acelerada.simularComissao(new BigDecimal("100"), new BigDecimal("50")));
        assertEquals(new BigDecimal("12.00"), acelerada.simularComissao(new BigDecimal("100"), new BigDecimal("100")));
        acelerada.setMetaMinimaPercentual(null);
        assertEquals(new BigDecimal("12.00"), acelerada.simularComissao(new BigDecimal("100"), new BigDecimal("100")));
        assertEquals(new BigDecimal("10.00"), acelerada.calcularComissao(new BigDecimal("100")));
    }

    @Test
    void metaEMetaFuncionario() {
        Meta meta = new Meta();
        meta.setValorMeta(new BigDecimal("1000"));
        assertFalse(meta.isMetaBatida());
        assertEquals(0, meta.calcularPercentualConclusao().compareTo(BigDecimal.ZERO));
        meta.atualizarValorAlcancado(new BigDecimal("500"));
        assertEquals(StatusMeta.ATIVA, meta.getStatus());
        assertEquals(new BigDecimal("50.00"), meta.calcularPercentualConclusao());
        assertFalse(meta.isMetaBatida());
        meta.preUpdate();
        assertNotNull(meta.getDataAtualizacao());

        meta.setValorAlcancado(new BigDecimal("1000"));
        assertTrue(meta.isMetaBatida());
        meta.atualizarValorAlcancado(new BigDecimal("1200"));
        assertEquals(StatusMeta.CONCLUIDA, meta.getStatus());
        assertNotNull(meta.getDataConclusao());

        MetaFuncionario mf = new MetaFuncionario();
        mf.setValorMetaIndividual(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, mf.calcularPercentualConclusao());
        mf.setValorMetaIndividual(new BigDecimal("100"));
        mf.setValorAlcancadoIndividual(new BigDecimal("25"));
        assertEquals(new BigDecimal("25.00"), mf.calcularPercentualConclusao());
        mf.preUpdate();
        assertNotNull(mf.getDataAtualizacao());
        mf.atualizarValorAlcancado(new BigDecimal("50"));
        assertEquals(new BigDecimal("50.00"), mf.getPercentualConclusao());
        assertEquals("ATIVA", mf.getStatus());
        mf.atualizarValorAlcancado(new BigDecimal("100"));
        assertEquals("CONCLUIDA", mf.getStatus());
        assertNotNull(mf.getDataConclusao());
        assertTrue(mf.isMetaBatida());
    }

    @Test
    void vendaComissaoEComissaoPaga() {
        VendaComissao vc = new VendaComissao();
        assertFalse(vc.isPaga());
        vc.pagarComissao();
        assertTrue(vc.isPaga());
        assertNotNull(vc.getDataPagamento());
        vc.cancelarComissao();
        assertEquals(StatusPagamento.CANCELADO, vc.getStatusPagamento());
        vc.preUpdate();
        assertNotNull(vc.getDataAtualizacao());

        VendaComissao origem = new VendaComissao();
        origem.setFuncionario(new Funcionario());
        origem.setValorComissao(new BigDecimal("30"));
        ComissaoPaga paga = new ComissaoPaga(origem, "2026-01", LocalDate.now());
        assertEquals("PAGO", paga.getStatus());
        assertEquals("2026-01", paga.getMesReferencia());
        assertEquals(origem.getValorComissao(), paga.getValorComissao());
        assertEquals(origem.getFuncionario(), paga.getFuncionario());
    }
}
