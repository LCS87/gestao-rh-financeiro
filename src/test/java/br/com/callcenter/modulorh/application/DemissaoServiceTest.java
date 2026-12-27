package br.com.callcenter.modulorh.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.modulorh.api.dto.DemissaoDto;
import br.com.callcenter.modulorh.domain.entity.Demissao;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.DemissaoRepository;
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
class DemissaoServiceTest {

    @Mock private DemissaoRepository demissaoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @Mock private CalculoRescisaoService calculoRescisaoService;
    @InjectMocks private DemissaoService service;

    @Test
    void deveListarEBuscar() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Demissao d = Demissao.builder().id(id).funcionarioId(funcId).status(Demissao.StatusDemissao.INICIADA).build();
        when(demissaoRepository.findAll()).thenReturn(List.of(d));
        when(demissaoRepository.findById(id)).thenReturn(Optional.of(d));
        when(demissaoRepository.findByFuncionarioId(funcId)).thenReturn(Optional.of(d));

        assertEquals(1, service.listarTodas().size());
        assertEquals(id, service.buscarPorId(id).getId());
        assertEquals(id, service.buscarPorFuncionarioId(funcId).getId());
    }

    @Test
    void deveCriarDemissao() {
        UUID funcId = UUID.randomUUID();
        Funcionario funcionario = new Funcionario();
        funcionario.setId(funcId);
        funcionario.setStatus(Funcionario.StatusFuncionario.ATIVO);

        DemissaoDto dto = new DemissaoDto();
        dto.setFuncionarioId(funcId);
        dto.setDataDemissao(LocalDate.now());
        dto.setTipoDemissao(Demissao.TipoDemissao.SEM_JUSTA_CAUSA);
        dto.setMotivo("motivo");

        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(funcionario));
        when(demissaoRepository.existsByFuncionarioId(funcId)).thenReturn(false);
        when(demissaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(funcionarioRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Demissao criada = service.criar(dto);

        assertEquals(Demissao.StatusDemissao.INICIADA, criada.getStatus());
        assertEquals(Funcionario.StatusFuncionario.INATIVO, funcionario.getStatus());
        assertEquals(dto.getDataDemissao(), funcionario.getDataDemissao());
    }

    @Test
    void deveValidarCriacao() {
        UUID funcId = UUID.randomUUID();
        DemissaoDto dto = new DemissaoDto();
        dto.setFuncionarioId(funcId);

        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.criar(dto));

        Funcionario funcionario = new Funcionario();
        funcionario.setId(funcId);
        funcionario.setStatus(Funcionario.StatusFuncionario.ATIVO);
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(funcionario));
        when(demissaoRepository.existsByFuncionarioId(funcId)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.criar(dto));

        when(demissaoRepository.existsByFuncionarioId(funcId)).thenReturn(false);
        funcionario.setStatus(Funcionario.StatusFuncionario.INATIVO);
        assertThrows(BusinessException.class, () -> service.criar(dto));
    }

    @Test
    void deveCalcularFinalizarAtualizarEDeletar() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Demissao demissao = Demissao.builder().id(id).funcionarioId(funcId).status(Demissao.StatusDemissao.INICIADA).build();
        Funcionario funcionario = new Funcionario();
        funcionario.setId(funcId);

        when(demissaoRepository.findById(id)).thenReturn(Optional.of(demissao));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(funcionario));
        when(demissaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Demissao calculada = service.calcularRescisao(id);
        verify(calculoRescisaoService).calcularRescisao(demissao, funcionario);
        assertSame(demissao, calculada);

        demissao.setStatus(Demissao.StatusDemissao.CALCULADA);
        Demissao finalizada = service.finalizarDemissao(id);
        assertEquals(Demissao.StatusDemissao.FINALIZADA, finalizada.getStatus());

        DemissaoDto dto = new DemissaoDto();
        dto.setFuncionarioId(funcId);
        dto.setDataDemissao(LocalDate.now());
        dto.setTipoDemissao(Demissao.TipoDemissao.PEDIDO);
        dto.setStatus(Demissao.StatusDemissao.FINALIZADA);
        Demissao atualizada = service.atualizar(id, dto);
        assertEquals(Demissao.TipoDemissao.PEDIDO, atualizada.getTipoDemissao());

        service.deletar(id);
        verify(demissaoRepository).delete(demissao);
    }

    @Test
    void deveValidarCalculoEFinalizacao() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Demissao demissao = Demissao.builder().id(id).funcionarioId(funcId).status(Demissao.StatusDemissao.CALCULADA).build();
        when(demissaoRepository.findById(id)).thenReturn(Optional.of(demissao));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(new Funcionario()));
        assertThrows(BusinessException.class, () -> service.calcularRescisao(id));

        demissao.setStatus(Demissao.StatusDemissao.INICIADA);
        assertThrows(BusinessException.class, () -> service.finalizarDemissao(id));
    }

    @Test
    void deveLancarQuandoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(demissaoRepository.findById(id)).thenReturn(Optional.empty());
        when(demissaoRepository.findByFuncionarioId(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(id));
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorFuncionarioId(id));
        assertThrows(ResourceNotFoundException.class, () -> service.calcularRescisao(id));
        assertThrows(ResourceNotFoundException.class, () -> service.finalizarDemissao(id));
        assertThrows(ResourceNotFoundException.class, () -> service.deletar(id));
    }

    @Test
    void calcularRescisao_funcionarioNaoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Demissao demissao = Demissao.builder().id(id).funcionarioId(funcId).status(Demissao.StatusDemissao.INICIADA).build();
        when(demissaoRepository.findById(id)).thenReturn(Optional.of(demissao));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.calcularRescisao(id));
    }

    @Test
    void atualizar_funcionarioNaoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        UUID funcId = UUID.randomUUID();
        Demissao demissao = Demissao.builder().id(id).funcionarioId(funcId).status(Demissao.StatusDemissao.INICIADA).build();
        DemissaoDto dto = new DemissaoDto();
        dto.setFuncionarioId(funcId);
        when(demissaoRepository.findById(id)).thenReturn(Optional.of(demissao));
        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.atualizar(id, dto));
    }

    @Test
    void criar_comStatusNuloNoDto_mantemStatusIniciada() {
        UUID funcId = UUID.randomUUID();
        Funcionario funcionario = new Funcionario();
        funcionario.setId(funcId);
        funcionario.setStatus(Funcionario.StatusFuncionario.ATIVO);
        DemissaoDto dto = new DemissaoDto();
        dto.setFuncionarioId(funcId);
        dto.setDataDemissao(LocalDate.now());
        dto.setTipoDemissao(Demissao.TipoDemissao.SEM_JUSTA_CAUSA);
        dto.setStatus(null);

        when(funcionarioRepository.findById(funcId)).thenReturn(Optional.of(funcionario));
        when(demissaoRepository.existsByFuncionarioId(funcId)).thenReturn(false);
        when(demissaoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Demissao criada = service.criar(dto);
        assertEquals(Demissao.StatusDemissao.INICIADA, criada.getStatus());
    }
}
