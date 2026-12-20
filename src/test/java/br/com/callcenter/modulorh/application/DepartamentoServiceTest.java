package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.DepartamentoDto;
import br.com.callcenter.modulorh.domain.entity.Departamento;
import br.com.callcenter.modulorh.infrastructure.repository.DepartamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartamentoServiceTest {

    @Mock private DepartamentoRepository repo;
    @InjectMocks private DepartamentoService service;

    @Test
    void deveCrud() {
        UUID id = UUID.randomUUID();
        Departamento dep = Departamento.builder().id(id).nome("TI").descricao("d").build();
        when(repo.findAll()).thenReturn(List.of(dep));
        when(repo.findById(id)).thenReturn(Optional.of(dep));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        assertEquals(1, service.listarTodos().size());
        assertEquals("TI", service.buscarPorId(id).getNome());

        DepartamentoDto dto = new DepartamentoDto();
        dto.setNome("RH");
        dto.setDescricao("desc");
        assertEquals("RH", service.criar(dto).getNome());
        assertEquals("RH", service.atualizar(id, dto).getNome());

        service.deletar(id);
        verify(repo).delete(dep);
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        when(repo.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(UUID.randomUUID()));
    }
}
