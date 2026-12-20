package br.com.callcenter.moduloqualidade.domain.repository;
import br.com.callcenter.moduloqualidade.domain.entity.MonitoriaQualidade; import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate; import java.util.*;
public interface MonitoriaQualidadeRepository extends JpaRepository<MonitoriaQualidade, UUID> {
    List<MonitoriaQualidade> findByFuncionarioIdOrderByDataAvaliacaoDesc(UUID funcionarioId);
    List<MonitoriaQualidade> findByDataAvaliacaoBetweenOrderByDataAvaliacaoDesc(LocalDate inicio, LocalDate fim);
}
