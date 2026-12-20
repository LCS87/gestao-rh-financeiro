package br.com.callcenter.modulotelefonia.api.dto;
import java.util.UUID;
public record ProdutividadeAgenteResponse(
        UUID funcionarioId,
        String agentId,
        String agentName,
        long totalSessoes,
        long tempoLogadoSegundos,
        long totalPausas,
        long tempoPausaSegundos,
        long totalChamadas,
        long chamadasAtendidas,
        long tempoFaladoSegundos,
        long tmaSegundos
) {}
