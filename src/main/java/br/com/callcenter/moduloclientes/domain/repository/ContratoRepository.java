package br.com.callcenter.moduloclientes.domain.repository;

import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContratoRepository extends JpaRepository<Contrato, UUID> {

    List<Contrato> findAllByOrderByDataInicioDesc();

    List<Contrato> findByClienteIdOrderByDataInicioDesc(UUID clienteId);

    List<Contrato> findByStatus(Contrato.StatusContrato status);

    Optional<Contrato> findByNumero(String numero);

    boolean existsByNumero(String numero);

    boolean existsByNumeroAndIdNot(String numero, UUID id);

    boolean existsByClienteId(UUID clienteId);

    long countByStatus(Contrato.StatusContrato status);
}
