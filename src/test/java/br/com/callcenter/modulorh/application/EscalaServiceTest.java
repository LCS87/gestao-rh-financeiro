package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.EscalaDto;
import br.com.callcenter.modulorh.domain.entity.Escala;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.EscalaRepository;
import br.com.callcenter.modulorh.infrastructure.repository.FuncionarioRepository;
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
class EscalaServiceTest {

    @Mock private EscalaRepository escalaRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private EscalaService service;

    @Test
    void deveCrud() {
        UUID id = UUID.randomUUID();
        Escala escala = Escala.builder().id(id).nome("6x1").tipo(Escala.TipoEscala.C6X1).descricao("d").horasSemanais(44.0).build();
        when(escalaRepository.findAll()).thenReturn(List.of(escala));
        when(escalaRepository.findById(id)).thenReturn(Optional.of(escala));
        when(escalaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        assertEquals(1, service.listarTodas().size());
        assertEquals("6x1", service.buscarPorId(id).getNome());

        EscalaDto dto = new EscalaDto();
        dto.setNome("5x2");
        dto.setTipo(Escala.TipoEscala.C12X36);
        dto.setDescricao("desc");
        dto.setHorasSemanais(40.0);

        assertEquals("5x2", service.criar(dto).getNome());
        assertEquals("5x2", service.atualizar(id, dto).getNome());

        service.deletar(id);
        verify(escalaRepository).delete(escala);
    }

    @Test
    void deveVincularFuncionariosEmLote() {
        UUID escalaId = UUID.randomUUID();
        UUID f1 = UUID.randomUUID();
        UUID f2 = UUID.randomUUID();
        Escala escala = Escala.builder().id(escalaId).nome("6x1").build();
        Funcionario func = new Funcionario();
        func.setId(f1);

        when(escalaRepository.findById(escalaId)).thenReturn(Optional.of(escala));
        when(funcionarioRepository.findById(f1)).thenReturn(Optional.of(func));
        when(funcionarioRepository.findById(f2)).thenReturn(Optional.empty());
        when(funcionarioRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        int atualizados = service.vincularFuncionariosEmLote(escalaId, List.of(f1, f2));

        assertEquals(1, atualizados);
        assertEquals(escalaId, func.getEscalaId());
    }

    @Test
    void deveLancarQuandoEscalaNaoEncontrada() {
        when(escalaRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(UUID.randomUUID()));
    }
}
