package br.com.callcenter.modulosst.application;

import br.com.callcenter.core.sst.AsoVigenciaValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SstAsoVigenciaValidator implements AsoVigenciaValidator {

    private final SstService sstService;

    @Value("${app.sst.bloquear-aso-vencido:false}")
    private boolean bloquearAsoVencido;

    @Override
    public void validarPodeTrabalhar(UUID funcionarioId) {
        if (!bloquearAsoVencido || funcionarioId == null) {
            return;
        }
        sstService.validarAsoVigente(funcionarioId);
    }
}
