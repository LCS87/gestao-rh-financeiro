package br.com.callcenter.moduloqualidade.domain.repository;
import br.com.callcenter.moduloqualidade.domain.entity.TreinamentoParticipante; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface TreinamentoParticipanteRepository extends JpaRepository<TreinamentoParticipante, UUID> {
    List<TreinamentoParticipante> findByTreinamentoId(UUID treinamentoId);
    List<TreinamentoParticipante> findByFuncionarioId(UUID funcionarioId);
    Optional<TreinamentoParticipante> findByTreinamentoIdAndFuncionarioId(UUID treinamentoId, UUID funcionarioId);
}
