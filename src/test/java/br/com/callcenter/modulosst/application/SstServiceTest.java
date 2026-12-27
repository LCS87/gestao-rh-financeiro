package br.com.callcenter.modulosst.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulosst.api.dto.AsoStatusResponse;
import br.com.callcenter.modulosst.domain.entity.ExameAso;
import br.com.callcenter.modulosst.domain.entity.ResultadoAso;
import br.com.callcenter.modulosst.domain.entity.TipoExameAso;
import br.com.callcenter.modulosst.domain.repository.*;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SstServiceTest {

    @Mock private ExameAsoRepository asoRepository;
    @Mock private AtestadoMedicoRepository atestadoRepository;
    @Mock private CatRegistroRepository catRepository;
    @Mock private PcmsoEventoRepository pcmsoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;

    private SstService service;
    private UUID funcionarioId;

    @BeforeEach
    void setUp() {
        service = new SstService(asoRepository, atestadoRepository, catRepository, pcmsoRepository, funcionarioRepository);
        funcionarioId = UUID.randomUUID();
    }

    private ExameAso aso(ResultadoAso resultado, LocalDate vencimento) {
        ExameAso a = new ExameAso();
        a.setFuncionarioId(funcionarioId);
        a.setTipoExame(TipoExameAso.PERIODICO);
        a.setResultado(resultado);
        a.setDataVencimento(vencimento);
        a.setDataExame(LocalDate.now().minusMonths(1));
        return a;
    }

    @Test
    void statusAso_funcionarioInexistente_lancaResourceNotFound() {
        when(funcionarioRepository.findById(funcionarioId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.statusAso(funcionarioId));
    }

    @Test
    void statusAso_semAso_retornaNaoVigente() {
        when(funcionarioRepository.findById(funcionarioId)).thenReturn(Optional.of(new Funcionario()));
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId)).thenReturn(Optional.empty());

        AsoStatusResponse r = service.statusAso(funcionarioId);

        assertFalse(r.possuiAso());
        assertFalse(r.vigente());
        assertFalse(r.inapto());
        assertFalse(r.vencido());
        assertEquals("Funcionário sem ASO registrado", r.mensagem());
    }

    @Test
    void statusAso_vigente() {
        when(funcionarioRepository.findById(funcionarioId)).thenReturn(Optional.of(new Funcionario()));
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId))
                .thenReturn(Optional.of(aso(ResultadoAso.APTO, LocalDate.now().plusDays(10))));

        AsoStatusResponse r = service.statusAso(funcionarioId);

        assertTrue(r.possuiAso());
        assertTrue(r.vigente());
        assertFalse(r.inapto());
        assertFalse(r.vencido());
        assertEquals("ASO vigente", r.mensagem());
    }

    @Test
    void statusAso_inapto() {
        when(funcionarioRepository.findById(funcionarioId)).thenReturn(Optional.of(new Funcionario()));
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId))
                .thenReturn(Optional.of(aso(ResultadoAso.INAPTO, LocalDate.now().plusDays(10))));

        AsoStatusResponse r = service.statusAso(funcionarioId);

        assertTrue(r.possuiAso());
        assertFalse(r.vigente());
        assertTrue(r.inapto());
        assertEquals("ASO inapto", r.mensagem());
    }

    @Test
    void statusAso_vencido() {
        when(funcionarioRepository.findById(funcionarioId)).thenReturn(Optional.of(new Funcionario()));
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId))
                .thenReturn(Optional.of(aso(ResultadoAso.APTO, LocalDate.now().minusDays(1))));

        AsoStatusResponse r = service.statusAso(funcionarioId);

        assertTrue(r.possuiAso());
        assertFalse(r.vigente());
        assertTrue(r.vencido());
        assertEquals("ASO vencido", r.mensagem());
    }

    @Test
    void validarAsoVigente_semAso_lancaBusiness() {
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId)).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class, () -> service.validarAsoVigente(funcionarioId));
        assertTrue(ex.getMessage().contains("sem ASO"));
    }

    @Test
    void validarAsoVigente_inapto_lancaBusiness() {
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId))
                .thenReturn(Optional.of(aso(ResultadoAso.INAPTO, LocalDate.now().plusDays(5))));
        BusinessException ex = assertThrows(BusinessException.class, () -> service.validarAsoVigente(funcionarioId));
        assertTrue(ex.getMessage().contains("inapto"));
    }

    @Test
    void validarAsoVigente_vencido_lancaBusiness() {
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId))
                .thenReturn(Optional.of(aso(ResultadoAso.APTO, LocalDate.now().minusDays(1))));
        BusinessException ex = assertThrows(BusinessException.class, () -> service.validarAsoVigente(funcionarioId));
        assertTrue(ex.getMessage().contains("vencido"));
    }

    @Test
    void validarAsoVigente_ok_naoLanca() {
        when(asoRepository.findFirstByFuncionarioIdOrderByDataExameDesc(funcionarioId))
                .thenReturn(Optional.of(aso(ResultadoAso.APTO_COM_RESTRICAO, LocalDate.now().plusDays(5))));
        assertDoesNotThrow(() -> service.validarAsoVigente(funcionarioId));
    }
}

