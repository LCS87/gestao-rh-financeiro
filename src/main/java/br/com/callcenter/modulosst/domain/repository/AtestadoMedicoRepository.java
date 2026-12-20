package br.com.callcenter.modulosst.domain.repository;
import br.com.callcenter.modulosst.domain.entity.AtestadoMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate; import java.util.*;
public interface AtestadoMedicoRepository extends JpaRepository<AtestadoMedico, UUID> {
    List<AtestadoMedico> findByFuncionarioIdOrderByDataInicioDesc(UUID funcionarioId);
    List<AtestadoMedico> findByDataInicioBetweenOrderByDataInicioDesc(LocalDate inicio, LocalDate fim);
}
