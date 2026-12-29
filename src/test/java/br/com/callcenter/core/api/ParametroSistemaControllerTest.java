package br.com.callcenter.core.api;

import br.com.callcenter.core.application.ParametroSistemaService;
import br.com.callcenter.core.dto.ParametroSistemaDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParametroSistemaControllerTest {

    @Mock private ParametroSistemaService service;
    @InjectMocks private ParametroSistemaController controller;

    @Test
    void endpoints() {
        ParametroSistemaDto dto = ParametroSistemaDto.builder().chave("K").valor("V").build();
        when(service.listarTodos()).thenReturn(List.of(dto));
        assertEquals(1, controller.listarTodos().getBody().size());

        when(service.getValorParametro("K", "")).thenReturn("V");
        assertEquals("V", controller.getParametro("K", "").getBody());

        when(service.salvarParametro(dto)).thenReturn(dto);
        assertEquals(dto, controller.salvarParametro(dto).getBody());

        assertEquals(204, controller.limparCache().getStatusCode().value());
        verify(service).limparCache();
    }
}
