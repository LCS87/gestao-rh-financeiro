package br.com.callcenter.modulotelefonia.domain.repository;
import br.com.callcenter.modulotelefonia.domain.entity.DiscadorAgenteFuncionario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface DiscadorAgenteFuncionarioRepository extends JpaRepository<DiscadorAgenteFuncionario, UUID> {
    Optional<DiscadorAgenteFuncionario> findBySourceAndAgentId(String source, String agentId);
    List<DiscadorAgenteFuncionario> findByFuncionarioIdAndAtivoTrue(UUID funcionarioId);
}
