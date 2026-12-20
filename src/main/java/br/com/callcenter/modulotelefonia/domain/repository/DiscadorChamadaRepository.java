package br.com.callcenter.modulotelefonia.domain.repository;
import br.com.callcenter.modulotelefonia.domain.entity.DiscadorChamada;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime; import java.util.*;
public interface DiscadorChamadaRepository extends JpaRepository<DiscadorChamada, UUID> {
    Optional<DiscadorChamada> findBySourceAndExternalId(String source, String externalId);
    List<DiscadorChamada> findByInicioAtBetweenOrderByInicioAtDesc(LocalDateTime inicio, LocalDateTime fim);
}
