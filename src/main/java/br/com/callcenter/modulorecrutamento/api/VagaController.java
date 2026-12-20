package br.com.callcenter.modulorecrutamento.api;

import br.com.callcenter.modulorecrutamento.api.dto.PageResponse;
import br.com.callcenter.modulorecrutamento.api.dto.VagaRequest;
import br.com.callcenter.modulorecrutamento.api.dto.VagaResponse;
import br.com.callcenter.modulorecrutamento.application.RecrutamentoService;
import br.com.callcenter.modulorecrutamento.domain.entity.VagaStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/recrutamento/vagas")
@RequiredArgsConstructor
public class VagaController {

    private final RecrutamentoService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<List<VagaResponse>> listar(@RequestParam(required = false) VagaStatus status,
                                                    @RequestParam(required = false) String q) {
        return ResponseEntity.ok(service.listarVagas(status, q));
    }

    @GetMapping("/paginado")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<PageResponse<VagaResponse>> listarPaginado(@RequestParam(required = false) VagaStatus status,
                                                                    @RequestParam(required = false) String q,
                                                                    @RequestParam(defaultValue = "0") int page,
                                                                    @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(PageResponse.of(service.listarVagas(status, q), page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<VagaResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(service.buscarVaga(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<VagaResponse> criar(@Valid @RequestBody VagaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarVaga(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<VagaResponse> atualizar(@PathVariable UUID id, @Valid @RequestBody VagaRequest request) {
        return ResponseEntity.ok(service.atualizarVaga(id, request));
    }
}
