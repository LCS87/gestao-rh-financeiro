package br.com.callcenter.modulorecrutamento.domain.repository;

import br.com.callcenter.modulorecrutamento.domain.entity.Vaga;
import br.com.callcenter.modulorecrutamento.domain.entity.VagaStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VagaRepository extends JpaRepository<Vaga, UUID> {
    List<Vaga> findByStatus(VagaStatus status);
}
