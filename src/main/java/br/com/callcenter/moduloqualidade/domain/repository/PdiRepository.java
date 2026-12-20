package br.com.callcenter.moduloqualidade.domain.repository;
import br.com.callcenter.moduloqualidade.domain.entity.Pdi; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PdiRepository extends JpaRepository<Pdi, UUID> {
    List<Pdi> findByFuncionarioIdOrderByDataInicioDesc(UUID funcionarioId);
}
