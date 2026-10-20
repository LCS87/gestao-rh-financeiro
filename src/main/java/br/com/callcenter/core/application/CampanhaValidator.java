package br.com.callcenter.core.application;

import java.util.UUID;

/**
 * Contrato mínimo para que outros módulos validem vínculos com campanhas sem
 * depender diretamente do módulo de operação.
 */
public interface CampanhaValidator {

    boolean existe(UUID campanhaId);

    boolean estaAtiva(UUID campanhaId);

    boolean existePorContrato(UUID contratoId);
}
