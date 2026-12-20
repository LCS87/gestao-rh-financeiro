package br.com.callcenter.modulosst.domain.repository;
import br.com.callcenter.modulosst.domain.entity.ExameAso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate; import java.util.*;
public interface ExameAsoRepository extends JpaRepository<ExameAso, UUID> {
    List<ExameAso> findByFuncionarioIdOrderByDataExameDesc(UUID funcionarioId);
    List<ExameAso> findByDataVencimentoBetweenOrderByDataVencimentoAsc(LocalDate inicio, LocalDate fim);
    Optional<ExameAso> findFirstByFuncionarioIdOrderByDataExameDesc(UUID funcionarioId);
}
