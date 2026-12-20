package br.com.callcenter.modulorecrutamento.api;

import br.com.callcenter.modulorecrutamento.api.dto.CandidatoRequest;
import br.com.callcenter.modulorecrutamento.api.dto.CandidatoResponse;
import br.com.callcenter.modulorecrutamento.application.RecrutamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/recrutamento/candidatos")
@RequiredArgsConstructor
public class CandidatoController {

    private final RecrutamentoService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<List<CandidatoResponse>> listar(@RequestParam(required = false) Boolean bancoTalentos) {
        return ResponseEntity.ok(service.listarCandidatos(bancoTalentos));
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
}
