package br.com.callcenter.modulorecrutamento.api;

import br.com.callcenter.modulorecrutamento.api.dto.*;
import br.com.callcenter.modulorecrutamento.application.RecrutamentoService;
import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/recrutamento/candidaturas")
@RequiredArgsConstructor
public class CandidaturaController {

    private final RecrutamentoService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<List<CandidaturaResponse>> listar(
            @RequestParam(required = false) UUID vagaId,
            @RequestParam(required = false) CandidaturaStatus status,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(service.listarCandidaturas(vagaId, status, q));
    }

    @GetMapping("/paginado")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<PageResponse<CandidaturaResponse>> listarPaginado(
            @RequestParam(required = false) UUID vagaId,
            @RequestParam(required = false) CandidaturaStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(PageResponse.of(service.listarCandidaturas(vagaId, status, q), page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidaturaResponse> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(service.buscarCandidatura(id));
    }

    @GetMapping("/{id}/etapas")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<List<CandidaturaEtapaResponse>> etapas(@PathVariable UUID id) {
        return ResponseEntity.ok(service.listarEtapas(id));
    }

    @GetMapping("/kanban")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<Map<String, List<CandidaturaResponse>>> kanban(@RequestParam UUID vagaId) {
        return ResponseEntity.ok(service.kanbanPorVaga(vagaId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidaturaResponse> criar(@Valid @RequestBody CandidaturaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarCandidatura(request));
    }

    @PatchMapping("/{id}/mover")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidaturaResponse> mover(@PathVariable UUID id, @RequestBody MoverCandidaturaRequest request) {
        return ResponseEntity.ok(service.moverCandidatura(id, request));
    }

    @PostMapping("/{id}/aprovar")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidaturaResponse> aprovar(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID funcionarioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataAdmissao) {
        return ResponseEntity.ok(service.aprovar(id, funcionarioId, dataAdmissao));
    }

    @PostMapping("/{id}/admitir")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidaturaResponse> admitir(
            @PathVariable UUID id,
            @Valid @RequestBody AdmitirCandidatoRequest request) {
        return ResponseEntity.ok(service.admitir(id, request));
    }

    @PostMapping("/{id}/etapas")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidaturaEtapaResponse> adicionarEtapa(@PathVariable UUID id, @RequestBody EtapaUpdateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.adicionarEtapa(id, request));
    }

    @PatchMapping("/{id}/etapas/{etapaId}")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<CandidaturaEtapaResponse> atualizarEtapa(@PathVariable UUID id, @PathVariable UUID etapaId,
                                                                  @RequestBody EtapaUpdateRequest request) {
        return ResponseEntity.ok(service.atualizarEtapa(id, etapaId, request));
    }
}
