package br.com.callcenter.moduloclientes.domain.repository;

import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

    Optional<Cliente> findByCnpj(String cnpj);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, UUID id);

    long countByStatus(Cliente.StatusCliente status);

    List<Cliente> findAllByOrderByRazaoSocialAsc();
}
