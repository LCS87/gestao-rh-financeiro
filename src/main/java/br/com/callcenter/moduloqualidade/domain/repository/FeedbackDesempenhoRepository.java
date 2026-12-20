package br.com.callcenter.moduloqualidade.domain.repository;
import br.com.callcenter.moduloqualidade.domain.entity.FeedbackDesempenho; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface FeedbackDesempenhoRepository extends JpaRepository<FeedbackDesempenho, UUID> {
    List<FeedbackDesempenho> findByFuncionarioIdOrderByDataFeedbackDesc(UUID funcionarioId);
}
