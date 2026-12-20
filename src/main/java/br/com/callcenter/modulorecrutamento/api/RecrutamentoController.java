package br.com.callcenter.modulorecrutamento.api;

import br.com.callcenter.modulorecrutamento.api.dto.IndicadoresRecrutamentoResponse;
import br.com.callcenter.modulorecrutamento.application.RecrutamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recrutamento")
@RequiredArgsConstructor
public class RecrutamentoController {

    private final RecrutamentoService service;

    @GetMapping("/indicadores")
    @PreAuthorize("hasAnyRole('ADMIN','RH')")
    public ResponseEntity<IndicadoresRecrutamentoResponse> indicadores() {
        return ResponseEntity.ok(service.indicadores());
    }
}
