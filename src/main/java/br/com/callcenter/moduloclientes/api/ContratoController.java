package br.com.callcenter.moduloclientes.api;

import br.com.callcenter.moduloclientes.api.dto.ContratoRequest;
import br.com.callcenter.moduloclientes.api.dto.ContratoResponse;
import br.com.callcenter.moduloclientes.application.ContratoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/contratos")
@RequiredArgsConstructor
@Tag(name = "Contratos", description = "Contratos comerciais dos clientes contratantes")
public class ContratoController {

    private final ContratoService contratoService;

    @GetMapping
    @Operation(summary = "Lista todos os contratos")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<List<ContratoResponse>> listar() {
        return ResponseEntity.ok(contratoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um contrato por id")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<ContratoResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(contratoService.buscarPorId(id));
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Lista os contratos de um cliente")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<List<ContratoResponse>> listarPorCliente(@PathVariable UUID clienteId) {
        return ResponseEntity.ok(contratoService.listarPorCliente(clienteId));
    }

    @PostMapping
    @Operation(summary = "Cadastra um contrato")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO')")
    public ResponseEntity<ContratoResponse> criar(@Valid @RequestBody ContratoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contratoService.criar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um contrato")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO')")
    public ResponseEntity<ContratoResponse> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ContratoRequest request
    ) {
        return ResponseEntity.ok(contratoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um contrato")
    @PreAuthorize("hasAnyRole('ADMIN','TI')")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        contratoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
