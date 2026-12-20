package br.com.callcenter.moduloqualidade.api.dto;
import java.time.LocalDate; import java.util.UUID;
public record TreinamentoRequest(String titulo, String descricao, String instrutor, LocalDate dataInicio, LocalDate dataFim, Integer cargaHoraria, String status) {}
