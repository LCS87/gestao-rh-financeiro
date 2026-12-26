package br.com.callcenter.modulosst.api;

import br.com.callcenter.core.annotation.Audited;
import br.com.callcenter.modulosst.api.dto.SstAnexoResponse;
import br.com.callcenter.modulosst.application.SstAnexoService;
import br.com.callcenter.modulosst.domain.entity.SstAnexo;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sst")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','RH','SST')")
public class SstAnexoController {

    private final SstAnexoService service;

    @PostMapping(value = "/{referenciaTipo}/{referenciaId}/anexos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Audited(acao = "INSERT", tabela = "sst_anexos")
    public ResponseEntity<SstAnexoResponse> upload(@PathVariable String referenciaTipo,
                                                   @PathVariable UUID referenciaId,
                                                   @RequestParam(required = false) UUID funcionarioId,
                                                   @RequestParam(required = false) UUID uploadedBy,
                                                   @RequestParam(required = false) String observacoes,
                                                   @RequestPart("arquivo") MultipartFile arquivo) {
        return ResponseEntity.status(201).body(service.upload(referenciaTipo, referenciaId, funcionarioId, arquivo, observacoes, uploadedBy));
    }

    @GetMapping("/{referenciaTipo}/{referenciaId}/anexos")
    @Audited(acao = "READ", tabela = "sst_anexos")
    public ResponseEntity<List<SstAnexoResponse>> listar(@PathVariable String referenciaTipo, @PathVariable UUID referenciaId) {
        return ResponseEntity.ok(service.listar(referenciaTipo, referenciaId));
    }

    @GetMapping("/anexos/{id}/download")
    @Audited(acao = "READ", tabela = "sst_anexos")
    public ResponseEntity<ByteArrayResource> download(@PathVariable UUID id) {
        SstAnexo anexo = service.buscarEntidade(id);
        byte[] bytes = service.download(id);
        String contentType = anexo.getTipoMime() != null ? anexo.getTipoMime() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + anexo.getNomeArquivo() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
    }
}
