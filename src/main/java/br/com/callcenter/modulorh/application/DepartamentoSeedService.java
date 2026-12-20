package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.config.DepartamentoSeedPort;
import br.com.callcenter.modulorh.domain.entity.Departamento;
import br.com.callcenter.modulorh.infrastructure.repository.DepartamentoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Garante os departamentos padrão no primeiro uso do sistema.
 */
@Component
@Slf4j
public class DepartamentoSeedService implements DepartamentoSeedPort {

    private static final List<String> DEPARTAMENTOS_PADRAO = List.of(
            "Comercial", "TI", "BKO", "Renovação", "Pos-Venda",
            "Auditoria", "RH", "Financeiro", "Logistica");

    private final DepartamentoRepository departamentoRepository;

    public DepartamentoSeedService(DepartamentoRepository departamentoRepository) {
        this.departamentoRepository = departamentoRepository;
    }

    @Override
    public void semearDepartamentosPadrao() {
        for (String nome : DEPARTAMENTOS_PADRAO) {
            if (departamentoRepository.findByNome(nome).isEmpty()) {
                Departamento departamento = new Departamento();
                departamento.setNome(nome);
                departamento.setDescricao("Departamento de " + nome);
                departamentoRepository.save(departamento);
                log.info("Departamento '{}' criado", nome);
            }
        }
    }
}
