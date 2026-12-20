package br.com.callcenter.moduloqualidade.api.dto;
import br.com.callcenter.moduloqualidade.domain.entity.Treinamento; import java.time.LocalDate; import java.util.UUID;
public record TreinamentoResponse(UUID id, String titulo, String descricao, String instrutor, LocalDate dataInicio, LocalDate dataFim, Integer cargaHoraria, String status) {
    public static TreinamentoResponse from(Treinamento t){ return new TreinamentoResponse(t.getId(),t.getTitulo(),t.getDescricao(),t.getInstrutor(),t.getDataInicio(),t.getDataFim(),t.getCargaHoraria(),t.getStatus()); }
}
