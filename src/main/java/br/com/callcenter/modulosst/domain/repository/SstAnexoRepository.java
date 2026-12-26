package br.com.callcenter.modulosst.domain.repository;
import br.com.callcenter.modulosst.domain.entity.SstAnexo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.UUID;
public interface SstAnexoRepository extends JpaRepository<SstAnexo, UUID> {
    List<SstAnexo> findByReferenciaTipoAndReferenciaIdOrderByCreatedAtDesc(String referenciaTipo, UUID referenciaId);
}
