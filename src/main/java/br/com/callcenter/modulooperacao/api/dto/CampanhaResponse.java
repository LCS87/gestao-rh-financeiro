package br.com.callcenter.modulooperacao.api.dto;

import br.com.callcenter.modulooperacao.domain.entity.Campanha;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CampanhaResponse(
        UUID id,
        UUID contratoId,
        String contratoNumero,
        UUID clienteId,
        String clienteNome,
        String nome,
        String descricao,
        Campanha.StatusCampanha status,
        LocalDate dataInicio,
        LocalDate dataFim,
        BigDecimal metaVendasMensal,
        long equipesAlocadas
) {
}
