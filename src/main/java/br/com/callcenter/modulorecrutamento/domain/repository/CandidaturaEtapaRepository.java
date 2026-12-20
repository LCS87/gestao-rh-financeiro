package br.com.callcenter.modulorecrutamento.domain.repository;

import br.com.callcenter.modulorecrutamento.domain.entity.CandidaturaEtapa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CandidaturaEtapaRepository extends JpaRepository<CandidaturaEtapa, UUID> {
    List<CandidaturaEtapa> findByCandidaturaIdOrderByOrdemAsc(UUID candidaturaId);
    void deleteByCandidaturaId(UUID candidaturaId);
}
