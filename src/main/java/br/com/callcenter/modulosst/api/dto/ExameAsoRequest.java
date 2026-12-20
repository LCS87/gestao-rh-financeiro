package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.*; import java.time.*; import java.util.UUID;
public record ExameAsoRequest(UUID funcionarioId, TipoExameAso tipoExame, LocalDate dataExame, LocalDate dataVencimento,
    ResultadoAso resultado, String medicoNome, String crm, String clinica, String observacoes, String restricoes) {}
