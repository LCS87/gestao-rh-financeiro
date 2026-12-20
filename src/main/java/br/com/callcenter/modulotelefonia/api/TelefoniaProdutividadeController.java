package br.com.callcenter.modulotelefonia.api;
import br.com.callcenter.modulotelefonia.api.dto.*;
import br.com.callcenter.modulotelefonia.application.TelefoniaProdutividadeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime; import java.util.List;

@RestController @RequestMapping("/telefonia") @RequiredArgsConstructor
public class TelefoniaProdutividadeController {
    private final TelefoniaProdutividadeService service;

    @GetMapping("/sessoes")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<DiscadorSessaoResponse>> sessoes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.listarSessoes(inicio, fim));
    }

    @GetMapping("/pausas")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<DiscadorPausaResponse>> pausas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.listarPausas(inicio, fim));
    }

    @GetMapping("/chamadas")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<DiscadorChamadaResponse>> chamadas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.listarChamadas(inicio, fim));
    }

    @GetMapping("/indicadores")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<TelefoniaIndicadoresResponse> indicadores(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.indicadores(inicio, fim));
    }

    @GetMapping("/produtividade/agentes")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<ProdutividadeAgenteResponse>> produtividadeAgentes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.resumoProdutividadePorAgente(inicio, fim));
    }

    @GetMapping("/nr17/resumo")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<Nr17ResumoResponse>> nr17Resumo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.resumoNr17(inicio, fim));
    }

    @PostMapping("/sincronizar/sessoes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SyncResultadoResponse> syncSessoes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.sincronizarSessoes(inicio, fim));
    }

    @PostMapping("/sincronizar/pausas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SyncResultadoResponse> syncPausas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.sincronizarPausas(inicio, fim));
    }

    @PostMapping("/sincronizar/chamadas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SyncResultadoResponse> syncChamadas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(service.sincronizarChamadas(inicio, fim));
    }

    @PostMapping("/sessoes")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<DiscadorSessaoResponse> registrarSessao(@RequestBody DiscadorSessaoRequest request) {
        return ResponseEntity.ok(service.registrarSessaoManual(request));
    }

    @PostMapping("/pausas")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<DiscadorPausaResponse> registrarPausa(@RequestBody DiscadorPausaRequest request) {
        return ResponseEntity.ok(service.registrarPausaManual(request));
    }

    @PostMapping("/chamadas")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<DiscadorChamadaResponse> registrarChamada(@RequestBody DiscadorChamadaRequest request) {
        return ResponseEntity.ok(service.registrarChamadaManual(request));
    }

    @PostMapping("/agentes/vinculos")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<DiscadorAgenteFuncionarioResponse> vincularAgente(@RequestBody DiscadorAgenteFuncionarioRequest request) {
        return ResponseEntity.ok(service.vincularAgente(request));
    }

    @GetMapping("/conciliacao-ponto")
    @PreAuthorize("hasAnyRole('ADMIN','RH','GESTOR')")
    public ResponseEntity<List<ConciliacaoPontoDiscadorResponse>> conciliarPonto(
            @RequestParam java.util.UUID funcionarioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate fim) {
        return ResponseEntity.ok(service.conciliarPonto(funcionarioId, inicio, fim));
    }
}
