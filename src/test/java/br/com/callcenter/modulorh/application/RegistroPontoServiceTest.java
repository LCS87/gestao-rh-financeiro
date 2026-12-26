package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.RegistroPontoDto;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.domain.entity.RegistroPonto;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import br.com.callcenter.modulorh.infrastructure.repository.RegistroPontoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistroPontoServiceTest {

    @Mock private RegistroPontoRepository registroPontoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private ObjectProvider<br.com.callcenter.core.sst.AsoVigenciaValidator> asoValidatorProvider;
    private RegistroPontoService service;

    @BeforeEach
    void setUp() {
        when(asoValidatorProvider.getIfAvailable()).thenReturn(null);
        service = new RegistroPontoService(registroPontoRepository, funcionarioRepository, asoValidatorProvider);
    }

    @Test
    void deveListarPorFuncionarioEPeriodo() {
        UUID funcId = UUID.randomUUID();
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        when(registroPontoRepository.findByFuncionarioIdAndDataBetweenOrderByData(any(), any(), any())).thenReturn(List.of(new RegistroPonto()));

        assertEquals(1, service.listarPorFuncionarioEPeriodo(funcId, LocalDate.now(), LocalDate.now()).size());
    }

    @Test
    void deveRegistrarEntradaESaidaEIntervalo() {
        UUID funcId = UUID.randomUUID();
        LocalDate data = LocalDate.of(2026, 12, 20);
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        when(registroPontoRepository.findByFuncionarioIdAndData(funcId, data)).thenReturn(Optional.empty());
        when(registroPontoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        RegistroPonto entrada = service.registrarEntrada(funcId, data);
        assertEquals(funcId, entrada.getFuncionarioId());
        assertNotNull(entrada.getHoraEntrada());

        RegistroPonto existente = new RegistroPonto();
        existente.setFuncionarioId(funcId);
        existente.setData(data);
        existente.setHoraEntrada(LocalTime.of(8, 0));
        when(registroPontoRepository.findByFuncionarioIdAndData(funcId, data)).thenReturn(Optional.of(existente));

        RegistroPonto saida = service.registrarSaida(funcId, data);
        assertNotNull(saida.getHoraSaida());

        RegistroPonto intervaloInicio = service.registrarIntervalo(funcId, data, true);
        assertNotNull(intervaloInicio.getHoraIntervaloInicio());
        RegistroPonto intervaloFim = service.registrarIntervalo(funcId, data, false);
        assertNotNull(intervaloFim.getHoraIntervaloFim());
    }

    @Test
    void naoDeveDuplicarEntrada() {
        UUID funcId = UUID.randomUUID();
        LocalDate data = LocalDate.now();
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        when(registroPontoRepository.findByFuncionarioIdAndData(funcId, data)).thenReturn(Optional.of(new RegistroPonto()));
        assertThrows(BusinessException.class, () -> service.registrarEntrada(funcId, data));
    }

    @Test
    void deveSalvarCompletoEAjustar() {
        UUID funcId = UUID.randomUUID();
        LocalDate data = LocalDate.of(2026, 12, 20);
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        when(registroPontoRepository.findByFuncionarioIdAndData(funcId, data)).thenReturn(Optional.empty());
        when(registroPontoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        RegistroPontoDto dto = new RegistroPontoDto();
        dto.setFuncionarioId(funcId);
        dto.setData(data);
        dto.setHoraEntrada(LocalTime.of(8, 0));
        dto.setHoraSaida(LocalTime.of(17, 0));
        dto.setObservacoes("ok");

        RegistroPonto salvo = service.salvarCompleto(dto);
        assertEquals(LocalTime.of(8, 0), salvo.getHoraEntrada());

        RegistroPonto existente = new RegistroPonto();
        existente.setId(UUID.randomUUID());
        assertSame(existente, service.salvarCompletoParaAjuste(existente));

        RegistroPonto semId = new RegistroPonto();
        assertThrows(BusinessException.class, () -> service.salvarCompletoParaAjuste(semId));
    }

    @Test
    void deveBuscarOpcionalENome() {
        UUID funcId = UUID.randomUUID();
        when(registroPontoRepository.findByFuncionarioIdAndData(funcId, LocalDate.now())).thenReturn(Optional.empty());
        assertNull(service.buscarOpcionalPorFuncionarioEData(funcId, LocalDate.now()));

        Funcionario f = new Funcionario();
        f.setNome("Ana");
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(f));
        assertEquals("Ana", service.nomeFuncionario(funcId));
    }
}
