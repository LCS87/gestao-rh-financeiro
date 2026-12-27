package br.com.callcenter.modulorelatorios.api;

import br.com.callcenter.modulo_comissoes.api.dto.ApuracaoComissaoResponse;
import br.com.callcenter.modulo_comissoes.application.ComissaoService;
import br.com.callcenter.modulorelatorios.application.RelatorioPdfService;
import br.com.callcenter.modulorelatorios.application.RelatoriosService;
import br.com.callcenter.modulorelatorios.domain.entity.DRE;
import br.com.callcenter.modulorelatorios.domain.entity.FluxoCaixa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RelatoriosControllerTest {

    @Mock private RelatoriosService relatoriosService;
    @Mock private ComissaoService comissaoService;
    @Mock private RelatorioPdfService relatorioPdfService;
    @InjectMocks private RelatoriosController controller;

    @Test
    void listarDRE_e_ultima() {
        DRE dre = DRE.builder().periodo("2026-12").receitaVendas(100.0).build();
        when(relatoriosService.listarDRE("2026-01","2026-12")).thenReturn(List.of(dre));
        assertEquals(1, controller.listarDRE("2026-01","2026-12").getBody().size());

        when(relatoriosService.listarDRE("2024-01","2026-12")).thenReturn(List.of(dre));
        assertEquals(200, controller.ultimaDRE().getStatusCode().value());

        when(relatoriosService.listarDRE("2024-01","2026-12")).thenReturn(List.of());
        assertEquals(404, controller.ultimaDRE().getStatusCode().value());
    }

    @Test
    void fluxoCaixa_listar_hoje_resumo() {
        FluxoCaixa ent = new FluxoCaixa(); ent.setTipo("ENTRADA"); ent.setValor(100.0);
        FluxoCaixa sai = new FluxoCaixa(); sai.setTipo("SAIDA"); sai.setValor(40.0);
        when(relatoriosService.listarFluxoCaixa("2026-12")).thenReturn(List.of(ent, sai));

        assertEquals(2, controller.listarFluxoCaixa("2026-12").getBody().size());
        assertNotNull(controller.fluxoCaixaDoDia().getBody());

        var resumo = controller.resumoFluxoCaixa("2026-12").getBody();
        assertNotNull(resumo);
        assertEquals(100.0, resumo.getTotalEntradas());
        assertEquals(40.0, resumo.getTotalSaidas());
        assertEquals(60.0, resumo.getSaldo());
    }

    @Test
    void exportarComissoesCsv() {
        ApuracaoComissaoResponse.ApuracaoPorFuncionario f = ApuracaoComissaoResponse.ApuracaoPorFuncionario.builder()
                .funcionarioId(UUID.randomUUID()).nomeFuncionario("Ana").departamentoId(UUID.randomUUID())
                .quantidadeVendas(2L).totalVendas(new BigDecimal("100")).totalComissoes(new BigDecimal("10")).build();
        ApuracaoComissaoResponse ap = ApuracaoComissaoResponse.builder().mesReferencia("2026-12").funcionarios(List.of(f)).build();
        when(comissaoService.apurarComissoesMes("2026-12")).thenReturn(ap);

        ResponseEntity<String> r = controller.exportarComissoesCsv("2026-12");
        assertEquals(200, r.getStatusCode().value());
        assertTrue(r.getBody().contains("Ana"));
    }

    @Test
    void provisoes_turnover_dre_saldo() {
        Map<String,Object> prov = Map.of("periodo","2026-12","quantidadeFolhas",1,"provisaoFGTS",1,"provisaoINSS",1,"provisaoDecimoTerceiro",1,"provisaoFerias",1,"comissoesAPagar",1,"encargosEstimados",1,"totalProvisionado",1);
        when(relatoriosService.extratoProvisoesFolha("2026-12")).thenReturn(prov);
        assertEquals(200, controller.extratoProvisoesFolha("2026-12").getStatusCode().value());
        assertTrue(controller.exportarProvisoesCsv("2026-12").getBody().contains("Provis"));

        when(relatoriosService.turnoverAbsenteismoPorDepartamento("2026-12")).thenReturn(List.of(Map.of("departamentoId",UUID.randomUUID(),"totalFuncionarios",1,"desligadosNoPeriodo",0,"turnoverPercent",0,"diasAfastamento",0,"absenteismoPercent",0)));
        assertEquals(1, controller.turnoverAbsenteismo("2026-12").getBody().size());
        assertTrue(controller.exportarTurnoverCsv("2026-12").getBody().contains("DepartamentoId"));

        DRE dre = DRE.builder().periodo("2026-12").receitaVendas(1.0).build();
        when(relatoriosService.listarDRE("2026-01","2026-12")).thenReturn(List.of(dre));
        assertTrue(controller.exportarDRECsv("2026-01","2026-12").getBody().contains("2026-12"));

        when(relatoriosService.getSaldoAtual()).thenReturn(123.0);
        assertEquals(123.0, controller.saldoAtual().getBody());
    }

    @Test
    void exportarDreCsv_comNulosEResumoVazio() {
        DRE dre = DRE.builder().periodo("2026-12").build(); // campos nulos
        when(relatoriosService.listarDRE("2026-01","2026-12")).thenReturn(List.of(dre));
        String csv = controller.exportarDRECsv("2026-01","2026-12").getBody();
        assertTrue(csv.contains("2026-12"));

        when(relatoriosService.listarFluxoCaixa("2026-11")).thenReturn(List.of());
        var resumo = controller.resumoFluxoCaixa("2026-11").getBody();
        assertEquals(0.0, resumo.getSaldo());
    }

    @Test
    void exportarPdfs() throws Exception {
        when(relatorioPdfService.gerarRelatorio(anyString(), anyString(), anyList())).thenReturn(new byte[]{37,80,68,70});

        ApuracaoComissaoResponse.ApuracaoPorFuncionario f = ApuracaoComissaoResponse.ApuracaoPorFuncionario.builder()
                .funcionarioId(UUID.randomUUID()).nomeFuncionario("Ana").departamentoId(UUID.randomUUID())
                .quantidadeVendas(2L).totalVendas(new BigDecimal("100")).totalComissoes(new BigDecimal("10")).build();
        ApuracaoComissaoResponse ap = ApuracaoComissaoResponse.builder().mesReferencia("2026-12").funcionarios(List.of(f)).build();
        when(comissaoService.apurarComissoesMes("2026-12")).thenReturn(ap);
        assertEquals(200, controller.exportarComissoesPdf("2026-12").getStatusCode().value());

        Map<String,Object> prov = Map.of("periodo","2026-12","quantidadeFolhas",1,"provisaoFGTS",1,"provisaoINSS",1,"provisaoDecimoTerceiro",1,"provisaoFerias",1,"comissoesAPagar",1,"encargosEstimados",1,"totalProvisionado",1);
        when(relatoriosService.extratoProvisoesFolha("2026-12")).thenReturn(prov);
        assertEquals(200, controller.exportarProvisoesPdf("2026-12").getStatusCode().value());

        when(relatoriosService.turnoverAbsenteismoPorDepartamento("2026-12")).thenReturn(List.of(Map.of("departamentoId",UUID.randomUUID(),"totalFuncionarios",1,"desligadosNoPeriodo",0,"turnoverPercent",0,"diasAfastamento",0,"absenteismoPercent",0)));
        assertEquals(200, controller.exportarTurnoverPdf("2026-12").getStatusCode().value());

        DRE dre = DRE.builder().periodo("2026-12").receitaVendas(1.0).outrasReceitas(0.0).receitaTotal(1.0).custoVendas(0.0).lucroBruto(1.0)
                .despesasAdministrativas(0.0).despesasComerciais(0.0).despesasFinanceiras(0.0).outrasDespesas(0.0).despesasTotal(0.0)
                .lucroOperacional(1.0).resultadoFinanceiro(0.0).lucroAntesImposto(1.0).impostos(0.0).lucroLiquido(1.0).build();
        when(relatoriosService.listarDRE("2026-01","2026-12")).thenReturn(List.of(dre));
        assertEquals(200, controller.exportarDREPdf("2026-01","2026-12").getStatusCode().value());
    }
}
