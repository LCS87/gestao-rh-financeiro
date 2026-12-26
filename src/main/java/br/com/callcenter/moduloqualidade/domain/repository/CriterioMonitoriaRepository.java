package br.com.callcenter.moduloqualidade.domain.repository;
import br.com.callcenter.moduloqualidade.domain.entity.CriterioMonitoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.UUID;
public interface CriterioMonitoriaRepository extends JpaRepository<CriterioMonitoria, UUID> {
    List<CriterioMonitoria> findByAtivoTrueOrderByOrdemAscNomeAsc();
    List<CriterioMonitoria> findAllByOrderByOrdemAscNomeAsc();
}
