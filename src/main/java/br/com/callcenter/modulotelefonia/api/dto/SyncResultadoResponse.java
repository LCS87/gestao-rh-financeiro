package br.com.callcenter.modulotelefonia.api.dto;
public record SyncResultadoResponse(String fonte, int recebidos, int inseridos, int atualizados, String observacao) {}
