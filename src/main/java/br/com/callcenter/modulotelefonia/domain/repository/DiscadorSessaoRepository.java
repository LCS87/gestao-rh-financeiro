package br.com.callcenter.modulotelefonia.domain.repository;
import br.com.callcenter.modulotelefonia.domain.entity.DiscadorSessao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime; import java.util.*;
public interface DiscadorSessaoRepository extends JpaRepository<DiscadorSessao, UUID> {
    Optional<DiscadorSessao> findBySourceAndExternalId(String source, String externalId);
    List<DiscadorSessao> findByLoginAtBetweenOrderByLoginAtDesc(LocalDateTime inicio, LocalDateTime fim);
}
