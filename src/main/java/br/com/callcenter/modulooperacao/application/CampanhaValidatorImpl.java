package br.com.callcenter.modulooperacao.application;

import br.com.callcenter.core.application.CampanhaValidator;
import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import br.com.callcenter.modulooperacao.domain.repository.CampanhaRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CampanhaValidatorImpl implements CampanhaValidator {

    private final CampanhaRepository campanhaRepository;

    @Override
    public boolean existe(UUID campanhaId) {
        return campanhaId != null && campanhaRepository.existsById(campanhaId);
    }

    @Override
    public boolean estaAtiva(UUID campanhaId) {
        return campanhaId != null && campanhaRepository.findById(campanhaId)
                .map(campanha -> campanha.getStatus() == Campanha.StatusCampanha.ATIVA)
                .orElse(false);
    }

    @Override
    public boolean existePorContrato(UUID contratoId) {
        return contratoId != null && campanhaRepository.countByContratoId(contratoId) > 0;
    }
}
