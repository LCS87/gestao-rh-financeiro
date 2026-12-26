package br.com.callcenter.core.sst;

import java.util.UUID;

/** Porta para bloqueio por ASO vencido/inapto sem acoplar modulorh ao modulosst. */
public interface AsoVigenciaValidator {
    void validarPodeTrabalhar(UUID funcionarioId);
}
