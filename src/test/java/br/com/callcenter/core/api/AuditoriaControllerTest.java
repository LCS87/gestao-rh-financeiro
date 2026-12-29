package br.com.callcenter.core.api;

import br.com.callcenter.core.domain.entity.AuditoriaLog;
import br.com.callcenter.core.dto.AuditoriaLogDto;
import br.com.callcenter.core.repository.AuditoriaLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditoriaControllerTest {

    @Mock private AuditoriaLogRepository repository;
    @InjectMocks private AuditoriaController controller;

    @Test
    void listarRecentesMapeiaDto() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        AuditoriaLog log = AuditoriaLog.builder()
                .id(id).usuarioId(usuarioId).usuarioNome("Ana").acao("UPDATE")
                .tabela("usuarios").registroId("1").detalhes("det").ipAddress("127.0.0.1")
                .createdAt(LocalDateTime.now()).build();
        when(repository.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(log));

        List<AuditoriaLogDto> result = controller.listarRecentes().getBody();
        assertEquals(1, result.size());
        assertEquals(id, result.get(0).getId());
        assertEquals("Ana", result.get(0).getUsuarioNome());
        assertEquals("usuarios", result.get(0).getTabela());
    }
}
