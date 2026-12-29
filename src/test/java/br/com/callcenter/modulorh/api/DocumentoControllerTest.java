package br.com.callcenter.modulorh.api;

import br.com.callcenter.modulorh.api.dto.DocumentoDto;
import br.com.callcenter.modulorh.application.DocumentoService;
import br.com.callcenter.modulorh.domain.entity.Documento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentoControllerTest {

    @Mock private DocumentoService service;
    @InjectMocks private DocumentoController controller;

    @Test
    void listagensEBusca() {
        UUID funcionarioId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Documento doc = new Documento();
        when(service.listarTodos()).thenReturn(List.of(doc));
        when(service.listarPorFuncionario(funcionarioId)).thenReturn(List.of(doc));
        when(service.buscarPorId(id)).thenReturn(doc);

        assertEquals(1, controller.listar().getBody().size());
        assertEquals(1, controller.listarPorFuncionario(funcionarioId).getBody().size());
        assertEquals(doc, controller.buscarPorId(id).getBody());
    }

    @Test
    void uploadDownloadEAtualizacao() {
        UUID funcionarioId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        UUID uploadedBy = UUID.randomUUID();
        MultipartFile arquivo = mock(MultipartFile.class);
        Documento doc = new Documento();
        doc.setTipoMime("application/pdf");
        doc.setNomeArquivo("doc.pdf");
        LocalDate emissao = LocalDate.now();
        LocalDate validade = emissao.plusYears(1);

        when(service.uploadDocumento(funcionarioId, Documento.TipoDocumento.CPF, arquivo, emissao, validade, "obs", uploadedBy))
                .thenReturn(doc);
        var upload = controller.upload(funcionarioId, Documento.TipoDocumento.CPF, arquivo, emissao, validade, "obs", uploadedBy);
        assertEquals(201, upload.getStatusCode().value());
        assertEquals(doc, upload.getBody());

        when(service.buscarPorId(id)).thenReturn(doc);
        when(service.downloadDocumento(id)).thenReturn(new byte[]{1, 2});
        var download = controller.download(id);
        assertEquals(2, download.getBody().length);
        assertEquals("application/pdf", download.getHeaders().getContentType().toString());
        assertTrue(download.getHeaders().getFirst("Content-Disposition").contains("doc.pdf"));

        DocumentoDto dto = new DocumentoDto();
        when(service.atualizar(id, dto)).thenReturn(doc);
        assertEquals(doc, controller.atualizar(id, dto).getBody());
    }

    @Test
    void vencimentosEDelete() {
        UUID id = UUID.randomUUID();
        Documento doc = new Documento();
        when(service.buscarDocumentosAVencer(15)).thenReturn(List.of(doc));
        when(service.buscarDocumentosVencidos()).thenReturn(List.of(doc));
        assertEquals(1, controller.buscarAVencer(15).getBody().size());
        assertEquals(1, controller.buscarVencidos().getBody().size());
        assertEquals(204, controller.deletar(id).getStatusCode().value());
        verify(service).deletar(id);
    }
}
