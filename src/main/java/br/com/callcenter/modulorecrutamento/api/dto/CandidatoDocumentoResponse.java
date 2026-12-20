package br.com.callcenter.modulorecrutamento.api.dto;

import br.com.callcenter.modulorecrutamento.domain.entity.CandidatoDocumento;
import br.com.callcenter.modulorecrutamento.domain.entity.TipoDocumentoCandidato;
import java.time.LocalDateTime;
import java.util.UUID;

public record CandidatoDocumentoResponse(
        UUID id, UUID candidatoId, TipoDocumentoCandidato tipo, String nomeArquivo,
        String caminhoArquivo, String tipoMime, Long tamanhoBytes, String sha256,
        Integer versao, Boolean ativo, LocalDateTime createdAt
) {
    public static CandidatoDocumentoResponse from(CandidatoDocumento d) {
        return new CandidatoDocumentoResponse(d.getId(), d.getCandidatoId(), d.getTipo(), d.getNomeArquivo(),
                d.getCaminhoArquivo(), d.getTipoMime(), d.getTamanhoBytes(), d.getSha256(),
                d.getVersao(), d.getAtivo(), d.getCreatedAt());
    }
}
