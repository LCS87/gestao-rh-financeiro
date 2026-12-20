package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.StatusPdi; import java.time.LocalDate; import java.util.UUID;
public record PdiRequest(UUID funcionarioId, UUID responsavelId, String objetivo, String acao, LocalDate dataInicio, LocalDate dataFimPrevista, LocalDate dataConclusao, StatusPdi status, String resultado) {}
