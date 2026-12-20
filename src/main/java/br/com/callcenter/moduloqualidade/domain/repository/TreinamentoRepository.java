package br.com.callcenter.moduloqualidade.domain.repository;
import br.com.callcenter.moduloqualidade.domain.entity.Treinamento; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface TreinamentoRepository extends JpaRepository<Treinamento, UUID> {}
