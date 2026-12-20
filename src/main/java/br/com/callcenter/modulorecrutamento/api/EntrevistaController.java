package br.com.callcenter.modulorecrutamento.api;

import br.com.callcenter.modulorecrutamento.api.dto.EntrevistaRequest;
import br.com.callcenter.modulorecrutamento.api.dto.EntrevistaResponse;
import br.com.callcenter.modulorecrutamento.application.RecrutamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/recrutamento/entrevistas")
@RequiredArgsConstructor
public class EntrevistaController {

    private final RecrutamentoService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<List<EntrevistaResponse>> listar(@RequestParam(required = false) UUID candidaturaId) {
        return ResponseEntity.ok(service.listarEntrevistas(candidaturaId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<EntrevistaResponse> agendar(@Valid @RequestBody EntrevistaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.agendarEntrevista(request));
    }
}
