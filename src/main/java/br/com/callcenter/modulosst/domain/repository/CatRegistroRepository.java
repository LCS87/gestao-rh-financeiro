package br.com.callcenter.modulosst.domain.repository;
import br.com.callcenter.modulosst.domain.entity.CatRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CatRegistroRepository extends JpaRepository<CatRegistro, UUID> {
    List<CatRegistro> findByFuncionarioIdOrderByDataAcidenteDesc(UUID funcionarioId);
}
