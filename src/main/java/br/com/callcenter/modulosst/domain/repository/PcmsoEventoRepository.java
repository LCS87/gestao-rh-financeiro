package br.com.callcenter.modulosst.domain.repository;
import br.com.callcenter.modulosst.domain.entity.PcmsoEvento;
import br.com.callcenter.modulosst.domain.entity.StatusPcmsoEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate; import java.util.*;
public interface PcmsoEventoRepository extends JpaRepository<PcmsoEvento, UUID> {
    List<PcmsoEvento> findByDataPrevistaBetweenOrderByDataPrevistaAsc(LocalDate inicio, LocalDate fim);
    List<PcmsoEvento> findByStatusOrderByDataPrevistaAsc(StatusPcmsoEvento status);
}
