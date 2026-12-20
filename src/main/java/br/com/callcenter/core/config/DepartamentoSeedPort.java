package br.com.callcenter.core.config;

/**
 * Porta para o seed de departamentos padrão, implementada pelo módulo de RH.
 * Mantém o núcleo ({@code core}) independente dos módulos de negócio.
 */
public interface DepartamentoSeedPort {

    void semearDepartamentosPadrao();
}
