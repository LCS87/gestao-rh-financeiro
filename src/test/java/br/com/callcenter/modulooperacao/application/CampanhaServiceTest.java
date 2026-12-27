package br.com.callcenter.modulooperacao.application;

import br.com.callcenter.core.exception.BusinessException;
import br.com.callcenter.core.exception.ResourceNotFoundException;
import br.com.callcenter.moduloclientes.domain.entity.Cliente;
import br.com.callcenter.moduloclientes.domain.entity.Contrato;
import br.com.callcenter.moduloclientes.domain.repository.ClienteRepository;
import br.com.callcenter.moduloclientes.domain.repository.ContratoRepository;
import br.com.callcenter.modulooperacao.api.dto.CampanhaRequest;
import br.com.callcenter.modulooperacao.api.dto.EquipeCampanhaRequest;
import br.com.callcenter.modulooperacao.domain.entity.Campanha;
import br.com.callcenter.modulooperacao.domain.entity.EquipeCampanha;
import br.com.callcenter.modulooperacao.domain.repository.CampanhaRepository;
import br.com.callcenter.modulooperacao.domain.repository.EquipeCampanhaRepository;
import br.com.callcenter.modulorh.domain.entity.Equipe;
import br.com.callcenter.modulorh.domain.entity.Funcionario;
import br.com.callcenter.modulorh.infrastructure.repository.EquipeRepository;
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
class CampanhaServiceTest {

    @Mock private CampanhaRepository campanhaRepository;
    @Mock private EquipeCampanhaRepository equipeCampanhaRepository;
    @Mock private ContratoRepository contratoRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private EquipeRepository equipeRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private CampanhaService service;

    private CampanhaRequest req(UUID contratoId, LocalDate ini, LocalDate fim) {
        return new CampanhaRequest(contratoId, " Campanha ", " desc ", Campanha.StatusCampanha.ATIVA, ini, fim, new java.math.BigDecimal("100"));
    }

    @Test
    void listar_vazio() {
        when(campanhaRepository.findAllByOrderByNomeAsc()).thenReturn(List.of());
        assertTrue(service.listar().isEmpty());
    }

    @Test
    void listarPorContrato_naoEncontrado_lanca() {
        UUID id = UUID.randomUUID();
        when(contratoRepository.existsById(id)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.listarPorContrato(id));
    }

    @Test
    void criar_sucesso() {
        UUID contratoId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        Contrato contrato = Contrato.builder().id(contratoId).clienteId(clienteId).numero("C1")
                .modeloCobranca(Contrato.ModeloCobranca.POSICAO).valorMensal(java.math.BigDecimal.TEN)
                .dataInicio(LocalDate.now()).status(Contrato.StatusContrato.ATIVO).build();
        Cliente cliente = new Cliente(); cliente.setId(clienteId); cliente.setRazaoSocial("ACME");
        Campanha campanha = Campanha.builder().id(UUID.randomUUID()).contratoId(contratoId).nome("Campanha")
                .status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.of(2026,1,1)).build();

        when(contratoRepository.existsById(contratoId)).thenReturn(true);
        when(campanhaRepository.save(any())).thenReturn(campanha);
        when(contratoRepository.findAllById(any())).thenReturn(List.of(contrato));
        when(clienteRepository.findAllById(any())).thenReturn(List.of(cliente));
        when(equipeCampanhaRepository.countByCampanhaId(any())).thenReturn(0L);

