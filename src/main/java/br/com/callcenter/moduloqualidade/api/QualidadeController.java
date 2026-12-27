package br.com.callcenter.moduloqualidade.api;
import br.com.callcenter.moduloqualidade.api.dto.*; import br.com.callcenter.moduloqualidade.application.QualidadeService;
import lombok.RequiredArgsConstructor; import org.springframework.format.annotation.DateTimeFormat; import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
import java.time.LocalDate; import java.util.*; import java.util.UUID;

@RestController @RequestMapping("/qualidade") @RequiredArgsConstructor
public class QualidadeController {
    private final QualidadeService service;

    @PostMapping("/monitorias") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<MonitoriaResponse> criarMonitoria(@RequestBody MonitoriaRequest req){ return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarMonitoria(req)); }
    @GetMapping("/monitorias") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<MonitoriaResponse>> listarMonitorias(@RequestParam(required=false) UUID funcionarioId){ return ResponseEntity.ok(service.listarMonitorias(funcionarioId)); }

    @GetMapping(value="/monitorias/export/csv", produces="text/csv")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<byte[]> exportarMonitorias(@RequestParam(required=false) UUID funcionarioId,
                                                     @RequestParam(required=false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                     @RequestParam(required=false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"monitorias-qualidade.csv\"")
                .contentType(org.springframework.http.MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(service.exportarMonitoriasCsv(funcionarioId, inicio, fim));
    }

    @PostMapping("/feedbacks") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<FeedbackResponse> criarFeedback(@RequestBody FeedbackRequest req){ return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarFeedback(req)); }
    @GetMapping("/feedbacks") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<FeedbackResponse>> listarFeedbacks(@RequestParam(required=false) UUID funcionarioId){ return ResponseEntity.ok(service.listarFeedbacks(funcionarioId)); }

    @PostMapping("/pdis") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<PdiResponse> criarPdi(@RequestBody PdiRequest req){ return ResponseEntity.status(HttpStatus.CREATED).body(service.criarPdi(req)); }
    @PutMapping("/pdis/{id}") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<PdiResponse> atualizarPdi(@PathVariable UUID id, @RequestBody PdiRequest req){ return ResponseEntity.ok(service.atualizarPdi(id, req)); }
    @GetMapping("/pdis") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<PdiResponse>> listarPdis(@RequestParam(required=false) UUID funcionarioId){ return ResponseEntity.ok(service.listarPdis(funcionarioId)); }

    @PostMapping("/treinamentos") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<TreinamentoResponse> criarTreinamento(@RequestBody TreinamentoRequest req){ return ResponseEntity.status(HttpStatus.CREATED).body(service.criarTreinamento(req)); }
    @GetMapping("/treinamentos") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<TreinamentoResponse>> listarTreinamentos(){ return ResponseEntity.ok(service.listarTreinamentos()); }
    @PostMapping("/treinamentos/{id}/participantes") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<ParticipanteResponse> inscrever(@PathVariable UUID id, @RequestBody ParticipanteRequest req){ return ResponseEntity.ok(service.inscreverParticipante(id, req)); }
    @GetMapping("/treinamentos/{id}/participantes") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<ParticipanteResponse>> listarParticipantes(@PathVariable UUID id){ return ResponseEntity.ok(service.listarParticipantes(id)); }

    @PostMapping("/criterios") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<CriterioMonitoriaResponse> criarCriterio(@RequestBody CriterioMonitoriaRequest req){ return ResponseEntity.status(HttpStatus.CREATED).body(service.criarCriterio(req)); }
    @PutMapping("/criterios/{id}") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<CriterioMonitoriaResponse> atualizarCriterio(@PathVariable UUID id, @RequestBody CriterioMonitoriaRequest req){ return ResponseEntity.ok(service.atualizarCriterio(id, req)); }
    @GetMapping("/criterios") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<CriterioMonitoriaResponse>> listarCriterios(@RequestParam(required=false) Boolean apenasAtivos){ return ResponseEntity.ok(service.listarCriterios(apenasAtivos)); }
    @DeleteMapping("/criterios/{id}") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<Void> desativarCriterio(@PathVariable UUID id){ service.desativarCriterio(id); return ResponseEntity.noContent().build(); }

    @GetMapping("/scorecard/{funcionarioId}") @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<ScorecardQualidadeResponse> scorecard(@PathVariable UUID funcionarioId,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fim){
        return ResponseEntity.ok(service.scorecard(funcionarioId, inicio, fim));
    }
}
