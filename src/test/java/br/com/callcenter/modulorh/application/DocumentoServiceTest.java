package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.DocumentoDto;
import br.com.callcenter.modulorh.domain.entity.Documento;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.DocumentoRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentoServiceTest {

    @Mock private DocumentoRepository documentoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private DocumentoService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "diretorioDocumentos", tempDir.toString());
    }

    @Test
    void deveListarEBuscar() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Documento doc = Documento.builder().id(id).funcionarioId(funcId).nomeArquivo("a.pdf").caminhoArquivo("x").build();
        when(documentoRepository.findAll()).thenReturn(List.of(doc));
        when(documentoRepository.findByFuncionarioId(funcId)).thenReturn(List.of(doc));
        when(documentoRepository.findById(id)).thenReturn(Optional.of(doc));

        assertEquals(1, service.listarTodos().size());
        assertEquals(1, service.listarPorFuncionario(funcId).size());
        assertEquals(id, service.buscarPorId(id).getId());
    }

    @Test
    void deveUploadAtualizarDownloadEDeletar() throws Exception {
        UUID funcId = UUID.randomUUID();
        Funcionario funcionario = new Funcionario();
        funcionario.setId(funcId);
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(funcionario));
        when(documentoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        MockMultipartFile arquivo = new MockMultipartFile("file", "contrato.pdf", "application/pdf", "conteudo".getBytes());

        Documento salvo = service.uploadDocumento(funcId, Documento.TipoDocumento.CONTRATO_TRABALHO, arquivo,
                LocalDate.now(), LocalDate.now().plusDays(10), "obs", UUID.randomUUID());

        assertEquals("contrato.pdf", salvo.getNomeArquivo());
        assertNotNull(salvo.getCaminhoArquivo());
        assertTrue(salvo.getTamanhoArquivo() > 0);

        DocumentoDto dto = new DocumentoDto();
        dto.setTipoDocumento(Documento.TipoDocumento.RG);
        dto.setDataEmissao(LocalDate.now());
        dto.setDataValidade(LocalDate.now().plusDays(5));
        dto.setObservacoes("nova");
        when(documentoRepository.findById(salvo.getId())).thenReturn(Optional.of(salvo));

        Documento atualizado = service.atualizar(salvo.getId(), dto);
        assertEquals(Documento.TipoDocumento.RG, atualizado.getTipoDocumento());

        byte[] bytes = service.downloadDocumento(salvo.getId());
        assertTrue(bytes.length > 0);

        service.deletar(salvo.getId());
        verify(documentoRepository).delete(salvo);
    }

    @Test
    void deveBuscarVencidosEAVencer() {
        when(documentoRepository.findDocumentosAVencer(any(), any())).thenReturn(List.of(new Documento()));
        when(documentoRepository.findDocumentosVencidos(any())).thenReturn(List.of(new Documento()));
        assertEquals(1, service.buscarDocumentosAVencer(10).size());
        assertEquals(1, service.buscarDocumentosVencidos().size());
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        when(documentoRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(UUID.randomUUID()));
    }
}
