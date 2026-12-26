package br.com.callcenter.modulosst.api.dto;
import br.com.callcenter.modulosst.domain.entity.SstAnexo;
import java.time.LocalDateTime; import java.util.UUID;
public record SstAnexoResponse(UUID id, String referenciaTipo, UUID referenciaId, UUID funcionarioId,
        String nomeArquivo, String tipoMime, Long tamanhoBytes, UUID uploadedBy, String observacoes, LocalDateTime createdAt) {
    public static SstAnexoResponse from(SstAnexo a) {
        return new SstAnexoResponse(a.getId(), a.getReferenciaTipo(), a.getReferenciaId(), a.getFuncionarioId(),
                a.getNomeArquivo(), a.getTipoMime(), a.getTamanhoBytes(), a.getUploadedBy(), a.getObservacoes(), a.getCreatedAt());
    }
}
