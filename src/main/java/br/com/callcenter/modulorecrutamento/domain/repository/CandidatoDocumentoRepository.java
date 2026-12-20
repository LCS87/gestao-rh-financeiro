package br.com.callcenter.modulorecrutamento.domain.repository;

import br.com.callcenter.modulorecrutamento.domain.entity.CandidatoDocumento;
import br.com.callcenter.modulorecrutamento.domain.entity.TipoDocumentoCandidato;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidatoDocumentoRepository extends JpaRepository<CandidatoDocumento, UUID> {
    List<CandidatoDocumento> findByCandidatoIdOrderByCreatedAtDesc(UUID candidatoId);
    List<CandidatoDocumento> findByCandidatoIdAndTipoOrderByVersaoDesc(UUID candidatoId, TipoDocumentoCandidato tipo);
    Optional<CandidatoDocumento> findFirstByCandidatoIdAndTipoAndAtivoTrueOrderByVersaoDesc(UUID candidatoId, TipoDocumentoCandidato tipo);
}
