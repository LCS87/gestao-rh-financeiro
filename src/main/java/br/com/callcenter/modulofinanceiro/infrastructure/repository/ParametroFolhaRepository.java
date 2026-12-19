package br.com.callcenter.modulofinanceiro.infrastructure.repository;

import br.com.callcenter.modulofinanceiro.domain.entity.ParametroFolha;
import br.com.callcenter.modulofinanceiro.domain.entity.TipoParametroFolha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ParametroFolhaRepository extends JpaRepository<ParametroFolha, Long> {

    @Query("""
            select p from ParametroFolha p
            where p.tipo = :tipo
              and p.vigenciaInicio <= :data
              and (p.vigenciaFim is null or p.vigenciaFim >= :data)
            order by p.vigenciaInicio desc
            """)
    List<ParametroFolha> buscarVigentes(@Param("tipo") TipoParametroFolha tipo, @Param("data") LocalDate data);
}
