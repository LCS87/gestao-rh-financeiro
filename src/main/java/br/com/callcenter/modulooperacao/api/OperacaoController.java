package br.com.callcenter.modulooperacao.api;

import br.com.callcenter.modulooperacao.api.dto.EquipeCampanhaResponse;
import br.com.callcenter.modulooperacao.api.dto.IndicadorCampanhaResponse;
import br.com.callcenter.modulooperacao.api.dto.OperacaoResumoResponse;
import br.com.callcenter.modulooperacao.application.CampanhaService;
import br.com.callcenter.modulooperacao.application.OperacaoDashboardService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/operacao")
@RequiredArgsConstructor
@Tag(name = "Operação - Indicadores", description = "Resumo operacional e rentabilidade por campanha")
public class OperacaoController {

    private final OperacaoDashboardService operacaoDashboardService;
    private final CampanhaService campanhaService;

    @GetMapping("/resumo")
    @Operation(summary = "Resumo consolidado da operação")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<OperacaoResumoResponse> resumo() {
        return ResponseEntity.ok(operacaoDashboardService.resumo());
    }

    @GetMapping("/indicadores")
    @Operation(summary = "Indicadores de vendas, custo e margem por campanha")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<List<IndicadorCampanhaResponse>> indicadores() {
        return ResponseEntity.ok(operacaoDashboardService.indicadoresPorCampanha());
    }

    @GetMapping("/equipes/{equipeId}/campanhas")
    @Operation(summary = "Lista campanhas em que uma equipe está alocada")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCEIRO','SUPERVISOR','RH','TI')")
    public ResponseEntity<List<EquipeCampanhaResponse>> campanhasDaEquipe(@PathVariable UUID equipeId) {
        return ResponseEntity.ok(campanhaService.listarCampanhasPorEquipe(equipeId));
    }
}
