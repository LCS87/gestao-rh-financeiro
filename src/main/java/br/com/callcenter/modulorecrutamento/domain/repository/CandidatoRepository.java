package br.com.callcenter.modulorecrutamento.domain.repository;

import br.com.callcenter.modulorecrutamento.domain.entity.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidatoRepository extends JpaRepository<Candidato, UUID> {
    Optional<Candidato> findByCpfHash(String cpfHash);
    List<Candidato> findByBancoTalentosTrue();
    List<Candidato> findByAnonimizadoEmIsNullAndBancoTalentosFalseAndCreatedAtBefore(LocalDateTime limite);
}
