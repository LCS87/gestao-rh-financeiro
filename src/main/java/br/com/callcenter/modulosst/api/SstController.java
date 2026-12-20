package br.com.callcenter.modulosst.api;
import br.com.callcenter.modulosst.api.dto.*;
import br.com.callcenter.modulosst.application.SstService;
import br.com.callcenter.modulosst.domain.entity.StatusPcmsoEvento;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate; import java.util.*; import java.util.UUID;

@RestController @RequestMapping("/sst") @RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','RH','SST')")
public class SstController {
    private final SstService service;

    @PostMapping("/asos")
    public ResponseEntity<ExameAsoResponse> registrarAso(@RequestBody ExameAsoRequest req) { return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarAso(req)); }
    @GetMapping("/asos")
    public ResponseEntity<List<ExameAsoResponse>> listarAsos(@RequestParam(required=false) UUID funcionarioId) { return ResponseEntity.ok(service.listarAsos(funcionarioId)); }
    @GetMapping("/asos/vencimentos")
    public ResponseEntity<List<AsoVencimentoResponse>> vencimentos(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate referencia,
                                                                   @RequestParam(defaultValue="30") int dias) {
        return ResponseEntity.ok(service.asosVencidosOuAVencer(referencia == null ? LocalDate.now() : referencia, dias));
    }
    @GetMapping("/asos/funcionarios/{funcionarioId}/validar")
    public ResponseEntity<Map<String,String>> validarAso(@PathVariable UUID funcionarioId) { service.validarAsoVigente(funcionarioId); return ResponseEntity.ok(Map.of("status","OK")); }

    @PostMapping("/atestados")
    public ResponseEntity<AtestadoResponse> registrarAtestado(@RequestBody AtestadoRequest req) { return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarAtestado(req)); }
    @GetMapping("/atestados")
    public ResponseEntity<List<AtestadoResponse>> listarAtestados(@RequestParam(required=false) UUID funcionarioId) { return ResponseEntity.ok(service.listarAtestados(funcionarioId)); }
    @GetMapping("/atestados/absenteismo-cid")
    public ResponseEntity<List<AbsenteismoCidResponse>> absenteismo(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                                    @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(service.absenteismoPorCid(inicio, fim));
    }

    @PostMapping("/cats")
    public ResponseEntity<CatResponse> registrarCat(@RequestBody CatRequest req) { return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarCat(req)); }
    @GetMapping("/cats")
    public ResponseEntity<List<CatResponse>> listarCats(@RequestParam(required=false) UUID funcionarioId) { return ResponseEntity.ok(service.listarCats(funcionarioId)); }

    @PostMapping("/pcmso")
    public ResponseEntity<PcmsoEventoResponse> registrarPcmso(@RequestBody PcmsoEventoRequest req) { return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarEventoPcmso(req)); }
    @PatchMapping("/pcmso/{id}/status")
    public ResponseEntity<PcmsoEventoResponse> atualizarPcmso(@PathVariable UUID id, @RequestParam(required=false) StatusPcmsoEvento status,
                                                              @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dataRealizacao) {
        return ResponseEntity.ok(service.atualizarStatusPcmso(id, status, dataRealizacao));
    }
    @GetMapping("/pcmso")
    public ResponseEntity<List<PcmsoEventoResponse>> listarPcmso(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                                 @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fim,
                                                                 @RequestParam(required=false) StatusPcmsoEvento status) {
        return ResponseEntity.ok(service.listarPcmso(inicio, fim, status));
    }
}
