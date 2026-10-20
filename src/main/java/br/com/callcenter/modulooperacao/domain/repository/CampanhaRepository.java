package br.com.callcenter.modulooperacao.domain.repository;

import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CampanhaRepository extends JpaRepository<Campanha, UUID> {

    List<Campanha> findAllByOrderByNomeAsc();

    List<Campanha> findByContratoIdOrderByNomeAsc(UUID contratoId);

    List<Campanha> findByStatus(Campanha.StatusCampanha status);

    long countByStatus(Campanha.StatusCampanha status);

    long countByContratoId(UUID contratoId);
}
