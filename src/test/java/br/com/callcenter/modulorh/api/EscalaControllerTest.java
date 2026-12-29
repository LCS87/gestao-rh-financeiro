package br.com.callcenter.modulorh.api;

import br.com.callcenter.modulorh.api.dto.EscalaDto;
import br.com.callcenter.modulorh.api.dto.VinculoEscalaLoteRequest;
import br.com.callcenter.modulorh.application.EscalaService;
import br.com.callcenter.modulorh.domain.entity.Escala;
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
class EscalaControllerTest {

    @Mock private EscalaService service;
    @InjectMocks private EscalaController controller;

    @Test
    void listarEBuscar() {
        UUID id = UUID.randomUUID();
        Escala e = new Escala();
        e.setId(id);
        e.setNome("6x1");
        when(service.listarTodas()).thenReturn(List.of(e));
        when(service.buscarPorId(id)).thenReturn(e);

        var lista = controller.listar();
        assertEquals(200, lista.getStatusCode().value());
        assertEquals(1, lista.getBody().size());
        var resp = controller.buscarPorId(id);
        assertEquals("6x1", resp.getBody().getNome());
    }

    @Test
    void criarEAtualizar() {
        UUID id = UUID.randomUUID();
        EscalaDto dto = new EscalaDto();
        dto.setNome("12x36");
        dto.setTipo(Escala.TipoEscala.C12X36);
        Escala criada = new Escala();
        criada.setId(id);
        criada.setNome("12x36");
        when(service.criar(dto)).thenReturn(criada);
        when(service.atualizar(id, dto)).thenReturn(criada);

        var r1 = controller.criar(dto);
        assertEquals(201, r1.getStatusCode().value());
        assertEquals(id, r1.getBody().getId());

        var r2 = controller.atualizar(id, dto);
        assertEquals(200, r2.getStatusCode().value());
        assertEquals(id, r2.getBody().getId());
    }

    @Test
    void vincularLoteEDeletar() {
        UUID id = UUID.randomUUID();
        List<UUID> funcs = List.of(UUID.randomUUID(), UUID.randomUUID());
        when(service.vincularFuncionariosEmLote(id, funcs)).thenReturn(2);

        var r1 = controller.vincularLote(new VinculoEscalaLoteRequest(id, funcs));
        assertEquals(200, r1.getStatusCode().value());
        assertEquals(2, r1.getBody());

        var r2 = controller.deletar(id);
        assertEquals(204, r2.getStatusCode().value());
        verify(service).deletar(id);
    }
}