        var r = service.criar(req(contratoId, LocalDate.of(2026,1,1), LocalDate.of(2026,12,31)));
        assertEquals("Campanha", r.nome());
        assertEquals("ACME", r.clienteNome());
    }

    @Test
    void criar_contratoInexistente_lanca() {
        UUID contratoId = UUID.randomUUID();
        when(contratoRepository.existsById(contratoId)).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.criar(req(contratoId, LocalDate.now(), null)));
    }

    @Test
    void criar_dataInvalida_lanca() {
        UUID contratoId = UUID.randomUUID();
        when(contratoRepository.existsById(contratoId)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.criar(req(contratoId, LocalDate.of(2026,5,1), LocalDate.of(2026,4,1))));
    }

    @Test
    void atualizar_naoEncontrada_lanca() {
        UUID id = UUID.randomUUID();
        when(campanhaRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.atualizar(id, req(UUID.randomUUID(), LocalDate.now(), null)));
    }

    @Test
    void deletar_removeAlocacoes() {
        UUID id = UUID.randomUUID();
        Campanha c = Campanha.builder().id(id).contratoId(UUID.randomUUID()).nome("C").status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        when(campanhaRepository.findById(id)).thenReturn(Optional.of(c));

        service.deletar(id);

        verify(equipeCampanhaRepository).deleteByCampanhaId(id);
        verify(campanhaRepository).delete(c);
    }

    @Test
    void alocarEquipe_sucesso() {
        UUID campanhaId = UUID.randomUUID();
        UUID equipeId = UUID.randomUUID();
        Campanha campanha = Campanha.builder().id(campanhaId).contratoId(UUID.randomUUID()).nome("Camp").status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Equipe equipe = new Equipe(); equipe.setId(equipeId); equipe.setNome("Eq"); equipe.setSupervisorId(null);
        when(campanhaRepository.findById(campanhaId)).thenReturn(Optional.of(campanha));
        when(equipeRepository.findById(equipeId)).thenReturn(Optional.of(equipe));
        when(equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(campanhaId, equipeId)).thenReturn(false);
        when(equipeCampanhaRepository.save(any())).thenAnswer(i -> { EquipeCampanha ec = i.getArgument(0); ec.setId(UUID.randomUUID()); return ec; });
        when(funcionarioRepository.findAllById(any())).thenReturn(List.of());

        var r = service.alocarEquipe(new EquipeCampanhaRequest(campanhaId, equipeId, LocalDate.now(), null));
        assertEquals("Camp", r.campanhaNome());
        assertEquals("Eq", r.equipeNome());
    }

    @Test
    void alocarEquipe_duplicada_lanca() {
        UUID campanhaId = UUID.randomUUID();
        UUID equipeId = UUID.randomUUID();
        Campanha campanha = Campanha.builder().id(campanhaId).contratoId(UUID.randomUUID()).nome("Camp").status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Equipe equipe = new Equipe(); equipe.setId(equipeId); equipe.setNome("Eq");
        when(campanhaRepository.findById(campanhaId)).thenReturn(Optional.of(campanha));
        when(equipeRepository.findById(equipeId)).thenReturn(Optional.of(equipe));
        when(equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(campanhaId, equipeId)).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.alocarEquipe(new EquipeCampanhaRequest(campanhaId, equipeId, LocalDate.now(), null)));
    }

    @Test
    void alocarEquipe_dataInvalida_lanca() {
        UUID campanhaId = UUID.randomUUID();
        UUID equipeId = UUID.randomUUID();
        Campanha campanha = Campanha.builder().id(campanhaId).contratoId(UUID.randomUUID()).nome("Camp").status(Campanha.StatusCampanha.ATIVA).dataInicio(LocalDate.now()).build();
        Equipe equipe = new Equipe(); equipe.setId(equipeId); equipe.setNome("Eq");
        when(campanhaRepository.findById(campanhaId)).thenReturn(Optional.of(campanha));
        when(equipeRepository.findById(equipeId)).thenReturn(Optional.of(equipe));
        when(equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(campanhaId, equipeId)).thenReturn(false);
        assertThrows(BusinessException.class, () -> service.alocarEquipe(new EquipeCampanhaRequest(campanhaId, equipeId, LocalDate.of(2026,5,1), LocalDate.of(2026,4,1))));
    }

    @Test
    void desalocarEquipe_naoEncontrada_lanca() {
        UUID c = UUID.randomUUID(); UUID e = UUID.randomUUID();
        when(equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(c, e)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.desalocarEquipe(c, e));
    }

    @Test
    void desalocarEquipe_sucesso() {
        UUID c = UUID.randomUUID(); UUID e = UUID.randomUUID();
        when(equipeCampanhaRepository.existsByCampanhaIdAndEquipeId(c, e)).thenReturn(true);
        service.desalocarEquipe(c, e);
        verify(equipeCampanhaRepository).deleteByCampanhaIdAndEquipeId(c, e);
    }
}
