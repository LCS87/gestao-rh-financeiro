package br.com.callcenter.modulorh.api;

import br.com.callcenter.modulorh.api.dto.DemissaoDto;
import br.com.callcenter.modulorh.application.DemissaoService;
import br.com.callcenter.modulorh.domain.entity.Demissao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DemissaoControllerTest {

    @Mock private DemissaoService service;
    @InjectMocks private DemissaoController controller;

    @Test
    void consultas() {
        UUID id = UUID.randomUUID();
        UUID func = UUID.randomUUID();
        Demissao d = new Demissao();
        d.setId(id);
        when(service.listarTodas()).thenReturn(List.of(d));
        when(service.buscarPorId(id)).thenReturn(d);
        when(service.buscarPorFuncionarioId(func)).thenReturn(d);

        assertEquals(1, controller.listar().getBody().size());
        assertEquals(id, controller.buscarPorId(id).getBody().getId());
        assertEquals(id, controller.buscarPorFuncionario(func).getBody().getId());
    }

    @Test
    void criarEAtualizar() {
        UUID id = UUID.randomUUID();
        DemissaoDto dto = new DemissaoDto();
        dto.setFuncionarioId(UUID.randomUUID());
        Demissao d = new Demissao();
        d.setId(id);
        when(service.criar(dto)).thenReturn(d);
        when(service.atualizar(id, dto)).thenReturn(d);

        var r1 = controller.criar(dto);
        assertEquals(201, r1.getStatusCode().value());
        assertEquals(id, r1.getBody().getId());

        var r2 = controller.atualizar(id, dto);
        assertEquals(200, r2.getStatusCode().value());
        assertEquals(id, r2.getBody().getId());
    }

    @Test
    void calcularFinalizarEDeletar() {
        UUID id = UUID.randomUUID();
        Demissao d = new Demissao();
        d.setId(id);
        when(service.calcularRescisao(id)).thenReturn(d);
        when(service.finalizarDemissao(id)).thenReturn(d);

        assertEquals(id, controller.calcularRescisao(id).getBody().getId());
        assertEquals(id, controller.finalizar(id).getBody().getId());

        var r = controller.deletar(id);
        assertEquals(204, r.getStatusCode().value());
        verify(service).deletar(id);
    }
}
