package br.com.callcenter.modulooperacao.api;

import br.com.callcenter.modulooperacao.api.dto.CampanhaRequest;
import br.com.callcenter.modulooperacao.api.dto.CampanhaResponse;
import br.com.callcenter.modulooperacao.api.dto.EquipeCampanhaRequest;
import br.com.callcenter.modulooperacao.api.dto.EquipeCampanhaResponse;
import br.com.callcenter.modulooperacao.application.CampanhaService;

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
@RequestMapping("/operacao/campanhas")
@RequiredArgsConstructor
@Tag(name = "Operação - Campanhas", description = "Campanhas, equipes alocadas e metas operacionais")
public class CampanhaController {

    private final CampanhaService campanhaService;

    @GetMapping
    @Operation(summary = "Lista campanhas")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<List<CampanhaResponse>> listar() {
        return ResponseEntity.ok(campanhaService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma campanha por id")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<CampanhaResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(campanhaService.buscarPorId(id));
    }

    @GetMapping("/contrato/{contratoId}")
    @Operation(summary = "Lista campanhas de um contrato")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<List<CampanhaResponse>> listarPorContrato(@PathVariable UUID contratoId) {
        return ResponseEntity.ok(campanhaService.listarPorContrato(contratoId));
    }

    @GetMapping("/{id}/equipes")
    @Operation(summary = "Lista equipes alocadas na campanha")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<List<EquipeCampanhaResponse>> listarEquipes(@PathVariable UUID id) {
        return ResponseEntity.ok(campanhaService.listarEquipes(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma campanha")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<CampanhaResponse> criar(@Valid @RequestBody CampanhaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(campanhaService.criar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma campanha")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<CampanhaResponse> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CampanhaRequest request
    ) {
        return ResponseEntity.ok(campanhaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma campanha e suas alocações")
    @PreAuthorize("hasAnyRole('ADMIN','TI')")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        campanhaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/equipes")
    @Operation(summary = "Aloca uma equipe em uma campanha")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<EquipeCampanhaResponse> alocarEquipe(
            @Valid @RequestBody EquipeCampanhaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(campanhaService.alocarEquipe(request));
    }

    @DeleteMapping("/{campanhaId}/equipes/{equipeId}")
    @Operation(summary = "Remove a alocação de uma equipe da campanha")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','TI')")
    public ResponseEntity<Void> desalocarEquipe(
            @PathVariable UUID campanhaId,
            @PathVariable UUID equipeId
    ) {
        campanhaService.desalocarEquipe(campanhaId, equipeId);
        return ResponseEntity.noContent().build();
    }
}
