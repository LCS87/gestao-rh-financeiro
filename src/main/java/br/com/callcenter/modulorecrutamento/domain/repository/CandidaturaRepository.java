package br.com.callcenter.modulorecrutamento.domain.repository;

import br.com.callcenter.modulorecrutamento.domain.entity.Candidatura;
import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidaturaRepository extends JpaRepository<Candidatura, UUID> {
    List<Candidatura> findByVagaId(UUID vagaId);
    List<Candidatura> findByCandidatoId(UUID candidatoId);
    List<Candidatura> findByStatus(CandidaturaStatus status);
    Optional<Candidatura> findByVagaIdAndCandidatoId(UUID vagaId, UUID candidatoId);

    @Query("select c.status, count(c) from Candidatura c where c.vagaId = :vagaId group by c.status")
    List<Object[]> contarPorStatusDaVaga(@Param("vagaId") UUID vagaId);

    @Query("select c.status, count(c) from Candidatura c group by c.status")
    List<Object[]> contarPorStatus();
}
