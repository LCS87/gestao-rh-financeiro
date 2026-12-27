package br.com.callcenter.modulorh.api;

import br.com.callcenter.modulorh.api.dto.BeneficioDTO;
import br.com.callcenter.modulorh.api.dto.FuncionarioBeneficioRequestDTO;
import br.com.callcenter.modulorh.application.service.BeneficioService;
import br.com.callcenter.modulorh.domain.entity.Beneficio;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.domain.entity.FuncionarioBeneficio;
import br.com.callcenter.modulorh.domain.enums.TipoCobrancaBeneficio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioControllerV2Test {

    @Mock private BeneficioService beneficioService;
    @InjectMocks private BeneficioControllerV2 controller;

    private BeneficioDTO dto() {
        BeneficioDTO d = new BeneficioDTO();
        d.setNome("VR"); d.setDescricao("desc"); d.setTipoCobranca(TipoCobrancaBeneficio.VALOR_FIXO);
        d.setValor(new BigDecimal("100")); d.setPercentualDesconto(BigDecimal.ZERO); d.setObrigatorio(false);
        return d;
    }

    private FuncionarioBeneficio fb() {
        Funcionario f = new Funcionario(); f.setId(UUID.randomUUID()); f.setNome("Ana");
        Beneficio b = new Beneficio(); b.setId(UUID.randomUUID()); b.setNome("VR"); b.setTipoCobranca(TipoCobrancaBeneficio.VALOR_FIXO);
        FuncionarioBeneficio fb = new FuncionarioBeneficio();
        fb.setId(UUID.randomUUID()); fb.setFuncionario(f); fb.setBeneficio(b);
        fb.setDataInicio(LocalDate.now()); fb.setValorFuncionario(new BigDecimal("10")); fb.setValorEmpresa(new BigDecimal("5"));
        fb.setAtivo(true);
        return fb;
    }

    @Test
    void criarEAtualizar() {
        when(beneficioService.criarBeneficio(any())).thenReturn(new Beneficio());
        assertEquals(200, controller.criarBeneficio(dto()).getStatusCode().value());

        when(beneficioService.atualizarBeneficio(any(), any())).thenReturn(new Beneficio());
        assertEquals(200, controller.atualizarBeneficio(UUID.randomUUID(), dto()).getStatusCode().value());
    }

    @Test
    void associarEListarDetalhado() {
        when(beneficioService.adicionarBeneficioAFuncionario(any(), any(), any(), any())).thenReturn(fb());
        FuncionarioBeneficioRequestDTO req = new FuncionarioBeneficioRequestDTO();
        req.setFuncionarioId(UUID.randomUUID()); req.setBeneficioId(UUID.randomUUID()); req.setDataInicio(LocalDate.now());
        assertEquals(200, controller.associarBeneficioAFuncionario(req).getStatusCode().value());

        when(beneficioService.listarBeneficiosPorFuncionario(any())).thenReturn(List.of(fb()));
        assertEquals(1, controller.listarBeneficiosPorFuncionarioDetalhado(UUID.randomUUID()).getBody().size());
    }

    @Test
    void relatorioEDashboard() {
        when(beneficioService.calcularCustoTotalMensalEmpresa()).thenReturn(new BigDecimal("500"));
        when(beneficioService.contarBeneficiosAtivos()).thenReturn(2L);
        when(beneficioService.obterResumoBeneficios()).thenReturn(new Object[]{"x"});

        String rel = controller.gerarRelatorioCustoMensal(12, 2026).getBody();
        assertTrue(rel.contains("2026"));

        String rel2 = controller.gerarRelatorioCustoMensal(null, null).getBody();
        assertTrue(rel2.contains("Relat"));

        assertEquals(200, controller.obterDashboardResumo().getStatusCode().value());
    }
}
