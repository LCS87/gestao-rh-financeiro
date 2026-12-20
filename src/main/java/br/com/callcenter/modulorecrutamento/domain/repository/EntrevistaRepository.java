package br.com.callcenter.modulorecrutamento.domain.repository;

import br.com.callcenter.modulorecrutamento.domain.entity.Entrevista;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EntrevistaRepository extends JpaRepository<Entrevista, UUID> {
    List<Entrevista> findByCandidaturaIdOrderByDataHoraDesc(UUID candidaturaId);
}
