package br.com.callcenter.modulorh.api;

import br.com.callcenter.modulorh.api.dto.FuncionarioBeneficioResponseDTO;
import br.com.callcenter.modulorh.application.service.BeneficioService;
import br.com.callcenter.modulorh.domain.entity.Beneficio;
import br.com.callcenter.modulorh.domain.entity.FuncionarioBeneficio;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioControllerTest {

    @Mock private BeneficioService service;
    @InjectMocks private BeneficioController controller;

    @Test
    void consultasECrud() {
        UUID id = UUID.randomUUID();
        Beneficio beneficio = new Beneficio();
        when(service.listarBeneficiosAtivos()).thenReturn(List.of(beneficio));
        when(service.listarBeneficiosOpcionaisAtivos()).thenReturn(List.of(beneficio));
        when(service.listarBeneficiosObrigatoriosAtivos()).thenReturn(List.of(beneficio));
        when(service.buscarBeneficioPorId(id)).thenReturn(beneficio);
        when(service.criarBeneficio(beneficio)).thenReturn(beneficio);
        when(service.atualizarBeneficio(id, beneficio)).thenReturn(beneficio);

        assertEquals(1, controller.listarBeneficiosAtivos().getBody().size());
        assertEquals(1, controller.listarBeneficiosOpcionaisAtivos().getBody().size());
        assertEquals(1, controller.listarBeneficiosObrigatoriosAtivos().getBody().size());
        assertEquals(beneficio, controller.buscarBeneficioPorId(id).getBody());
        assertEquals(beneficio, controller.criarBeneficio(beneficio).getBody());
        assertEquals(beneficio, controller.atualizarBeneficio(id, beneficio).getBody());
        assertEquals(204, controller.desativarBeneficio(id).getStatusCode().value());
        verify(service).desativarBeneficio(id);
    }

    @Test
    void associacoesEConsultasAgregadas() {
        UUID funcionarioId = UUID.randomUUID();
        UUID beneficioId = UUID.randomUUID();
        LocalDate inicio = LocalDate.now();
        LocalDate fim = inicio.plusMonths(1);
        FuncionarioBeneficio fb = new FuncionarioBeneficio();
        FuncionarioBeneficioResponseDTO dto = new FuncionarioBeneficioResponseDTO();

        when(service.adicionarBeneficioAFuncionario(funcionarioId, beneficioId, inicio, fim)).thenReturn(fb);
        assertEquals(fb, controller.adicionarBeneficioAFuncionario(funcionarioId, beneficioId, inicio, fim).getBody());

        when(service.listarTodosFuncionariosBeneficios()).thenReturn(List.of(dto));
        assertEquals(1, controller.listarTodosFuncionariosBeneficios().getBody().size());

        when(service.listarBeneficiosPorFuncionario(funcionarioId)).thenReturn(List.of(fb));
        assertEquals(1, controller.listarBeneficiosPorFuncionario(funcionarioId).getBody().size());

        assertEquals(204, controller.removerBeneficioDeFuncionario(funcionarioId, beneficioId).getStatusCode().value());
        verify(service).removerBeneficioDeFuncionario(funcionarioId, beneficioId);

        assertEquals(204, controller.atualizarDataFimBeneficio(funcionarioId, beneficioId, fim).getStatusCode().value());
        verify(service).atualizarDataFimBeneficio(funcionarioId, beneficioId, fim);

        when(service.contarBeneficiosAtivos()).thenReturn(2L);
        assertEquals(2L, controller.contarBeneficiosAtivos().getBody());
        when(service.contarFuncionariosComBeneficio(beneficioId)).thenReturn(5L);
        assertEquals(5L, controller.contarFuncionariosComBeneficio(beneficioId).getBody());

        when(service.calcularCustoTotalMensalEmpresa()).thenReturn(new BigDecimal("999.50"));
        assertTrue(controller.calcularCustoTotalMensalEmpresa().getBody().contains("999.50"));

        when(service.obterResumoBeneficios()).thenReturn(new Object[]{"a", "b"});
        assertEquals(2, controller.obterResumoBeneficios().getBody().length);
    }
}
