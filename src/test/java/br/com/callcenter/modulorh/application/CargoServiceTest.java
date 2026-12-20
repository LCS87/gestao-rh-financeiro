package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.CargoDto;
import br.com.callcenter.modulorh.domain.entity.Cargo;
import br.com.callcenter.modulorh.infrastructure.repository.CargoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CargoServiceTest {

    @Mock private CargoRepository repo;
    @InjectMocks private CargoService service;

    @Test
    void deveCrud() {
        UUID id = UUID.randomUUID();
        Cargo cargo = Cargo.builder().id(id).nome("Dev").descricao("d").salarioBase(1000.0).build();
        when(repo.findAll()).thenReturn(List.of(cargo));
        when(repo.findById(id)).thenReturn(Optional.of(cargo));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        assertEquals(1, service.listarTodos().size());
        assertEquals("Dev", service.buscarPorId(id).getNome());

        CargoDto dto = new CargoDto();
        dto.setNome("Analista");
        dto.setDescricao("desc");
        dto.setSalarioBase(2000.0);

        Cargo criado = service.criar(dto);
        assertEquals("Analista", criado.getNome());

        Cargo atualizado = service.atualizar(id, dto);
        assertEquals("Analista", atualizado.getNome());

        service.deletar(id);
        verify(repo).delete(cargo);
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        when(repo.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(UUID.randomUUID()));
    }
}
