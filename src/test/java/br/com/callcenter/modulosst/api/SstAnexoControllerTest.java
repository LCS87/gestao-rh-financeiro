package br.com.callcenter.modulosst.api;

import br.com.callcenter.modulosst.application.SstAnexoService;
import br.com.callcenter.modulosst.domain.entity.SstAnexo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SstAnexoControllerTest {

    @Mock private SstAnexoService service;
    @Mock private MultipartFile arquivo;
    @InjectMocks private SstAnexoController controller;

    @Test
    void uploadRetorna201() {
        UUID refId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        UUID user = UUID.randomUUID();
        var resp = controller.upload("ASO", refId, funcId, user, "obs", arquivo);
        assertEquals(201, resp.getStatusCode().value());
        verify(service).upload("ASO", refId, funcId, arquivo, "obs", user);
    }

    @Test
    void listarDelega() {
        UUID refId = UUID.randomUUID();
        when(service.listar("ATESTADO", refId)).thenReturn(List.of());
        var resp = controller.listar("ATESTADO", refId);
        assertEquals(200, resp.getStatusCode().value());
        assertTrue(resp.getBody().isEmpty());
    }

    @Test
    void downloadComMimeEPadrao() {
        UUID id = UUID.randomUUID();
        SstAnexo anexo = new SstAnexo();
        anexo.setNomeArquivo("aso.pdf");
        anexo.setTipoMime("application/pdf");
        when(service.buscarEntidade(id)).thenReturn(anexo);
        when(service.download(id)).thenReturn("PDF".getBytes(StandardCharsets.UTF_8));

        var resp = controller.download(id);

        assertEquals(200, resp.getStatusCode().value());
        assertEquals("attachment; filename=\"aso.pdf\"", resp.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
        assertEquals("application/pdf", resp.getHeaders().getContentType().toString());
        assertEquals(3, resp.getBody().contentLength());

        anexo.setTipoMime(null);
        anexo.setNomeArquivo("bin.dat");
        when(service.download(id)).thenReturn(new byte[0]);
        var resp2 = controller.download(id);
        assertEquals("application/octet-stream", resp2.getHeaders().getContentType().toString());
        assertEquals(0, resp2.getBody().contentLength());

        when(service.buscarEntidade(id)).thenThrow(new RuntimeException("nao encontrado"));
        assertThrows(RuntimeException.class, () -> controller.download(id));
    }
}
