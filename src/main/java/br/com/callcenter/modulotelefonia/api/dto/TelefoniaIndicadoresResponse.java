package br.com.callcenter.modulotelefonia.api.dto;
public record TelefoniaIndicadoresResponse(long totalSessoes, long totalPausas, long totalChamadas,
    long chamadasAtendidas, long tempoTotalFaladoSegundos, long tempoTotalPausaSegundos) {}
