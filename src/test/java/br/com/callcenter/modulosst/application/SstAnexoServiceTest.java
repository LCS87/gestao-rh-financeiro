package br.com.callcenter.modulosst.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulosst.api.dto.SstAnexoResponse;
import br.com.callcenter.modulosst.domain.entity.AtestadoMedico;
import br.com.callcenter.modulosst.domain.entity.ExameAso;
import br.com.callcenter.modulosst.domain.entity.SstAnexo;
import br.com.callcenter.modulosst.domain.repository.AtestadoMedicoRepository;
import br.com.callcenter.modulosst.domain.repository.ExameAsoRepository;
import br.com.callcenter.modulosst.domain.repository.SstAnexoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SstAnexoServiceTest {

    @Mock private SstAnexoRepository anexoRepository;
    @Mock private ExameAsoRepository asoRepository;
    @Mock private AtestadoMedicoRepository atestadoRepository;
    @InjectMocks private SstAnexoService service;

    @TempDir Path tempDir;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(service, "diretorioBase", tempDir.toString());
    }

    @Test
    void upload_aso_sucesso() throws Exception {
        UUID refId = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        when(asoRepository.findById(refId)).thenReturn(Optional.of(new ExameAso()));
        when(anexoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        MockMultipartFile file = new MockMultipartFile("file", "laudo.pdf", "application/pdf", "pdf".getBytes());

        SstAnexoResponse r = service.upload("aso", refId, funcId, file, "obs", UUID.randomUUID());

        assertEquals("ASO", r.referenciaTipo());
        assertEquals("laudo.pdf", r.nomeArquivo());
        assertTrue(Files.list(tempDir.resolve("sst/aso/" + refId)).findAny().isPresent());
    }

    @Test
    void upload_atestado_sucesso() throws Exception {
        UUID refId = UUID.randomUUID();
        when(atestadoRepository.findById(refId)).thenReturn(Optional.of(new AtestadoMedico()));
        when(anexoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        MockMultipartFile file = new MockMultipartFile("file", "atestado.jpg", "image/jpeg", "img".getBytes());

        SstAnexoResponse r = service.upload("ATESTADO", refId, UUID.randomUUID(), file, null, null);
        assertEquals("ATESTADO", r.referenciaTipo());
    }

    @Test
    void upload_tipoInvalido_lanca() {
        MockMultipartFile file = new MockMultipartFile("file", "x.pdf", "application/pdf", "x".getBytes());
        assertThrows(BusinessException.class, () -> service.upload("OUTRO", UUID.randomUUID(), UUID.randomUUID(), file, null, null));
    }

    @Test
    void upload_tipoNulo_lanca() {
        MockMultipartFile file = new MockMultipartFile("file", "x.pdf", "application/pdf", "x".getBytes());
        assertThrows(BusinessException.class, () -> service.upload(null, UUID.randomUUID(), UUID.randomUUID(), file, null, null));
    }

    @Test
    void upload_referenciaIdNulo_lanca() {
        MockMultipartFile file = new MockMultipartFile("file", "x.pdf", "application/pdf", "x".getBytes());
        assertThrows(BusinessException.class, () -> service.upload("ASO", null, UUID.randomUUID(), file, null, null));
    }

    @Test
    void upload_arquivoVazio_lanca() {
        UUID refId = UUID.randomUUID();
        when(asoRepository.findById(refId)).thenReturn(Optional.of(new ExameAso()));
        MockMultipartFile file = new MockMultipartFile("file", "x.pdf", "application/pdf", new byte[0]);
        assertThrows(BusinessException.class, () -> service.upload("ASO", refId, UUID.randomUUID(), file, null, null));
    }

    @Test
    void upload_referenciaNaoEncontrada_lanca() {
        UUID refId = UUID.randomUUID();
        when(asoRepository.findById(refId)).thenReturn(Optional.empty());
        MockMultipartFile file = new MockMultipartFile("file", "x.pdf", "application/pdf", "x".getBytes());
        assertThrows(ResourceNotFoundException.class, () -> service.upload("ASO", refId, UUID.randomUUID(), file, null, null));
    }

    @Test
    void listar_delega() {
        UUID refId = UUID.randomUUID();
        SstAnexo anexo = SstAnexo.builder().id(UUID.randomUUID()).referenciaTipo("ASO").referenciaId(refId)
                .funcionarioId(UUID.randomUUID()).nomeArquivo("a.pdf").caminhoArquivo("/tmp/a.pdf").build();
        when(anexoRepository.findByReferenciaTipoAndReferenciaIdOrderByCreatedAtDesc("ASO", refId)).thenReturn(List.of(anexo));

        List<SstAnexoResponse> out = service.listar("aso", refId);
        assertEquals(1, out.size());
    }

    @Test
    void download_sucesso() throws Exception {
        UUID id = UUID.randomUUID();
        Path arquivo = tempDir.resolve("a.txt");
        Files.writeString(arquivo, "conteudo");
        SstAnexo anexo = SstAnexo.builder().id(id).referenciaTipo("ASO").referenciaId(UUID.randomUUID())
                .funcionarioId(UUID.randomUUID()).nomeArquivo("a.txt").caminhoArquivo(arquivo.toString()).build();
        when(anexoRepository.findById(id)).thenReturn(Optional.of(anexo));

        byte[] bytes = service.download(id);
        assertEquals("conteudo", new String(bytes));
    }

    @Test
    void download_naoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        when(anexoRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.download(id));
    }

    @Test
    void download_arquivoFisicoAusente_lanca() {
        UUID id = UUID.randomUUID();
        SstAnexo anexo = SstAnexo.builder().id(id).referenciaTipo("ASO").referenciaId(UUID.randomUUID())
                .funcionarioId(UUID.randomUUID()).nomeArquivo("a.txt").caminhoArquivo(tempDir.resolve("nope.txt").toString()).build();
        when(anexoRepository.findById(id)).thenReturn(Optional.of(anexo));
        assertThrows(ResourceNotFoundException.class, () -> service.download(id));
    }
}
