package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.FeriasDto;
import br.com.callcenter.modulorh.domain.entity.Ferias;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.FeriasRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeriasServiceTest {

    @Mock private FeriasRepository feriasRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private FeriasService service;

    @Test
    void deveCrud() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Ferias ferias = Ferias.builder().id(id).funcionarioId(funcId).dataInicio(LocalDate.now()).dataFim(LocalDate.now().plusDays(10)).dias(10).tipo(Ferias.TipoFerias.INTEGRAL).status(Ferias.StatusFerias.AGENDADA).build();

        when(feriasRepository.findAll()).thenReturn(List.of(ferias));
        when(feriasRepository.findById(id)).thenReturn(Optional.of(ferias));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        when(feriasRepository.findByFuncionarioIdOrderByDataInicioDesc(funcId)).thenReturn(List.of(ferias));
        when(feriasRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        assertEquals(1, service.listarTodas().size());
        assertEquals(1, service.listarPorFuncionario(funcId).size());
        assertEquals(id, service.buscarPorId(id).getId());

        FeriasDto dto = new FeriasDto();
        dto.setFuncionarioId(funcId);
        dto.setDataInicio(LocalDate.now());
        dto.setDataFim(LocalDate.now().plusDays(15));
        dto.setDias(15);
        dto.setTipo(Ferias.TipoFerias.INTEGRAL);
        dto.setStatus(Ferias.StatusFerias.AGENDADA);
        dto.setObservacoes("obs");

        assertEquals(15, service.criar(dto).getDias());
        assertEquals(15, service.atualizar(id, dto).getDias());

        service.deletar(id);
        verify(feriasRepository).delete(ferias);
    }

    @Test
    void deveLancarQuandoFuncionarioNaoEncontrado() {
        UUID funcId = UUID.randomUUID();
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.listarPorFuncionario(funcId));
    }
}
