package br.com.callcenter.modulotelefonia.domain.repository;
import br.com.callcenter.modulotelefonia.domain.entity.DiscadorPausa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime; import java.util.*;
public interface DiscadorPausaRepository extends JpaRepository<DiscadorPausa, UUID> {
    Optional<DiscadorPausa> findBySourceAndExternalId(String source, String externalId);
    List<DiscadorPausa> findByInicioAtBetweenOrderByInicioAtDesc(LocalDateTime inicio, LocalDateTime fim);
}
