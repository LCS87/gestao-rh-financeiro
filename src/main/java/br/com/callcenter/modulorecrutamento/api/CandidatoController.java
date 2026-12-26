package br.com.callcenter.modulorecrutamento.api;

import br.com.callcenter.modulorecrutamento.api.dto.CandidatoRequest;
import br.com.callcenter.modulorecrutamento.api.dto.CandidatoResponse;
import br.com.callcenter.modulorecrutamento.api.dto.CandidatoDocumentoResponse;
import br.com.callcenter.modulorecrutamento.api.dto.ConsentimentoCandidatoRequest;
import br.com.callcenter.modulorecrutamento.api.dto.PageResponse;
import br.com.callcenter.modulorecrutamento.application.RecrutamentoService;
import br.com.callcenter.modulorecrutamento.domain.entity.TipoDocumentoCandidato;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/recrutamento/candidatos")
@RequiredArgsConstructor
public class CandidatoController {

    private final RecrutamentoService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<List<CandidatoResponse>> listar(@RequestParam(required = false) Boolean bancoTalentos,
                                                          @RequestParam(required = false) String q,
                                                          @RequestParam(required = false) String cidade,
                                                          @RequestParam(required = false) String fonte) {
        return ResponseEntity.ok(service.listarCandidatos(bancoTalentos, q, cidade, fonte));
    }

    @GetMapping("/paginado")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<PageResponse<CandidatoResponse>> listarPaginado(@RequestParam(required = false) Boolean bancoTalentos,
                                                                          @RequestParam(required = false) String q,
                                                                          @RequestParam(required = false) String cidade,
                                                                          @RequestParam(required = false) String fonte,
                                                                          @RequestParam(defaultValue = "0") int page,
                                                                          @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(PageResponse.of(service.listarCandidatos(bancoTalentos, q, cidade, fonte), page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(service.buscarCandidato(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> criar(@Valid @RequestBody CandidatoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarCandidato(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody CandidatoRequest request) {
        return ResponseEntity.ok(service.atualizarCandidato(id, request));
    }

    @PatchMapping("/{id}/banco-talentos")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> bancoTalentos(@PathVariable UUID id, @RequestParam boolean ativo) {
        return ResponseEntity.ok(service.marcarBancoTalentos(id, ativo));
    }

    @GetMapping(value = "/export/csv", produces = "text/csv")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<byte[]> exportarCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"candidatos.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(service.exportarCandidatosCsv());
    }

    @PostMapping("/{id}/anonimizar")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> anonimizar(@PathVariable UUID id,
                                                        @RequestParam(required = false) String motivo) {
        return ResponseEntity.ok(service.anonimizarCandidato(id, motivo));
    }

    @PostMapping("/{id}/consentimento")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> registrarConsentimento(@PathVariable UUID id,
                                                                    @Valid @RequestBody ConsentimentoCandidatoRequest request) {
        return ResponseEntity.ok(service.registrarConsentimento(id, request));
    }

    @PostMapping(value = "/{id}/curriculo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> uploadCurriculo(@PathVariable UUID id,
                                                             @RequestParam("arquivo") MultipartFile arquivo) {
        try {
            byte[] bytes = arquivo.getBytes();
            String caminho = salvarArquivo("./documentos/curriculos", id, arquivo.getOriginalFilename(), bytes);
            service.registrarDocumentoCandidato(id, TipoDocumentoCandidato.CURRICULO,
                    arquivo.getOriginalFilename(), caminho, arquivo.getContentType(), arquivo.getSize(), bytes);
            return ResponseEntity.ok(service.registrarCurriculo(id, arquivo.getOriginalFilename(), caminho));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar currículo: " + e.getMessage(), e);
        }
    }

    @PostMapping(value = "/{id}/consentimento/evidencia", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidatoResponse> uploadEvidenciaConsentimento(@PathVariable UUID id,
                                                                          @RequestParam("arquivo") MultipartFile arquivo) {
        try {
            byte[] bytes = arquivo.getBytes();
            String caminho = salvarArquivo("./documentos/consentimentos", id, arquivo.getOriginalFilename(), bytes);
            service.registrarDocumentoCandidato(id, TipoDocumentoCandidato.CONSENTIMENTO_LGPD,
                    arquivo.getOriginalFilename(), caminho, arquivo.getContentType(), arquivo.getSize(), bytes);
            return ResponseEntity.ok(service.registrarEvidenciaConsentimento(id, arquivo.getOriginalFilename(), caminho));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar evidência de consentimento: " + e.getMessage(), e);
        }
    }

    @GetMapping("/{id}/documentos")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<List<CandidatoDocumentoResponse>> listarDocumentos(@PathVariable UUID id,
                                                                             @RequestParam(required = false) TipoDocumentoCandidato tipo) {
        return ResponseEntity.ok(service.listarDocumentosCandidato(id, tipo));
    }

    private String salvarArquivo(String baseDir, UUID id, String originalFilename, byte[] bytes) throws IOException {
        Path dir = Paths.get(baseDir, id.toString());
        Files.createDirectories(dir);
        String nomeSeguro = originalFilename == null ? "arquivo" : originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        String nomeArquivo = UUID.randomUUID() + "_" + nomeSeguro;
        Path destino = dir.resolve(nomeArquivo);
        Files.write(destino, bytes);
        return destino.toString();
    }
}
