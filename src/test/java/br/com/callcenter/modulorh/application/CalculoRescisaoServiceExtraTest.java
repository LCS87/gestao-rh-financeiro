package br.com.callcenter.modulorh.application;

import br.com.callcenter.modulorh.domain.entity.Demissao;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CalculoRescisaoServiceExtraTest {

    private CalculoRescisaoService service;
    private Funcionario funcionario;
    private Demissao demissao;

    @BeforeEach
    void setUp() {
        service = new CalculoRescisaoService();
        funcionario = new Funcionario();
        funcionario.setNome("Operador");
        funcionario.setSalarioBase(3000.0);
        funcionario.setDataAdmissao(LocalDate.of(2024, 1, 1));
        demissao = new Demissao();
        demissao.setDataDemissao(LocalDate.of(2024, 7, 15));
        demissao.setTipoDemissao(Demissao.TipoDemissao.SEM_JUSTA_CAUSA);
        demissao.setAvisoPrevioIndenizado(false);
    }

    @Test
    void salarioBaseNulo_lanca() {
        funcionario.setSalarioBase(null);
        assertThrows(IllegalArgumentException.class, () -> service.calcularRescisao(demissao, funcionario));
    }

    @Test
    void salarioBaseZero_lanca() {
        funcionario.setSalarioBase(0.0);
        assertThrows(IllegalArgumentException.class, () -> service.calcularRescisao(demissao, funcionario));
    }

    @Test
    void dataAdmissaoNula_lanca() {
        funcionario.setDataAdmissao(null);
        assertThrows(IllegalArgumentException.class, () -> service.calcularRescisao(demissao, funcionario));
    }

    @Test
    void avisoPrevioIndenizado_adicionaAviso() {
        demissao.setAvisoPrevioIndenizado(true);
        service.calcularRescisao(demissao, funcionario);
        assertEquals(new BigDecimal("3000.00"), demissao.getAvisoPrevioIndenizadoValor());
        assertTrue(demissao.getValorTotalRescisao().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void justaCausa_semMultaFgts_eSemAviso() {
        demissao.setTipoDemissao(Demissao.TipoDemissao.COM_JUSTA_CAUSA);
        demissao.setAvisoPrevioIndenizado(false);
        service.calcularRescisao(demissao, funcionario);
        assertEquals(BigDecimal.ZERO, demissao.getMultaFgts());
        assertEquals(BigDecimal.ZERO, demissao.getAvisoPrevioIndenizadoValor());
    }

    @Test
    void justaCausa_comAvisoIndenizado_aindaCalculaAvisoMasSemMulta() {
        demissao.setTipoDemissao(Demissao.TipoDemissao.COM_JUSTA_CAUSA);
        demissao.setAvisoPrevioIndenizado(true);
        service.calcularRescisao(demissao, funcionario);
        assertEquals(BigDecimal.ZERO, demissao.getMultaFgts());
        assertEquals(new BigDecimal("3000.00"), demissao.getAvisoPrevioIndenizadoValor());
    }

    @Test
    void maisDeDozeMeses_geraFeriasVencidas() {
        funcionario.setDataAdmissao(LocalDate.of(2022, 1, 1));
        demissao.setDataDemissao(LocalDate.of(2024, 7, 15));
        service.calcularRescisao(demissao, funcionario);
        assertNotNull(demissao.getFeriasVencidas());
        assertTrue(demissao.getFeriasVencidas().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(BigDecimal.ZERO, demissao.getFeriasProporcionais());
    }

    @Test
    void zeroMesesTrabalhados_naoLanca() {
        funcionario.setDataAdmissao(LocalDate.of(2024, 7, 1));
        demissao.setDataDemissao(LocalDate.of(2024, 7, 10));
        service.calcularRescisao(demissao, funcionario);
        assertNotNull(demissao.getValorTotalRescisao());
        assertEquals(0, demissao.getDecimoTerceiroProporcional().compareTo(BigDecimal.ZERO));
    }
}
