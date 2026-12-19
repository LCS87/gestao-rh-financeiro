package br.com.callcenter.modulofinanceiro.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.modulofinanceiro.domain.entity.ParametroFolha;
import br.com.callcenter.modulofinanceiro.domain.entity.ParametroFolhaValor;
import br.com.callcenter.modulofinanceiro.domain.entity.TipoParametroFolha;
import br.com.callcenter.modulofinanceiro.infrastructure.repository.ParametroFolhaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParametroFolhaService {

    private final ParametroFolhaRepository repository;

    public ParametroFolhaService(ParametroFolhaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public TabelaFolha buscarVigente(TipoParametroFolha tipo, LocalDate data) {
        List<ParametroFolha> encontrados = repository.buscarVigentes(tipo, data);
        if (encontrados.isEmpty()) {
            throw new BusinessException(
                    "Tabela " + tipo + " sem parâmetros vigentes em " + data + ". Atualize os parâmetros da folha.");
        }

        ParametroFolha parametro = encontrados.get(0);
        return new TabelaFolha(
                parametro.getTipo(),
                parametro.getVigenciaInicio(),
                parametro.getVigenciaFim(),
                parametro.getFaixas().stream()
                        .map(faixa -> new TabelaFolha.Faixa(
                                faixa.getLimiteInferior(),
                                faixa.getLimiteSuperior(),
                                faixa.getAliquota(),
                                faixa.getDeducao()))
                        .toList(),
                parametro.getValores().stream()
                        .collect(Collectors.toMap(ParametroFolhaValor::getNome, ParametroFolhaValor::getValor)));
    }
}
