package br.com.callcenter.modulosst.application;

import br.com.callcenter.core.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SstAsoVigenciaValidatorTest {

    @Test
    void deveBloquearQuandoFlagAtiva() {
        SstService sstService = mock(SstService.class);
        SstAsoVigenciaValidator validator = new SstAsoVigenciaValidator(sstService);
        ReflectionTestUtils.setField(validator, "bloquearAsoVencido", true);

        UUID funcionarioId = UUID.randomUUID();
        doThrow(new BusinessException("ASO vencido")).when(sstService).validarAsoVigente(funcionarioId);

        assertThrows(BusinessException.class, () -> validator.validarPodeTrabalhar(funcionarioId));
        verify(sstService).validarAsoVigente(funcionarioId);
    }

    @Test
    void naoDeveBloquearQuandoFlagDesligada() {
        SstService sstService = mock(SstService.class);
        SstAsoVigenciaValidator validator = new SstAsoVigenciaValidator(sstService);
        ReflectionTestUtils.setField(validator, "bloquearAsoVencido", false);

        validator.validarPodeTrabalhar(UUID.randomUUID());

        verifyNoInteractions(sstService);
    }
}
