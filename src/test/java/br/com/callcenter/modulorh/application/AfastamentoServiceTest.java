package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.AfastamentoDto;
import br.com.callcenter.modulorh.domain.entity.Afastamento;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.AfastamentoRepository;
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
class AfastamentoServiceTest {

    @Mock private AfastamentoRepository repo;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private AfastamentoService service;

    @Test
    void deveCrud() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Afastamento a = Afastamento.builder().id(id).funcionarioId(funcId).dataInicio(LocalDate.now()).tipo(Afastamento.TipoAfastamento.LICENCA_MEDICA).motivo("m").build();

        when(repo.findAll()).thenReturn(List.of(a));
        when(repo.findById(id)).thenReturn(Optional.of(a));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        when(repo.findByFuncionarioIdOrderByDataInicioDesc(funcId)).thenReturn(List.of(a));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        assertEquals(1, service.listarTodos().size());
        assertEquals(1, service.listarPorFuncionario(funcId).size());
        assertEquals(id, service.buscarPorId(id).getId());

        AfastamentoDto dto = new AfastamentoDto();
        dto.setFuncionarioId(funcId);
        dto.setDataInicio(LocalDate.now());
        dto.setDataFim(LocalDate.now().plusDays(2));
        dto.setTipo(Afastamento.TipoAfastamento.LICENCA_MEDICA);
        dto.setMotivo("motivo");
        dto.setObservacoes("obs");

        assertEquals("motivo", service.criar(dto).getMotivo());
        assertEquals("motivo", service.atualizar(id, dto).getMotivo());

        service.deletar(id);
        verify(repo).delete(a);
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        when(repo.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(UUID.randomUUID()));
    }
}
