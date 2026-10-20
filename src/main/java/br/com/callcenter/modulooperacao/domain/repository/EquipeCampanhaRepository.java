package br.com.callcenter.modulooperacao.domain.repository;

import br.com.callcenter.modulooperacao.domain.entity.EquipeCampanha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EquipeCampanhaRepository extends JpaRepository<EquipeCampanha, UUID> {

    List<EquipeCampanha> findByCampanhaId(UUID campanhaId);

    List<EquipeCampanha> findByEquipeId(UUID equipeId);

    Optional<EquipeCampanha> findByCampanhaIdAndEquipeId(UUID campanhaId, UUID equipeId);

    boolean existsByCampanhaIdAndEquipeId(UUID campanhaId, UUID equipeId);

    void deleteByCampanhaIdAndEquipeId(UUID campanhaId, UUID equipeId);

    void deleteByCampanhaId(UUID campanhaId);

    void deleteByEquipeId(UUID equipeId);

    long countByCampanhaId(UUID campanhaId);

    long countByEquipeId(UUID equipeId);
}
